package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPresaleWxappPayFeeServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;
	private static final String SNAPSHOT =
			"{\"presale_type\":\"deposit\",\"tail_start\":1790000000,\"tail_end\":1790008640}";

	@Mock
	OrderPresalePaymentNodeMapper nodeMapper;

	@Mock
	OrderPresaleTailTimeoutService tailTimeoutService;

	@Mock
	OrderPresalePaymentStateService paymentStateService;

	OrderPresaleWxappPayFeeService service;

	@BeforeEach
	void setUp() {
		service = new OrderPresaleWxappPayFeeService(nodeMapper, paymentStateService, tailTimeoutService);
	}

	@Test
	void requirePayFeeUsesDepositNodeCashPayable() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 1000, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);
		when(paymentStateService.cashPayable(deposit)).thenReturn(5000);

		NormalOrders order = presaleOrder("NOTPAY");
		assertThat(service.requirePayFeeFen(COMPANY_ID, order)).isEqualTo(5000);
	}

	@Test
	void tailPaymentEntersTailWindowWhenAdvancePay() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(true);
		when(paymentStateService.cashPayable(tail)).thenReturn(4000);

		NormalOrders order = presaleOrder("ADVANCE_PAY");
		assertThat(service.requirePayFeeFen(COMPANY_ID, order)).isEqualTo(4000);
		verify(paymentStateService).enterTailWindow(COMPANY_ID, ORDER_ID);
	}

	@Test
	void requirePayFeeRejectedWhenOrderCancelled() {
		NormalOrders order = presaleOrder("TAIL_PAY");
		order.setOrderStatus("CANCEL");
		assertThatThrownBy(() -> service.requirePayFeeFen(COMPANY_ID, order))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("取消");
	}

	@Test
	void tailPaymentRejectedOutsideWindow() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(false);

		NormalOrders order = presaleOrder("TAIL_PAY");
		assertThatThrownBy(() -> service.requirePayFeeFen(COMPANY_ID, order))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("尾款");
	}

	@Test
	void peekPayFeeEmptyWhenAdvancePayOutsideTailWindow() {
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(false);

		NormalOrders order = presaleOrder("ADVANCE_PAY");
		assertThat(service.peekPayFeeFen(COMPANY_ID, order)).isEmpty();
	}

	@Test
	void peekPayFeeReturnsTailCashWhenInTailWindow() {
		OrderPresalePaymentNode tail = node("tail", 4000, 0, 0, "NOTPAY");
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(tailTimeoutService.inTailWindow(eq(SNAPSHOT), anyInt())).thenReturn(true);
		when(paymentStateService.cashPayable(tail)).thenReturn(4000);

		NormalOrders order = presaleOrder("ADVANCE_PAY");
		assertThat(service.peekPayFeeFen(COMPANY_ID, order)).hasValue(4000);
	}

	private NormalOrders presaleOrder(String payStatus) {
		NormalOrders o = new NormalOrders();
		o.setCompanyId(COMPANY_ID);
		o.setOrderId(ORDER_ID);
		o.setIsPresale(true);
		o.setPayStatus(payStatus);
		o.setPresaleSnapshot(SNAPSHOT);
		return o;
	}

	private static OrderPresalePaymentNode node(
			String type, int amount, int pointFee, int depositFee, String payStatus) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setOrderId(ORDER_ID);
		n.setCompanyId(COMPANY_ID);
		n.setNodeType(type);
		n.setAmount(amount);
		n.setPointFee(pointFee);
		n.setDepositFee(depositFee);
		n.setPayStatus(payStatus);
		return n;
	}
}