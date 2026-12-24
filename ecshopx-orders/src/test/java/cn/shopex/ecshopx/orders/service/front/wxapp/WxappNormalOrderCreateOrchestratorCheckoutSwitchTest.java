package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderAddDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.OrdersDispatchEventNames;
import cn.shopex.ecshopx.common.goods.GoodsRecommendCheckoutMergePort;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCheckoutEmployeePurchaseCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateCommunityCheckoutFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateDistributorCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseFormatPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateFormatDataPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsNormalCheckoutPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateItemCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateNeedParamsPort;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchFanOutPlanner;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.DispatchOptions;
import cn.shopex.ecshopx.dispatch.InMemoryDispatchRegistry;
import cn.shopex.ecshopx.dispatch.ListenerDispatchOptions;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutRestoreService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSubmitService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappNormalOrderCreateOrchestratorCheckoutSwitchTest {

	@Mock private WxappNormalOrderCreateTransactionalRunner transactionalRunner;
	@Mock private OrderValiditySettingRedisReadService settingReadService;
	@Mock private OrderCheckoutSubmitService orderCheckoutSubmitService;

	@Test
	void switchOnOnlineNormalDoesNotPersistOrder() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		Map<String, Object> submitted = new LinkedHashMap<>();
		submitted.put("order_created", false);
		submitted.put("order_id", "1001");
		submitted.put("pay_type", "wxpay");
		submitted.put("total_fee", 1990);
		when(orderCheckoutSubmitService.submitFront(
						any(Long.class),
						any(Long.class),
						any(),
						any(Integer.class),
						any(),
						any(),
						any(),
						any()))
				.thenReturn(submitted);
		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestratorWithProbeMocks();
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 1L);
		state.getParams().put("user_id", 9L);
		state.getParams().put("order_type", "normal");
		state.getOrderData().put("company_id", 1L);
		state.getOrderData().put("pay_type", "wxpay");
		state.getOrderData().put("total_fee", 1990);
		Map<String, Object> result = orchestrator.create(state, null, "normal");
		verify(transactionalRunner, never()).runInTransaction(any(), any());
		verify(orderCheckoutSubmitService)
				.submitFront(
						any(Long.class),
						any(Long.class),
						any(),
						any(Integer.class),
						any(),
						any(),
						any(),
						any());
		assertEquals(false, result.get("order_created"));
		assertEquals("1001", String.valueOf(result.get("order_id")));
	}

	private WxappNormalOrderCreateOrchestrator newOrchestratorWithProbeMocks() {
		OrderCreateNeedParamsPort orderCreateNeedParamsPort = mock(OrderCreateNeedParamsPort.class);
		OrderCheckoutCartPort orderCheckoutCartPort = mock(OrderCheckoutCartPort.class);
		OrderCheckoutEmployeePurchaseCartPort orderCheckoutEmployeePurchaseCartPort =
				mock(OrderCheckoutEmployeePurchaseCartPort.class);
		OrderCreateEmployeePurchaseFormatPort orderCreateEmployeePurchaseFormatPort =
				mock(OrderCreateEmployeePurchaseFormatPort.class);
		OrderCreateCommunityCheckoutFormatPort orderCreateCommunityCheckoutFormatPort =
				mock(OrderCreateCommunityCheckoutFormatPort.class);
		OrderCreateItemCheckPort orderCreateItemCheckPort = mock(OrderCreateItemCheckPort.class);
		OrderCreateDistributorCheckPort orderCreateDistributorCheckPort =
				mock(OrderCreateDistributorCheckPort.class);
		OrderCreateFormatDataPort orderCreateFormatDataPort = mock(OrderCreateFormatDataPort.class);
		OrderCreateGroupsNormalCheckoutPort orderCreateGroupsNormalCheckoutPort =
				mock(OrderCreateGroupsNormalCheckoutPort.class);
		WxappNormalOrderTempInfoEnrichmentService wxappNormalOrderTempInfoEnrichmentService =
				mock(WxappNormalOrderTempInfoEnrichmentService.class);
		GoodsRecommendCheckoutMergePort goodsRecommendCheckoutMergePort =
				mock(GoodsRecommendCheckoutMergePort.class);
		OrderCheckoutRestoreService orderCheckoutRestoreService = mock(OrderCheckoutRestoreService.class);

		InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
		registry.registerEventListener(
				OrdersDispatchEventNames.EVENT_NORMAL_ORDER_ADD,
				"listener:orders.supplier_order_split_on_normal_order_add",
				ListenerDispatchOptions.async("default", null),
				payload -> {});
		DispatchFacade dispatchFacade = new DispatchFacade(mock(cn.shopex.ecshopx.dispatch.DispatchCore.class), new DispatchFanOutPlanner(registry));
		NormalOrderAddDispatchPublisher publisher =
				payload ->
						dispatchFacade.publishEvent(
								OrdersDispatchEventNames.EVENT_NORMAL_ORDER_ADD,
								payload,
								new DispatchOptions(
										DispatchMode.ASYNC,
										DispatchDriverType.REDIS,
										null,
										null,
										RetryPolicy.platformDefault()));

		return new WxappNormalOrderCreateOrchestrator(
				orderCreateNeedParamsPort,
				orderCheckoutCartPort,
				orderCheckoutEmployeePurchaseCartPort,
				orderCreateEmployeePurchaseFormatPort,
				orderCreateCommunityCheckoutFormatPort,
				orderCreateItemCheckPort,
				orderCreateDistributorCheckPort,
				orderCreateFormatDataPort,
				orderCreateGroupsNormalCheckoutPort,
				wxappNormalOrderTempInfoEnrichmentService,
				transactionalRunner,
				publisher,
				mock(cn.shopex.ecshopx.supplier.service.SupplierOrderSplitOnNormalOrderAddService.class),
				goodsRecommendCheckoutMergePort,
				mock(cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleCheckoutPreviewEnrichmentService.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter.class),
				settingReadService,
				orderCheckoutRestoreService,
				orderCheckoutSubmitService,
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService.class),
				mock(cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService.class),
				new ObjectMapper());
	}
}