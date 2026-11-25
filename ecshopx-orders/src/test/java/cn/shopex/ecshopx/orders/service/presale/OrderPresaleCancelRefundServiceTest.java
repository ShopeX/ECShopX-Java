package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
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
	OrdersPresaleRefundExecutor refundExecutor;

	OrderPresaleCancelRefundService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@BeforeEach
	void setUp() {
		service = new OrderPresaleCancelRefundService(nodeMapper, tailTimeoutService, refundExecutor);
	}

	@Test
	void notPayCancelNoLongerRefundsDepositPhase() {
		NormalOrders order = presaleOrder("ADVANCE_PAY", "NOTPAY");
		var outcome = service.onNotPayCancel(order, "用户取消");

		assertThat(outcome.needsReadyRefund()).isFalse();
		verify(refundExecutor, never()).execute(anyLong(), anyLong(), any(), any());
	}

	@Test
	void payedCancelDepositPhaseNeedsReadyRefundBeforeTailWindow() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(false);
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		NormalOrders order = presaleOrder("ADVANCE_PAY", "NOTPAY");
		var outcome = service.onPayedCancel(order, "PENDING", "用户取消");

		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision()).isNotNull();
		assertThat(outcome.decision().refundDeposit()).isTrue();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(5700);
		verify(refundExecutor, never()).execute(anyLong(), anyLong(), any(), any());
	}

	@Test
	void payedCancelDepositPhaseCloseOnlyInTailWindowNonRefundable() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(true);
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail, tail);

		NormalOrders order = presaleOrder("TAIL_PAY", "NOTPAY");
		var outcome = service.onPayedCancel(order, "PENDING", "用户取消");

		assertThat(outcome.needsReadyRefund()).isTrue();
		assertThat(outcome.decision().refundDeposit()).isFalse();
		assertThat(OrderPresaleCancelRefundService.cashOf(outcome.decision())).isEqualTo(0);
		verify(refundExecutor, never()).execute(anyLong(), anyLong(), any(), any());
	}

	@Test
	void payedCancelSkipsWhenFullPresaleRefundViaExecutor() {
		OrderPresalePaymentNode full = node("full", "PAYED", 10000, 0);
		when(nodeMapper.selectOne(any())).thenReturn(full);

		NormalOrders order = presaleFullOrder();
		var outcome = service.onPayedCancel(order, "PENDING", "取消");

		assertThat(outcome.skipStandardPayedRefund()).isTrue();
		assertThat(outcome.needsReadyRefund()).isFalse();
		verify(refundExecutor).execute(eq(COMPANY_ID), eq(ORDER_ID), any(), eq("取消"));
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
		n.setPointFee(pointFee);
		n.setDepositFee(0);
		return n;
	}
}
