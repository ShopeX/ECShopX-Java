package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import cn.shopex.ecshopx.common.dispatch.NormalOrderPaySuccessDispatchPublisher;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishReconcileService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import java.util.Optional;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutPayServiceFirstPayTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Trade.class);
	}

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private TradeMapper tradeMapper;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@Mock private OrdersTradeFinishReconcileService reconcileService;
	@Mock private NormalOrderPaySuccessDispatchPublisher paySuccessPublisher;
	@InjectMocks private OrderCheckoutPayService service;

	@BeforeEach
	void stubTradeBindUpdate() {
		org.mockito.Mockito.lenient()
				.when(tradeMapper.update(org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.any()))
				.thenReturn(1);
	}

	@Test
	void payingSnapshotLaunchesPaymentWithoutOccupy() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T9", "appId", "wx-app", "package", "prepay_id=wx"));
		Map<String, Object> result = service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(checkoutTimeoutService, never()).markPayFailedRetryable(any());
		assertEquals("T9", result.get("trade_id"));
	}

	@Test
	void payingSnapshotFillsPayFieldsFromSnapshotOrderData() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setOrderDataJson(
				"{\"title\":\"结算商品\",\"distributor_id\":129,\"shop_id\":7,\"mobile\":\"13800000000\",\"total_fee\":1990}");
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T9"));
		Map<String, Object> payData = new java.util.LinkedHashMap<>(checkoutPayData());
		payData.put("checkout_order_data", Map.of("title", "客户端旧负载", "distributor_id", 1));
		payData.put("checkout_params", Map.of("pay_type", "wxpay"));
		service.payFrontCheckout(Map.of("company_id", 1L), payData);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(paymentService).doPayment(any(), captor.capture(), eq(false));
		Map<String, Object> paymentData = captor.getValue();
		assertEquals("结算商品", paymentData.get("body"));
		assertEquals("结算商品", paymentData.get("detail"));
		assertEquals(129L, ((Number) paymentData.get("distributor_id")).longValue());
		assertEquals(7L, ((Number) paymentData.get("shop_id")).longValue());
		assertEquals("13800000000", paymentData.get("mobile"));
		assertEquals(snap.getOrderDataJson(), paymentData.get("checkout_snapshot_order_data"));
		assertEquals(false, paymentData.containsKey("checkout_order_data"));
		assertEquals(false, paymentData.containsKey("checkout_params"));
	}

	@Test
	void presaleDepositSnapshotUsesPayFeeNotOrderTotal() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setOrderDataJson(
				"{\"is_presale\":1,\"presale_pay_stage\":\"deposit\",\"total_fee\":1000}");
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T-dep", "pay_status", true));
		Trade trade = new Trade();
		trade.setTradeId("T-dep");
		trade.setSnapshotId(11L);
		trade.setTradeState("SUCCESS");
		when(tradeMapper.selectById("T-dep")).thenReturn(trade);
		service.payFrontCheckout(
				Map.of("company_id", 1L),
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"order_id", 100L,
						"order_created", false,
						"pay_type", "deposit",
						"total_fee", 1000,
						"pay_fee", 200));
		verify(materializeService).onPaidTrade(trade);
	}

	@Test
	void checkoutPayUsesSnapshotOrderTypeAsTradeSource() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setOrderDataJson("{\"order_type\":\"normal\",\"order_class\":\"normal\"}");
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false))).thenReturn(Map.of("trade_id", "T9"));
		Map<String, Object> payData = new java.util.LinkedHashMap<>(checkoutPayData());
		payData.put("trade_source_type", "order_pay");
		service.payFrontCheckout(Map.of("company_id", 1L), payData);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(paymentService).doPayment(any(), captor.capture(), eq(false));
		assertEquals("normal_normal", captor.getValue().get("trade_source_type"));
	}

	@Test
	void localPaySuccessMaterializesCheckoutSnapshot() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		Trade trade = new Trade();
		trade.setTradeId("T-deposit");
		trade.setSnapshotId(11L);
		trade.setTradeState("SUCCESS");
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("pay_status", true, "trade_id", "T-deposit"));
		when(tradeMapper.selectById("T-deposit")).thenReturn(trade);
		service.payFrontCheckout(
				Map.of("company_id", 1L),
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"order_id", 100L,
						"order_created", false,
						"pay_type", "deposit",
						"total_fee", 100));
		verify(materializeService).onPaidTrade(trade);
	}

	@Test
	void localPaySuccessReconcilesFormalOrderAfterMaterialize() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		Trade trade = new Trade();
		trade.setTradeId("T-deposit");
		trade.setOrderId("100");
		trade.setCompanyId("1");
		trade.setSnapshotId(11L);
		trade.setTradeState("SUCCESS");
		trade.setTradeSourceType("normal_normal");
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("pay_status", true, "trade_id", "T-deposit"));
		when(tradeMapper.selectById("T-deposit")).thenReturn(trade);
		when(reconcileService.reconcile(any())).thenReturn(Optional.of(Map.of("order_id", 100L)));
		service.payFrontCheckout(
				Map.of("company_id", 1L),
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"order_id", 100L,
						"order_created", false,
						"pay_type", "deposit",
						"total_fee", 100));
		verify(materializeService).onPaidTrade(trade);
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> payloadCaptor = ArgumentCaptor.forClass(Map.class);
		verify(reconcileService).reconcile(payloadCaptor.capture());
		assertEquals("SUCCESS", payloadCaptor.getValue().get("trade_state"));
		assertEquals("T-deposit", payloadCaptor.getValue().get("trade_id"));
		assertEquals("100", String.valueOf(payloadCaptor.getValue().get("order_id")));
		verify(paySuccessPublisher).publish(Map.of("order_id", 100L));
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}

	private static Map<String, Object> checkoutPayData() {
		return Map.of(
				"company_id", 1L,
				"user_id", 9L,
				"order_id", 100L,
				"order_created", false,
				"pay_type", "wxpay",
				"total_fee", 100);
	}
}