package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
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
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private TradeMapper tradeMapper;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@BeforeEach
	void stubTradeBindUpdate() {
		org.mockito.Mockito.lenient()
				.when(tradeMapper.update(org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.any()))
				.thenReturn(1);
	}

	@Test
	void occupyFailureDoesNotLaunchPayment() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		org.mockito.Mockito.doThrow(new RuntimeException("商品库存不足")).when(resourceService).occupy(snap);
		try {
			service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		} catch (RuntimeException ignored) {
		}
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	@Test
	void materialReplaceVoidsTimedOutInSameScope() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setTradeId("T1");
		OrderCheckoutSnapshot newSnap = payingSnap();
		newSnap.setSnapshotId(12L);
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(oldSnap);
		when(replaceService.repay(eq(oldSnap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(newSnap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T-new", "appId", "wx-app"));
		service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(snapshotService)
				.voidTimedOutExcept(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, 12L);
	}

	@Test
	void occupySuccessLaunchesPaymentAndBindsTrade() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T9", "appId", "wx-app", "package", "prepay_id=wx"));
		Map<String, Object> result = service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(resourceService).occupy(snap);
		verify(checkoutTimeoutService, never()).markPayFailedRetryable(any());
		assertEquals("T9", result.get("trade_id"));
	}

	@Test
	void presaleDepositSnapshotUsesPayFeeNotOrderTotal() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setOrderDataJson(
				"{\"is_presale\":1,\"presale_pay_stage\":\"deposit\",\"total_fee\":1000}");
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(
						eq(1L),
						eq(9L),
						eq(OrderCheckoutSnapshotStatus.SCOPE_FRONT),
						eq("deposit"),
						eq(200),
						anyLong(),
						anyString(),
						anyString()))
				.thenReturn(snap);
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
						"pay_type", "deposit",
						"total_fee", 1000,
						"pay_fee", 200,
						"checkout_params", Map.of(),
						"checkout_order_data",
								Map.of(
										"is_presale", 1,
										"presale_pay_stage", "deposit",
										"total_fee", 1000)));
		verify(materializeService).onPaidTrade(trade);
	}

	@Test
	void localPaySuccessMaterializesCheckoutSnapshot() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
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
						"company_id",
						1L,
						"user_id",
						9L,
						"pay_type",
						"deposit",
						"total_fee",
						100,
						"checkout_params",
						Map.of(),
						"checkout_order_data",
						Map.of()));
		verify(materializeService).onPaidTrade(trade);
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
				"pay_type", "wxpay",
				"total_fee", 100,
				"checkout_params", Map.of(),
				"checkout_order_data", Map.of("total_fee", 100));
	}
}