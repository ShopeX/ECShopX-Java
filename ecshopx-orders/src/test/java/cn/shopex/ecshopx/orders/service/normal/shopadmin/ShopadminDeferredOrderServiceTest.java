package cn.shopex.ecshopx.orders.service.normal.shopadmin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderAddDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutResourceService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotStatus;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutTimeoutService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishNormalOrderPaySuccessApplyService;
import cn.shopex.ecshopx.payment.service.orderrefund.AlipayTradeAftersalesRefundRunner;
import cn.shopex.ecshopx.payment.service.orderrefund.WxpaySecapiAftersalesRefundRunner;
import cn.shopex.ecshopx.supplier.service.SupplierOrderSplitOnNormalOrderAddService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class ShopadminDeferredOrderServiceTest {

	@Mock private ShopadminDeferredOrderCache deferredOrderCache;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutTimeoutService timeoutService;
	@Mock private ShopadminNormalOrderCreateTransactionalRunner runner;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private TradeMapper tradeMapper;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrdersTradeFinishNormalOrderPaySuccessApplyService tradeFinishService;
	@Mock private SupplierOrderSplitOnNormalOrderAddService splitService;
	@Mock private NormalOrderAddDispatchPublisher dispatchPublisher;
	@Mock private WxpaySecapiAftersalesRefundRunner wxRefund;
	@Mock private AlipayTradeAftersalesRefundRunner aliRefund;
	@Mock private PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;

	private ShopadminDeferredOrderService service;

	@BeforeEach
	void setUp() {
		service =
				new ShopadminDeferredOrderService(
						deferredOrderCache,
						snapshotService,
						resourceService,
						timeoutService,
						runner,
						normalOrdersMapper,
						tradeMapper,
						paymentService,
						tradeFinishService,
						splitService,
						dispatchPublisher,
						wxRefund,
						aliRefund,
						paymentSubjectDistributorIdPort,
						new ObjectMapper());
		stubCollectLockPassthrough();
	}

	@Test
	void firstCollect_occupyBeforePayment() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.empty());
		when(snapshotService.createOrReuseShopadminPayingSnapshot(
						eq(companyId), eq(7L), eq(orderId), eq("pos"), eq(100), any(Long.class), any(), any()))
				.thenReturn(snap);
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", false);
		payResult.put("status", "USERPAYING");
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		Map<String, Object> merged = payMergedWithCheckout(orderId);
		service.payDeferredOrder(companyId, auth(), null, merged);

		verify(resourceService).occupy(snap);
		verify(timeoutService, never()).markPayFailedRetryable(snap);
	}

	@Test
	void payDataIncludesCheckoutSnapshotId() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", false);
		payResult.put("status", "USERPAYING");
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(paymentService).doPayment(any(), dataCaptor.capture(), eq(false));
		assertEquals(55L, dataCaptor.getValue().get("checkout_snapshot_id"));
	}

	@Test
	void explicitPayFail_doesNotDoubleMarkRetryable() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", false);
		payResult.put("status", "PAYERROR");
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(resourceService).occupy(snap);
		verify(timeoutService, never()).markPayFailedRetryable(snap);
	}

	@Test
	void paySuccess_skipsFreezeAndConfirmsAfterPersist() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", true);
		Map<String, Object> tradeInfo = new LinkedHashMap<>();
		tradeInfo.put("trade_id", "T-1");
		payResult.put("trade_info", tradeInfo);
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		Trade trade = new Trade();
		trade.setTradeId("T-1");
		trade.setTradeState("SUCCESS");
		when(tradeMapper.selectById("T-1")).thenReturn(trade);
		when(tradeMapper.update(any(), any())).thenReturn(1);
		when(tradeFinishService.markPayedIfNeeded(any())).thenReturn(Optional.empty());

		ArgumentCaptor<NormalOrderCreateState> stateCaptor = ArgumentCaptor.forClass(NormalOrderCreateState.class);
		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(runner).persistPreparedSnapshot(stateCaptor.capture(), eq(true));
		verify(resourceService).confirmAfterOrder(snap);
		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.ORDERED);
	}

	@Test
	void retryAfterPayFailure_occupyAgain() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", false);
		payResult.put("status", "USERPAYING");
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAYING);
		verify(resourceService).occupy(snap);
	}

	@Test
	void timedOutRetry_occupyAgain() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		snap.setStatus(OrderCheckoutSnapshotStatus.TIMED_OUT);
		snap.setTradeId("T-old");
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", false);
		payResult.put("status", "USERPAYING");
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAYING);
		verify(resourceService).occupy(snap);
	}

	@Test
	void businessPersistFailure_releasesOccupyOnRefund() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> payResult = new LinkedHashMap<>();
		payResult.put("pay_status", true);
		Map<String, Object> tradeInfo = new LinkedHashMap<>();
		tradeInfo.put("trade_id", "T-1");
		payResult.put("trade_info", tradeInfo);
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(payResult);

		Trade trade = new Trade();
		trade.setTradeId("T-1");
		trade.setTradeState("SUCCESS");
		trade.setPayType("pos");
		when(tradeMapper.selectById("T-1")).thenReturn(trade);
		when(tradeMapper.update(any(), any())).thenReturn(1);
		doThrow(new ResourceException("库存不足")).when(runner).persistPreparedSnapshot(any(), eq(true));

		org.junit.jupiter.api.Assertions.assertThrows(
				ResourceException.class,
				() -> service.payDeferredOrder(companyId, auth(), null, payMerged(orderId)));

		verify(resourceService).releaseUnconfirmed(snap);
		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
	}

	@Test
	void existingOrder_retriesConfirmWhenSnapshotNotOrdered() {
		long companyId = 9L;
		long orderId = 1001L;
		OrderCheckoutSnapshot snap = shopadminSnap(orderId);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
		when(snapshotService.findShopadminByReservedOrderId(companyId, orderId)).thenReturn(Optional.of(snap));

		NormalOrders order = new NormalOrders();
		order.setOrderId(orderId);
		order.setCompanyId(companyId);
		order.setPayType("pos");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		service.payDeferredOrder(companyId, auth(), null, payMerged(orderId));

		verify(resourceService).confirmAfterOrder(snap);
		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.ORDERED);
		verify(runner, never()).persistPreparedSnapshot(any(), any(Boolean.class));
	}

	private void stubCollectLockPassthrough() {
		when(deferredOrderCache.withCollectLock(any(Long.class), any(Long.class), any()))
				.thenAnswer(
						(Answer<Object>)
								invocation -> {
									@SuppressWarnings("unchecked")
									Supplier<Object> action = invocation.getArgument(2);
									return action.get();
								});
	}

	private static OrderCheckoutSnapshot shopadminSnap(long orderId) {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(55L);
		snap.setCompanyId(9L);
		snap.setUserId(7L);
		snap.setScope(OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(orderId);
		snap.setPayType("pos");
		snap.setTotalFee(100);
		snap.setExpireAt(System.currentTimeMillis() / 1000L + 900L);
		snap.setParamsJson("{\"order_type\":\"normal_shopadmin\"}");
		snap.setOrderDataJson(
				"{\"company_id\":9,\"user_id\":7,\"order_id\":"
						+ orderId
						+ ",\"pay_type\":\"pos\",\"total_fee\":100}");
		return snap;
	}

	private static Map<String, Object> payMerged(long orderId) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("order_id", orderId);
		merged.put("pay_type", "pos");
		return merged;
	}

	private static Map<String, Object> payMergedWithCheckout(long orderId) {
		Map<String, Object> merged = payMerged(orderId);
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("order_type", "normal_shopadmin");
		params.put("user_id", 7L);
		Map<String, Object> orderData = new LinkedHashMap<>();
		orderData.put("company_id", 9L);
		orderData.put("user_id", 7L);
		orderData.put("order_id", orderId);
		orderData.put("pay_type", "pos");
		orderData.put("total_fee", 100);
		merged.put("checkout_params", params);
		merged.put("checkout_order_data", orderData);
		return merged;
	}

	private static Map<String, Object> auth() {
		Map<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", 9L);
		return auth;
	}
}