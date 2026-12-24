package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderAddDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.GoodsRecommendCheckoutMergePort;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutEmployeePurchaseCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateCommunityCheckoutFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateDistributorCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateFormatDataPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsNormalCheckoutPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateItemCheckPort;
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
class WxappNormalOrderCreateOrchestratorOwnOccupyPreviewTest {

	@Mock private OrderCheckoutRestoreService orderCheckoutRestoreService;
	@Mock private OrderCheckoutCartPort orderCheckoutCartPort;
	@Mock private OrderCreateFormatDataPort orderCreateFormatDataPort;

	@Test
	void freightPreviewPassesPayingOccupyToCartFillAndKeepsCheckoutWhenPublicSellableIsZero() {
		doAnswer(
						invocation -> {
							Map<String, Object> params = invocation.getArgument(2);
							params.put("checkout_occupy_fingerprint", "6773x1");
							params.put(
									"checkout_occupy_items",
									List.of(Map.of("item_id", 6773, "num", 1, "store_pool_num", 1)));
							return null;
						})
				.when(orderCheckoutRestoreService)
				.attachActiveFrontCouponLock(anyLong(), anyLong(), any());
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							assertEquals("6773x1", state.getParams().get("checkout_occupy_fingerprint"));
							assertFalse(Boolean.TRUE.equals(state.getParams().get("store_adjust_block_checkout")));
							state.getParams().put("items", List.of(Map.of("item_id", 6773, "num", 1)));
							return null;
						})
				.when(orderCheckoutCartPort)
				.fillItemsFromMemberDistributorCart(any(), any());
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getOrderData().put("company_id", 38L);
							state.getOrderData().put("user_id", 278L);
							state.getOrderData().put("order_type", "normal");
							state.getOrderData().put("items", List.of(Map.of("item_id", 6773, "num", 1)));
							state.getOrderData().put("total_fee", 100);
							return null;
						})
				.when(orderCreateFormatDataPort)
				.format(any());
		when(orderCheckoutRestoreService.restoreFrontCheckout(anyLong(), anyLong(), any()))
				.thenReturn(Map.of("restore_snapshot", false));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		NormalOrderCreateState state = checkoutState();

		Map<String, Object> preview = orchestrator.getOrderTempInfo(state, null, "normal");

		assertFalse(Boolean.TRUE.equals(preview.get("store_adjust_block_checkout")));
		assertEquals(100, preview.get("total_fee"));
		verify(orderCheckoutRestoreService).restoreFrontCheckout(anyLong(), anyLong(), any());
	}

	@Test
	void freightPreviewStoreBlockSkipsRestore() {
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getParams().put("store_adjust_block_checkout", Boolean.TRUE);
							state.getParams().put("store_quantity_adjust_tip", "「冲锋衣」暂无库存");
							return null;
						})
				.when(orderCheckoutCartPort)
				.fillItemsFromMemberDistributorCart(any(), any());

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		Map<String, Object> preview = orchestrator.getOrderTempInfo(checkoutState(), null, "normal");

		assertEquals(Boolean.TRUE, preview.get("store_adjust_block_checkout"));
		verify(orderCheckoutRestoreService, never()).restoreFrontCheckout(anyLong(), anyLong(), any());
		verify(orderCreateFormatDataPort, never()).format(any());
	}

	@Test
	void createStoreBlockThrowsBeforePersist() {
		doAnswer(
						invocation -> {
							NormalOrderCreateParams state = invocation.getArgument(0);
							state.getParams().put("store_adjust_block_checkout", Boolean.TRUE);
							state.getParams().put("store_quantity_adjust_tip", "「冲锋衣」暂无库存");
							return null;
						})
				.when(orderCheckoutCartPort)
				.fillItemsFromMemberDistributorCart(any(), any());

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		assertThrows(ResourceException.class, () -> orchestrator.create(checkoutState(), null, "normal"));
	}

	private static NormalOrderCreateState checkoutState() {
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 38L);
		state.getParams().put("user_id", 278L);
		state.getParams().put("order_type", "normal");
		state.getParams().put("is_online_order", true);
		return state;
	}

	private WxappNormalOrderCreateOrchestrator newOrchestrator() {
		return new WxappNormalOrderCreateOrchestrator(
				mock(OrderCreateNeedParamsPort.class),
				orderCheckoutCartPort,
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
				mock(OrderValiditySettingRedisReadService.class),
				orderCheckoutRestoreService,
				mock(OrderCheckoutSubmitService.class),
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService.class),
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService.class),
				new ObjectMapper());
	}
}
