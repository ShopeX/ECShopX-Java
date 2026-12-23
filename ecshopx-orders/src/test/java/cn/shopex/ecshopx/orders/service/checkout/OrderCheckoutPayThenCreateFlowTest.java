package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

class OrderCheckoutPayThenCreateFlowTest {

	@Test
	void switchOffKeepsCreateFirst() {
		assertFalse(OrderCheckoutScope.usesPayThenCreate(false, "normal", "wxpay", 1990));
	}

	@Test
	void switchOnNormalOnlineUsesSnapshot() {
		assertTrue(OrderCheckoutScope.usesPayThenCreate(true, "normal", "wxpay", 1990));
	}

	@Nested
	@ExtendWith(MockitoExtension.class)
	class PayFlow {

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
		@Mock private OrderValiditySettingRedisReadService validitySettingReadService;
		@Mock private TradeMapper tradeMapper;
		@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
		@Mock private OrderCheckoutMaterializeService materializeService;
		@InjectMocks private OrderCheckoutPayService payService;

		@BeforeEach
		void stubTradeBindUpdate() {
			org.mockito.Mockito.lenient()
					.when(tradeMapper.update(org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.any()))
					.thenReturn(1);
		}

		@Test
		void firstPayOccupiesThenBindsSnapshot() {
			OrderCheckoutSnapshot snap = paying(11L, 100L, 1990);
			when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
			when(snapshotService.createPayingSnapshot(
							eq(1L),
							eq(9L),
							eq(OrderCheckoutSnapshotStatus.SCOPE_FRONT),
							eq("wxpay"),
							eq(1990),
							anyLong(),
							anyString(),
							anyString()))
					.thenReturn(snap);
			when(paymentService.doPayment(any(), any(), eq(false)))
					.thenReturn(Map.of("pay_status", false, "trade_id", "T9"));
			payService.payFrontCheckout(
					Map.of("company_id", 1L, "user_id", 9L),
					Map.of(
							"company_id", 1L,
							"user_id", 9L,
							"pay_type", "wxpay",
							"total_fee", 1990,
							"checkout_params", Map.of(),
							"checkout_order_data", Map.of("total_fee", 1990)));
			verify(resourceService).occupy(snap);
			verify(tradeMapper).update(eq(null), any());
		}
	}

	@Nested
	@ExtendWith(MockitoExtension.class)
	class PaidTradeMaterializeFlow {

		@Mock private OrderCheckoutSnapshotService snapshotService;
		@Mock private OrderCheckoutResourceService resourceService;
		@Mock private OrderCheckoutMaterializeService.OrderPersistGateway persistGateway;
		@Mock private OrderCheckoutMaterializeService.RefundGateway refundGateway;
		@InjectMocks private OrderCheckoutMaterializeCommitService commitService;
		private OrderCheckoutMaterializeService materializeService;

		@BeforeEach
		void wireMaterializeService() {
			materializeService = new OrderCheckoutMaterializeService(snapshotService, commitService);
		}

		@Test
		void paidTradeCreatesOrderAndConfirms() {
			Trade trade = paidTrade(11L, 1990);
			OrderCheckoutSnapshot snap = paying(11L, 100L, 1990);
			when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
			materializeService.onPaidTrade(trade);
			verify(persistGateway).persistReservedOrder(snap);
			verify(resourceService).confirmAfterOrder(snap);
			verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.ORDERED);
		}

		@Test
		void voidedSnapshotOnlyRefunds() {
			Trade trade = paidTrade(11L, 1990);
			OrderCheckoutSnapshot snap = paying(11L, 100L, 1990);
			snap.setStatus(OrderCheckoutSnapshotStatus.VOIDED);
			when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
			materializeService.onPaidTrade(trade);
			verify(persistGateway, never()).persistReservedOrder(any());
			verify(refundGateway).refund(trade);
		}

		@Test
		void timedOutTradeRebuildsWhenOccupySucceeds() {
			Trade trade = paidTrade(11L, 1990);
			OrderCheckoutSnapshot snap = paying(11L, 100L, 1990);
			snap.setStatus(OrderCheckoutSnapshotStatus.TIMED_OUT);
			when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
			materializeService.onPaidTrade(trade);
			verify(resourceService).occupy(snap);
			verify(persistGateway).persistReservedOrder(snap);
			verify(resourceService).confirmAfterOrder(snap);
			verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.ORDERED);
		}
	}

	private static OrderCheckoutSnapshot paying(long snapshotId, long reservedOrderId, int payFee) {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(snapshotId);
		snap.setReservedOrderId(reservedOrderId);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setTotalFee(payFee);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		return snap;
	}

	private static Trade paidTrade(long snapshotId, int payFee) {
		Trade trade = new Trade();
		trade.setTradeId("T1");
		trade.setSnapshotId(snapshotId);
		trade.setPayFee(payFee);
		trade.setTotalFee(payFee);
		trade.setTradeState("SUCCESS");
		return trade;
	}
}