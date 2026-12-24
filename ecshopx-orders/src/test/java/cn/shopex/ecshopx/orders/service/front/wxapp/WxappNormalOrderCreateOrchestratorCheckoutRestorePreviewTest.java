/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderAddDispatchPublisher;
import cn.shopex.ecshopx.common.goods.GoodsRecommendCheckoutMergePort;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutEmployeePurchaseCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateCommunityCheckoutFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateDistributorCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateFormatDataPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsNormalCheckoutPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateItemCheckPort;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateNeedParamsPort;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutRestoreService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSubmitService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
@ExtendWith(MockitoExtension.class)
class WxappNormalOrderCreateOrchestratorCheckoutRestorePreviewTest {

	@Mock private OrderValiditySettingRedisReadService settingReadService;
	@Mock private OrderCheckoutRestoreService orderCheckoutRestoreService;
	@Mock private OrderCreateFormatDataPort orderCreateFormatDataPort;

	@Test
	void freightPreviewDoesNotNestLiveCheckoutMapWhenSnapshotIsNotRestored() {
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getOrderData().put("company_id", 1L);
							state.getOrderData().put("user_id", 9L);
							state.getOrderData().put("order_type", "normal");
							state.getOrderData()
									.put("items", List.of(Map.of("item_id", 6773, "num", 1)));
							state.getOrderData().put("total_fee", 349000);
							return null;
						})
				.when(orderCreateFormatDataPort)
				.format(any());
		when(orderCheckoutRestoreService.restoreFrontCheckout(anyLong(), anyLong(), any()))
				.thenAnswer(
						invocation -> {
							Map<String, Object> currentCart = invocation.getArgument(2);
							return Map.of("restore_snapshot", false, "checkout", currentCart);
						});

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 1L);
		state.getParams().put("user_id", 9L);
		state.getParams().put("order_type", "normal");
		state.getParams().put("is_online_order", true);

		Map<String, Object> preview = orchestrator.getOrderTempInfo(state, null, "normal");

		assertEquals(false, preview.get("restore_snapshot"));
		assertFalse(preview.containsKey("snapshot_id"));
		assertFalse(preview.containsKey("checkout"));
		if (preview.get("checkout") != null) {
			assertNotSame(preview, preview.get("checkout"));
		}
		assertDoesNotThrow(() -> new ObjectMapper().writeValueAsString(preview));
	}

	@Test
	void freightPreviewRestoresSnapshotWhenSwitchOffButActiveSnapshotExists() {
		lenient().when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(false);
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getOrderData().put("company_id", 1L);
							state.getOrderData().put("user_id", 9L);
							state.getOrderData().put("order_type", "normal");
							state.getOrderData()
									.put("items", List.of(Map.of("item_id", 6773, "num", 1)));
							state.getOrderData().put("total_fee", 349000);
							return null;
						})
				.when(orderCreateFormatDataPort)
				.format(any());
		when(orderCheckoutRestoreService.restoreFrontCheckout(anyLong(), anyLong(), any()))
				.thenReturn(
						Map.of(
								"restore_snapshot",
								true,
								"snapshot_id",
								"snap-off-switch",
								"order_data",
								Map.of("total_fee", 120000),
								"params",
								Map.of("receiver_name", "restored")));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 1L);
		state.getParams().put("user_id", 9L);
		state.getParams().put("order_type", "normal");
		state.getParams().put("is_online_order", true);

		Map<String, Object> preview = orchestrator.getOrderTempInfo(state, null, "normal");

		assertTrue((Boolean) preview.get("restore_snapshot"));
		assertFalse(preview.containsKey("snapshot_id"));
		assertEquals(120000, preview.get("total_fee"));
		assertEquals("restored", preview.get("receiver_name"));
		assertFalse(preview.containsKey("checkout"));
	}

	@Test
	void freightPreviewKeepsCurrentAmountsWhenPreviewParamIsSet() {
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getOrderData().put("company_id", 1L);
							state.getOrderData().put("user_id", 9L);
							state.getOrderData().put("order_type", "normal");
							state.getOrderData()
									.put("items", List.of(Map.of("item_id", 6773, "num", 1)));
							state.getOrderData().put("total_fee", 339000);
							state.getOrderData().put("point_use", 100);
							state.getOrderData().put("point_fee", 10000);
							return null;
						})
				.when(orderCreateFormatDataPort)
				.format(any());
		when(orderCheckoutRestoreService.restoreFrontCheckout(anyLong(), anyLong(), any()))
				.thenReturn(
						Map.of(
								"restore_snapshot",
								true,
								"order_data",
								Map.of("total_fee", 349000, "point_use", 0, "point_fee", 0),
								"params",
								Map.of("point_use", 0, "receiver_name", "restored")));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 1L);
		state.getParams().put("user_id", 9L);
		state.getParams().put("order_type", "normal");
		state.getParams().put("is_online_order", true);
		state.getParams().put("preview", 1);
		state.getParams().put("point_use", 100);

		Map<String, Object> preview = orchestrator.getOrderTempInfo(state, null, "normal");

		assertEquals(339000, preview.get("total_fee"));
		assertEquals(100, preview.get("point_use"));
		assertEquals(10000, preview.get("point_fee"));
		assertEquals(false, preview.get("restore_snapshot"));
		assertEquals(true, preview.get("keep_old_snapshot"));
		assertFalse(preview.containsKey("checkout"));
	}

	private WxappNormalOrderCreateOrchestrator newOrchestrator() {
		return new WxappNormalOrderCreateOrchestrator(
				mock(OrderCreateNeedParamsPort.class),
				mock(OrderCheckoutCartPort.class),
				mock(OrderCheckoutEmployeePurchaseCartPort.class),
				mock(OrderCreateEmployeePurchaseFormatPort.class),
				mock(OrderCreateCommunityCheckoutFormatPort.class),
				mock(OrderCreateItemCheckPort.class),
				mock(OrderCreateDistributorCheckPort.class),
				orderCreateFormatDataPort,
				mock(OrderCreateGroupsNormalCheckoutPort.class),
				mock(WxappNormalOrderTempInfoEnrichmentService.class),
				mock(WxappNormalOrderCreateTransactionalRunner.class),
				mock(NormalOrderAddDispatchPublisher.class),
				mock(cn.shopex.ecshopx.supplier.service.SupplierOrderSplitOnNormalOrderAddService.class),
				mock(GoodsRecommendCheckoutMergePort.class),
				mock(cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleCheckoutPreviewEnrichmentService.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter.class),
				settingReadService,
				orderCheckoutRestoreService,
				mock(OrderCheckoutSubmitService.class),
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService.class),
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService.class),
				new ObjectMapper());
	}
}
