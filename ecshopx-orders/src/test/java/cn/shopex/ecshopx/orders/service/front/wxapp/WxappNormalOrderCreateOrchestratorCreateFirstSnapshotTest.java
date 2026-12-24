package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderAddDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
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
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutRestoreService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotStatus;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSubmitService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappNormalOrderCreateOrchestratorCreateFirstSnapshotTest {

	@Mock private WxappNormalOrderCreateTransactionalRunner transactionalRunner;
	@Mock private OrderValiditySettingRedisReadService settingReadService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutReplaceService replaceService;

	@Test
	void offlineSubmitVoidsActivePayingSnapshotThenPersists() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.abandoned());

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		orchestrator.create(offlineState(), null, "normal");

		verify(replaceService).abandonForCreateFirst(oldSnap);
		verify(transactionalRunner).runInTransaction(any(), any());
	}

	@Test
	void closeFailureDoesNotPersistCreateFirstOrder() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenThrow(new ResourceException("关闭旧支付失败，请稍后重试"));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		assertThrows(ResourceException.class, () -> orchestrator.create(offlineState(), null, "normal"));
		verify(transactionalRunner, never()).runInTransaction(any(), any());
	}

	@Test
	void alreadyPaidReturnsPopupWithoutPersistingNewOrder() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.popup(100L));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		Map<String, Object> result = orchestrator.create(offlineState(), null, "normal");

		verify(transactionalRunner, never()).runInTransaction(any(), any());
		assertEquals(true, result.get("need_popup"));
		assertEquals("100", String.valueOf(result.get("old_order_id")));
	}

	@Test
	void paidWaitOrderDoesNotPersistCreateFirstOrder() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenThrow(new ResourceException("支付处理中，请稍后查询"));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		ResourceException ex =
				assertThrows(
						ResourceException.class, () -> orchestrator.create(offlineState(), null, "normal"));
		assertEquals("支付处理中，请稍后查询", ex.getMessage());
		verify(transactionalRunner, never()).runInTransaction(any(), any());
	}

	@Test
	void noActiveSnapshotPersistsCreateFirstOrder() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.empty());

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		orchestrator.create(offlineState(), null, "normal");

		verify(replaceService, never()).abandonForCreateFirst(any());
		verify(transactionalRunner).runInTransaction(any(), any());
	}

	@Test
	void payThenCreateDoesNotAbandonThroughCreateFirstPath() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSubmitService submitService = mock(OrderCheckoutSubmitService.class);
		when(submitService.submitFront(
						any(Long.class),
						any(Long.class),
						any(),
						any(Integer.class),
						any(),
						any(),
						any(),
						any()))
				.thenReturn(Map.of("order_created", false, "order_id", "1001"));

		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator(submitService);
		NormalOrderCreateState state = offlineState();
		state.getOrderData().put("pay_type", "wxpay");
		state.getParams().put("pay_type", "wxpay");
		Map<String, Object> result = orchestrator.create(state, null, "normal");

		verify(snapshotService, never()).findActive(any(Long.class), any(Long.class), any());
		verify(replaceService, never()).abandonForCreateFirst(any());
		verify(transactionalRunner, never()).runInTransaction(any(), any());
		assertEquals(false, result.get("order_created"));
	}

	@Test
	void zeroFeeSubmitVoidsActiveSnapshotThenPersists() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.abandoned());

		NormalOrderCreateState state = offlineState();
		state.getOrderData().put("pay_type", "wxpay");
		state.getOrderData().put("total_fee", 0);
		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		orchestrator.create(state, null, "normal");

		verify(replaceService).abandonForCreateFirst(oldSnap);
		verify(transactionalRunner).runInTransaction(any(), any());
	}

	@Test
	void switchOffOnlineSubmitVoidsActiveSnapshotThenPersists() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(false);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.abandoned());

		NormalOrderCreateState state = offlineState();
		state.getOrderData().put("pay_type", "wxpay");
		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		orchestrator.create(state, null, "normal");

		verify(replaceService).abandonForCreateFirst(oldSnap);
		verify(transactionalRunner).runInTransaction(any(), any());
	}

	@Test
	void codSubmitVoidsActiveSnapshotThenPersists() {
		when(settingReadService.createOrderAfterPayEnabled(1L)).thenReturn(true);
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.abandoned());

		NormalOrderCreateState state = offlineState();
		state.getOrderData().put("pay_type", "cod");
		WxappNormalOrderCreateOrchestrator orchestrator = newOrchestrator();
		orchestrator.create(state, null, "normal");

		verify(replaceService).abandonForCreateFirst(oldSnap);
		verify(transactionalRunner).runInTransaction(any(), any());
	}

	private WxappNormalOrderCreateOrchestrator newOrchestrator() {
		return newOrchestrator(mock(OrderCheckoutSubmitService.class));
	}

	private WxappNormalOrderCreateOrchestrator newOrchestrator(OrderCheckoutSubmitService submitService) {
		return new WxappNormalOrderCreateOrchestrator(
				mock(OrderCreateNeedParamsPort.class),
				mock(OrderCheckoutCartPort.class),
				mock(OrderCheckoutEmployeePurchaseCartPort.class),
				mock(OrderCreateEmployeePurchaseFormatPort.class),
				mock(OrderCreateCommunityCheckoutFormatPort.class),
				mock(OrderCreateItemCheckPort.class),
				mock(OrderCreateDistributorCheckPort.class),
				mock(OrderCreateFormatDataPort.class),
				mock(OrderCreateGroupsNormalCheckoutPort.class),
				mock(WxappNormalOrderTempInfoEnrichmentService.class),
				transactionalRunner,
				mock(NormalOrderAddDispatchPublisher.class),
				mock(cn.shopex.ecshopx.supplier.service.SupplierOrderSplitOnNormalOrderAddService.class),
				mock(GoodsRecommendCheckoutMergePort.class),
				mock(cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleCheckoutPreviewEnrichmentService.class),
				mock(cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter.class),
				settingReadService,
				mock(OrderCheckoutRestoreService.class),
				submitService,
				snapshotService,
				replaceService,
				new ObjectMapper());
	}

	private static NormalOrderCreateState offlineState() {
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", 1L);
		state.getParams().put("user_id", 9L);
		state.getParams().put("order_type", "normal");
		state.getParams().put("pay_type", "offline_pay");
		state.getOrderData().put("company_id", 1L);
		state.getOrderData().put("pay_type", "offline_pay");
		state.getOrderData().put("total_fee", 1990);
		return state;
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setPayType("alipay");
		snap.setTradeId("T1");
		snap.setReservedOrderId(100L);
		snap.setTotalFee(1990);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}
}
