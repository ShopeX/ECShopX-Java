package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutSubmitThenPayFlowTest {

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

	@InjectMocks private OrderCheckoutSubmitService submitService;
	@InjectMocks private OrderCheckoutPayService payService;

	@BeforeEach
	void stubTradeBindUpdate() {
		org.mockito.Mockito.lenient()
				.when(tradeMapper.update(org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.any()))
				.thenReturn(1);
	}

	@Test
	void submitOccupiesThenPaymentOnlyPaysThenMaterializeOnSuccess() {
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.empty());
		when(validitySettingReadService.getOrderSetting(1L))
				.thenReturn(Map.of("order_cancel_time", 15));
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);

		Map<String, Object> submitOut =
				submitService.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null);
		verify(resourceService).occupy(snap);
		assertEquals(false, submitOut.get("order_created"));
		assertEquals(100L, Long.parseLong(String.valueOf(submitOut.get("order_id"))));

		long reservedOrderId = snap.getReservedOrderId();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, reservedOrderId))
				.thenReturn(Optional.of(snap));
		Trade trade = new Trade();
		trade.setTradeId("T-flow");
		trade.setSnapshotId(snap.getSnapshotId());
		trade.setTradeState("SUCCESS");
		trade.setPayFee(1990);
		trade.setTotalFee(1990);
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("pay_status", true, "trade_id", "T-flow"));
		when(tradeMapper.selectById("T-flow")).thenReturn(trade);

		payService.payFrontCheckout(
				Map.of("company_id", 1L, "user_id", 9L),
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"order_id", reservedOrderId,
						"order_created", false,
						"pay_type", "wxpay",
						"total_fee", 1990));

		verify(resourceService, times(1)).occupy(snap);
		InOrder ordering = inOrder(resourceService, paymentService, materializeService);
		ordering.verify(resourceService).occupy(snap);
		ordering.verify(paymentService).doPayment(any(), any(), eq(false));
		ordering.verify(materializeService).onPaidTrade(trade);
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setScope(OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(100L);
		snap.setPayType("wxpay");
		snap.setTotalFee(1990);
		return snap;
	}
}