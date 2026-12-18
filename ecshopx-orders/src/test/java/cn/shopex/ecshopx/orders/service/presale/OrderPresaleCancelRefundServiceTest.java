package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPresaleCancelRefundServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;
	private static final String SNAPSHOT =
			"{\"presale_type\":\"deposit\",\"deposit_refundable\":false,\"tail_start\":1790000000,\"tail_end\":1790008640}";

	@Mock
	OrderPresalePaymentNodeMapper nodeMapper;

	@Mock
	OrderPresaleTailTimeoutService tailTimeoutService;

	@Mock
	OrderPresaleNodeRefundMarker nodeRefundMarker;

	OrderPresaleCancelRefundService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@BeforeEach
	void setUp() {
		service = new OrderPresaleCancelRefundService(nodeMapper, tailTimeoutService, nodeRefundMarker);
	}

	@Test
	void notPayCancelNoLongerRefundsDepositPhase() {
		NormalOrders order = presaleOrder("ADVANCE_PAY", "NOTPAY");
		var outcome = service.onNotPayCancel(order, "用户取消");

		assertThat(outcome.needsReadyRefund()).isFalse();
	}

	@Test
	void payedCancelDepositPhaseNeedsReadyRefundBeforeTailWindow() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(false);
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("ADVANCE_PAY", "NOTPAY");
		var outcome = service.onPayedCancel(order, "PENDING", "用户取消", false);

		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision()).isNotNull();
		assertThat(outcome.decision().refundDeposit()).isTrue();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(5700);
	}

	@Test
	void buyerCancelInTailWindowNonRefundableNeedsNoReadyRefund() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(true);
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail, tail);

		NormalOrders order = presaleOrder("TAIL_PAY", "NOTPAY");
		var outcome = service.onPayedCancel(order, "PENDING", "用户取消", false);

		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.needsReadyRefund()).isFalse();
		assertThat(outcome.decision().refundDeposit()).isFalse();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(0);
	}

	@Test
	void adminCancelInTailWindowNonRefundableStillRefundsDeposit() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(true);
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("TAIL_PAY", "NOTPAY");
		var outcome = service.onPayedCancel(order, "PENDING", "后管取消", true);

		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision().refundDeposit()).isTrue();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(5700);
	}

	@Test
	void payedCancelFullPresaleNeedsReadyRefundLikeNormalOrder() {
		OrderPresalePaymentNode full = node("full", "PAYED", 10000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(full);

		NormalOrders order = presaleFullOrder();
		var outcome = service.onPayedCancel(order, "PENDING", "取消", false);

		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision()).isNotNull();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(10000);
	}

	@Test
	void buyerCancelWaitShipNonRefundableRefundsTailOnly() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 0);
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("PAYED", "PAYED");
		var outcome = service.onPayedCancel(order, "PENDING", "取消", false);

		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.decision().refundDeposit()).isFalse();
		assertThat(outcome.decision().refundTail()).isTrue();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(14000);
	}

	@Test
	void adminCancelWaitShipNonRefundableRefundsDepositAndTail() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 0);
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("PAYED", "PAYED");
		var outcome = service.onPayedCancel(order, "PENDING", "后管取消", true);

		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision().refundDeposit()).isTrue();
		assertThat(outcome.decision().refundTail()).isTrue();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(20000);
	}

	@Test
	void buildReadyRefundSlices_closeOnlyReturnsEmptyNoZeroYuanSlice() {
		OrderPresaleRefundPolicy.Decision closeOnly =
				new OrderPresaleRefundPolicy.Decision(false, 0, 0, false, 0, 0, true, false);
		List<OrderPresaleCancelRefundService.NodeReadyRefundSlice> slices =
				service.buildReadyRefundSlices(presaleOrder("TAIL_PAY", "NOTPAY"), closeOnly);
		assertThat(slices).isEmpty();
	}

	@Test
	void buildReadyRefundSlices_splitsDepositAndTailByTradeId() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 0);
		deposit.setTradeId("tid-d");
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 0);
		tail.setTradeId("tid-t");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, 6000, 0, true, 14000, 0, false, true);
		List<OrderPresaleCancelRefundService.NodeReadyRefundSlice> slices =
				service.buildReadyRefundSlices(presaleOrder("PAYED", "PAYED"), decision);

		assertThat(slices).hasSize(2);
		assertThat(slices.get(0).nodeType()).isEqualTo("deposit");
		assertThat(slices.get(0).tradeId()).isEqualTo("tid-d");
		assertThat(slices.get(0).refundFee()).isEqualTo(6000);
		assertThat(slices.get(1).nodeType()).isEqualTo("tail");
		assertThat(slices.get(1).tradeId()).isEqualTo("tid-t");
		assertThat(slices.get(1).refundFee()).isEqualTo(14000);
	}

	@Test
	void buildReadyRefundSlices_depositPhaseUsesMainOrderPointUse() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		deposit.setTradeId("tid-d");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		NormalOrders order = presaleOrder("ADVANCE_PAY", "NOTPAY");
		order.setPointUse(3);
		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, 5700, 1, false, 0, 0, false, true);
		List<OrderPresaleCancelRefundService.NodeReadyRefundSlice> slices =
				service.buildReadyRefundSlices(order, decision);

		assertThat(slices).hasSize(1);
		assertThat(slices.get(0).refundFee()).isEqualTo(5700);
		assertThat(slices.get(0).refundPoint()).isEqualTo(3);
	}

	@Test
	void buildReadyRefundSlices_bothPaid_depositHoldsMainPointsTailZero() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 0);
		deposit.setTradeId("tid-d");
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 0);
		tail.setTradeId("tid-t");
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("PAYED", "PAYED");
		order.setPointUse(3);
		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, 6000, 0, true, 14000, 0, false, true);
		List<OrderPresaleCancelRefundService.NodeReadyRefundSlice> slices =
				service.buildReadyRefundSlices(order, decision);

		assertThat(slices).hasSize(2);
		assertThat(slices.get(0).refundPoint()).isEqualTo(3);
		assertThat(slices.get(1).refundPoint()).isZero();
	}

	@Test
	void buildReadyRefundSlices_cashWithoutTradeIdThrows() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 0);
		deposit.setTradeId(null);
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, 5700, 300, false, 0, 0, false, true);
		assertThatThrownBy(
						() -> service.buildReadyRefundSlices(presaleOrder("ADVANCE_PAY", "NOTPAY"), decision))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("缺少支付单");
	}

	private NormalOrders presaleOrder(String payStatus, String orderStatus) {
		NormalOrders o = new NormalOrders();
		o.setCompanyId(COMPANY_ID);
		o.setOrderId(ORDER_ID);
		o.setIsPresale(true);
		o.setPayStatus(payStatus);
		o.setOrderStatus(orderStatus);
		o.setPresaleSnapshot(SNAPSHOT);
		return o;
	}

	private NormalOrders presaleFullOrder() {
		NormalOrders o = presaleOrder("PAYED", "PAYED");
		o.setPresaleSnapshot("{\"presale_type\":\"full\"}");
		return o;
	}

	private static OrderPresalePaymentNode node(String type, String payStatus, int amount, int pointFee) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setCompanyId(COMPANY_ID);
		n.setOrderId(ORDER_ID);
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setAmount(amount);
		n.setPointUse(pointFee);
		n.setPointFee(pointFee);
		n.setDepositFee(0);
		return n;
	}
}
