package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.PresaleTailPayNoticeSchedulePort;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

@ExtendWith(MockitoExtension.class)
class OrderPresaleListPayableEnricherTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock
	OrderPresalePaymentNodeMapper nodeMapper;

	@Mock
	ObjectProvider<PresaleTailPayNoticeSchedulePort> tailPayNoticeSchedulePort;

	@Mock
	ObjectProvider<cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort> limitReservationPort;

	@Mock
	OrderPresaleTailTimeoutService tailTimeoutService;

	OrderPresalePaymentStateService paymentStateService;
	OrderPresaleListPayableEnricher enricher;

	@BeforeEach
	void setUp() {
		paymentStateService =
				new OrderPresalePaymentStateService(nodeMapper, null, tailPayNoticeSchedulePort, limitReservationPort,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		enricher = new OrderPresaleListPayableEnricher(nodeMapper, paymentStateService, tailTimeoutService);
	}

	@Test
	void resolvePayableNodeTypeForDepositAndTail() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("presale_type", "deposit");
		row.put("pay_status", "NOTPAY");
		assertThat(OrderPresalePayableNodeResolver.resolveFromRow(row)).isEqualTo("deposit");
		row.put("pay_status", "TAIL_PAY");
		assertThat(OrderPresalePayableNodeResolver.resolveFromRow(row)).isEqualTo("tail");
	}

	@Test
	void enrichRowsSetsCashPayableFromDepositNode() {
		OrderPresalePaymentNode deposit = node("deposit", 6000, 1000, 0, "NOTPAY");
		when(nodeMapper.selectList(any())).thenReturn(List.of(deposit));

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", "deposit");
		row.put("pay_status", "NOTPAY");
		row.put("order_id", ORDER_ID);

		enricher.enrichRows(COMPANY_ID, List.of(row));

		assertThat(row).containsEntry("presale_payable_fee", 5000);
	}

	@Test
	void enrichRowsSkipsPayedNode() {
		OrderPresalePaymentNode full = node("full", 10000, 0, 0, "PAYED");
		when(nodeMapper.selectList(any())).thenReturn(List.of(full));

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", "full");
		row.put("pay_status", "NOTPAY");
		row.put("order_id", ORDER_ID);

		enricher.enrichRows(COMPANY_ID, List.of(row));

		assertThat(row).doesNotContainKey("presale_payable_fee");
	}

	@Test
	void enrichRowsSkipsTailWhenAdvancePayOutsideWindow() {
		OrderPresalePaymentNode tail = node("tail", 14000, 0, 0, "NOTPAY");
		when(nodeMapper.selectList(any())).thenReturn(List.of(tail));
		when(tailTimeoutService.inTailWindow(anyString(), anyInt())).thenReturn(false);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", "deposit");
		row.put("pay_status", "ADVANCE_PAY");
		row.put("presale_snapshot", "{\"presale_type\":\"deposit\",\"tail_start\":1790000000}");
		row.put("order_id", ORDER_ID);

		enricher.enrichRows(COMPANY_ID, List.of(row));

		assertThat(row).doesNotContainKey("presale_payable_fee");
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