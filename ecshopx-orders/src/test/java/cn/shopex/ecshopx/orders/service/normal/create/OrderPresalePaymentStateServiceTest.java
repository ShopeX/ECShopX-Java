package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.PresaleTailPayNoticeSchedulePort;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.ObjectProvider;

/** ECX-10800 / F-104 预售支付节点状态机。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderPresalePaymentStateServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	@Mock NormalOrdersMapper orderMapper;

	@Mock ObjectProvider<PresaleTailPayNoticeSchedulePort> tailPayNoticeSchedulePort;

	@Mock ObjectProvider<cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort> limitReservationPort;

	@Mock cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort presaleLimitPort;

	@Mock PresaleTailPayNoticeSchedulePort schedulePort;

	@Mock cn.shopex.ecshopx.common.resource.OrderCouponResourcePort couponPort;

	@Mock cn.shopex.ecshopx.common.resource.OrderPointResourcePort pointPort;

	@Mock cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort quotaPort;

	OrderPresalePaymentStateService service;

	@BeforeEach
	void setUp() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		when(tailPayNoticeSchedulePort.getIfAvailable()).thenReturn(null);
		when(limitReservationPort.getIfAvailable()).thenReturn(null);
		service =
				new OrderPresalePaymentStateService(
						nodeMapper, orderMapper, tailPayNoticeSchedulePort, limitReservationPort,
						couponPort, pointPort, quotaPort);
		when(nodeMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
		when(orderMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
	}

	private static NormalOrders paidPresaleOrder() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setUserId(9L);
		order.setPointUse(20);
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setPayType("wxpay");
		return order;
	}

	private OrderPresalePaymentNode node(String type, int amount, int pointFee, int depositFee, String payStatus) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setId(1L);
		n.setCompanyId(COMPANY_ID);
		n.setOrderId(ORDER_ID);
		n.setNodeType(type);
		n.setAmount(amount);
		n.setPointFee(pointFee);
		n.setDepositFee(depositFee);
		n.setPayStatus(payStatus);
		return n;
	}

	@Test
	void completeDepositDoesNotConsumePresaleLimitWhenAdvancePayRemains() {
		when(limitReservationPort.getIfAvailable()).thenReturn(presaleLimitPort);
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);
		NormalOrders order = new NormalOrders();
		order.setPayStatus("ADVANCE_PAY");
		when(orderMapper.selectOne(any())).thenReturn(order);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-deposit");

		verify(presaleLimitPort, never()).consume(anyLong(), anyLong());
	}

	@Test
	void completeTailConsumesPresaleLimit() {
		when(limitReservationPort.getIfAvailable()).thenReturn(presaleLimitPort);
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);

		service.completeTail(COMPANY_ID, ORDER_ID, "tid-tail");

		verify(presaleLimitPort).consume(COMPANY_ID, ORDER_ID);
	}

	/** AC-004：定金支付成功 → 节点 PAYED + 订单 ADVANCE_PAY（尾款仍有现金，不联动）。 */
	@Test
	void completeDepositMarksNodePayedAndOrderAdvancePay() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-deposit");

		assertThat(service.cashPayable(tail)).isGreaterThan(0);
		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, times(1)).update(any(), any(LambdaUpdateWrapper.class));
		verify(couponPort, never()).confirmCoupon(anyLong(), anyLong(), anyLong());
		verify(pointPort, never()).confirmPoint(anyLong(), anyLong(), anyLong(), org.mockito.ArgumentMatchers.anyInt());
		verify(quotaPort, never()).confirmQuota(anyLong(), anyLong());
	}

	@Test
	void completeFullConfirmsAssetsAfterPayed() {
		OrderPresalePaymentNode full = node("full", 17000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(full);
		when(orderMapper.selectOne(any())).thenReturn(paidPresaleOrder());
		when(couponPort.hasUnconfirmedCoupon(COMPANY_ID, 9L, ORDER_ID)).thenReturn(true);
		when(pointPort.hasUnconfirmedPoint(COMPANY_ID, 9L, ORDER_ID, 20)).thenReturn(true);
		when(quotaPort.hasUnconfirmedQuota(COMPANY_ID, ORDER_ID)).thenReturn(true);

		service.completeFull(COMPANY_ID, ORDER_ID, "tid-full");

		verify(couponPort).confirmCoupon(COMPANY_ID, 9L, ORDER_ID);
		verify(pointPort).confirmPoint(COMPANY_ID, 9L, ORDER_ID, 20);
		verify(quotaPort).confirmQuota(COMPANY_ID, ORDER_ID);
	}

	@Test
	void completeTailConfirmsAssetsAfterPayed() {
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(orderMapper.selectOne(any())).thenReturn(paidPresaleOrder());
		when(couponPort.hasUnconfirmedCoupon(COMPANY_ID, 9L, ORDER_ID)).thenReturn(true);
		when(pointPort.hasUnconfirmedPoint(COMPANY_ID, 9L, ORDER_ID, 20)).thenReturn(true);
		when(quotaPort.hasUnconfirmedQuota(COMPANY_ID, ORDER_ID)).thenReturn(true);

		service.completeTail(COMPANY_ID, ORDER_ID, "tid-tail");

		verify(couponPort).confirmCoupon(COMPANY_ID, 9L, ORDER_ID);
		verify(pointPort).confirmPoint(COMPANY_ID, 9L, ORDER_ID, 20);
		verify(quotaPort).confirmQuota(COMPANY_ID, ORDER_ID);
	}

	@Test
	void completeFullSkipsConfirmWhenOfflinePay() {
		OrderPresalePaymentNode full = node("full", 17000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(full);
		NormalOrders order = paidPresaleOrder();
		order.setPayType("offline_pay");
		when(orderMapper.selectOne(any())).thenReturn(order);
		when(couponPort.hasUnconfirmedCoupon(COMPANY_ID, 9L, ORDER_ID)).thenReturn(true);
		when(pointPort.hasUnconfirmedPoint(COMPANY_ID, 9L, ORDER_ID, 20)).thenReturn(true);
		when(quotaPort.hasUnconfirmedQuota(COMPANY_ID, ORDER_ID)).thenReturn(true);

		service.completeFull(COMPANY_ID, ORDER_ID, "tid-full");

		verify(couponPort, never()).confirmCoupon(anyLong(), anyLong(), anyLong());
		verify(pointPort, never()).confirmPoint(anyLong(), anyLong(), anyLong(), org.mockito.ArgumentMatchers.anyInt());
		verify(quotaPort, never()).confirmQuota(anyLong(), anyLong());
	}

	/** ECX-11315：定金完成仍 ADVANCE_PAY 时按快照 tail_start 调度尾款通知。 */
	@Test
	void completeDepositSchedulesTailPayNoticeWhenAdvancePay() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);
		when(tailPayNoticeSchedulePort.getIfAvailable()).thenReturn(schedulePort);
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setPayStatus("ADVANCE_PAY");
		order.setPresaleSnapshot("{\"presale_type\":\"deposit\",\"tail_start\":1800000000,\"tail_end\":1800864000}");
		when(orderMapper.selectOne(any())).thenReturn(order);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-deposit");

		verify(schedulePort).scheduleAtTailStart(COMPANY_ID, ORDER_ID, 1800000000);
	}

	/** C5 边界：尾款现金应付=0（积分全额覆盖）→ 定金完成时联动完成尾款 + 订单直接 PAYED。 */
	@Test
	void completeDepositWithFullCoverageCompletesTailAndOrder() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 14000, 14000, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-deposit");

		// 节点条件 UPDATE ×2（deposit、tail 联动）+ 订单 UPDATE ×2（ADVANCE_PAY、PAYED 并清 deadline）
		verify(nodeMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** AC-005：重复回调幂等，不重复流转。 */
	@Test
	void completeDepositIsIdempotent() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "PAYED");
		deposit.setTradeId("tid-deposit");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-deposit");

		verify(nodeMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** 已付但缺 trade_id：重复回调可回写支付单号。 */
	@Test
	void completeDepositBackfillsMissingTradeIdWhenAlreadyPayed() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "PAYED");
		deposit.setTradeId(null);
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		service.completeDeposit(COMPANY_ID, ORDER_ID, "tid-backfill");

		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** 现金应付 > 0 却无 trade_id → 拒绝流转。 */
	@Test
	void completeDepositRequiresTradeIdWhenCashPayable() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		assertThatThrownBy(() -> service.completeDeposit(COMPANY_ID, ORDER_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("缺少支付单号");
	}

	@Test
	void completeZeroCashDepositDoesNothingWhenCashRemains() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 3000, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		service.completeZeroCashNodeIfNeeded(COMPANY_ID, ORDER_ID, "deposit");

		verify(nodeMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void zeroCashDepositWithThirtyFiveFenTailAdvancesOrderWithoutPayingTail() {
		OrderPresalePaymentNode deposit = node("deposit", 13, 13, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 157, 122, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, deposit, tail);

		service.completeZeroCashNodeIfNeeded(COMPANY_ID, ORDER_ID, "deposit");

		assertThat(service.cashPayable(tail)).isEqualTo(35);
		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> update =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(orderMapper).update(any(), update.capture());
		assertThat(update.getValue().getParamNameValuePairs().values()).contains("ADVANCE_PAY");
		assertThat(tail.getPayStatus()).isEqualTo("NOTPAY");
	}

	@Test
	void completeZeroCashDepositCompletesDepositAndFullyCoveredTail() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 6000, 0, "NOTPAY");
		OrderPresalePaymentNode tail = node("tail", 14000, 14000, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, deposit, tail);

		service.completeZeroCashNodeIfNeeded(COMPANY_ID, ORDER_ID, "deposit");

		verify(nodeMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** AC-004：全款支付成功 → 订单 PAYED。 */
	@Test
	void completeFullMarksOrderPayed() {
		OrderPresalePaymentNode full = node("full", 17000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(full);

		service.completeFull(COMPANY_ID, ORDER_ID, "tid-full");

		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void completeTailRejectsDepositTradeReuse() {
		OrderPresalePaymentNode tail = node("tail", 222, 91, 0, "NOTPAY");
		OrderPresalePaymentNode deposit = node("deposit", 13, 9, 0, "PAYED");
		deposit.setTradeId("tid-deposit");
		when(nodeMapper.selectOne(any())).thenReturn(tail, deposit);

		assertThatThrownBy(() -> service.completeTail(COMPANY_ID, ORDER_ID, "tid-deposit"))
				.isInstanceOf(ResourceException.class);

		verify(nodeMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** 尾款完成 → 订单 PAYED。 */
	@Test
	void completeTailMarksOrderPayed() {
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);

		service.completeTail(COMPANY_ID, ORDER_ID, "tid-tail");

		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** 尾款渠道成功时订单仍为 ADVANCE_PAY：先 TAIL_PAY 再完成尾款节点。 */
	@Test
	void completeTailAfterChannelSuccessFromAdvancePayEntersTailWindowThenCompletes() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "NOTPAY");
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setPayStatus("ADVANCE_PAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail, tail);
		when(orderMapper.selectOne(any())).thenReturn(order);

		service.completeTailAfterChannelSuccess(COMPANY_ID, ORDER_ID, "tid-tail");

		verify(orderMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
		verify(nodeMapper).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void completeTailAfterChannelSuccessSkipsWhenOrderCancelled() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "NOTPAY");
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setPayStatus("TAIL_PAY");
		order.setOrderStatus("CANCEL");
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(orderMapper.selectOne(any())).thenReturn(order);

		service.completeTailAfterChannelSuccess(COMPANY_ID, ORDER_ID, "tid-tail");

		verify(nodeMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void syncOrderPayedIfTailAlreadyPaidUpdatesHeaderWhenNodePayed() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "PAYED");
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("TAIL_PAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(orderMapper.selectOne(any())).thenReturn(order);

		assertThat(service.syncOrderPayedIfTailAlreadyPaid(COMPANY_ID, ORDER_ID)).isTrue();

		verify(orderMapper).update(any(), any(LambdaUpdateWrapper.class));
		verify(nodeMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void syncOrderPayedIfTailAlreadyPaidDoesNotReviveCancelledOrder() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "PAYED");
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setOrderStatus("CANCEL");
		order.setPayStatus("CLOSED");
		when(orderMapper.selectOne(any())).thenReturn(order);

		assertThat(service.syncOrderPayedIfTailAlreadyPaid(COMPANY_ID, ORDER_ID)).isFalse();

		verify(orderMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
	}
}
