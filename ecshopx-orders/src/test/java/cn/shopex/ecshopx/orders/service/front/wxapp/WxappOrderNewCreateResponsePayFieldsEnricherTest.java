package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleWxappPayFeeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappOrderNewCreateResponsePayFieldsEnricherTest {

	private static final long COMPANY_ID = 38L;
	private static final long ORDER_ID = 9001L;

	@Mock
	private NormalOrdersMapper normalOrdersMapper;

	@Mock
	private OrderPresalePaymentNodeMapper orderPresalePaymentNodeMapper;

	@Mock
	private OrderPresaleWxappPayFeeService orderPresaleWxappPayFeeService;

	private WxappOrderNewCreateResponsePayFieldsEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher =
				new WxappOrderNewCreateResponsePayFieldsEnricher(
						normalOrdersMapper, orderPresalePaymentNodeMapper, orderPresaleWxappPayFeeService);
	}

	@Test
	void enrich_nonPresale_setsPayFeeFromOrder() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(false);
		order.setPayStatus("NOTPAY");
		order.setTotalFee("19900");
		order.setFeeRate(1.0f);
		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", ORDER_ID);
		out.put("total_fee", 19900);

		enricher.enrich(COMPANY_ID, out);

		assertThat(out)
				.containsEntry("is_presale", false)
				.containsEntry("pay_status", "NOTPAY")
				.containsEntry("pay_fee", 19900)
				.doesNotContainKey("presale_type");
	}

	@Test
	void enrich_depositPresale_setsTypePayFeeAndNodeAmounts() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setPayStatus("NOTPAY");
		order.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order);
		when(orderPresaleWxappPayFeeService.peekPayFeeFen(COMPANY_ID, order)).thenReturn(OptionalInt.of(5000));

		OrderPresalePaymentNode deposit = new OrderPresalePaymentNode();
		deposit.setAmount(6000);
		OrderPresalePaymentNode tail = new OrderPresalePaymentNode();
		tail.setAmount(14000);
		when(orderPresalePaymentNodeMapper.selectOne(any(LambdaQueryWrapper.class)))
				.thenReturn(deposit)
				.thenReturn(tail);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", ORDER_ID);
		out.put("total_fee", 20000);

		enricher.enrich(COMPANY_ID, out);

		assertThat(out)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("pay_status", "NOTPAY")
				.containsEntry("pay_fee", 5000)
				.containsEntry("presale_deposit_fee", 6000)
				.containsEntry("presale_tail_fee", 14000);
	}

	@Test
	void enrich_zeroCashDepositPaid_setsPayFeeZeroAndAdvancePayStatus() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setPayStatus("ADVANCE_PAY");
		order.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order);
		when(orderPresaleWxappPayFeeService.peekPayFeeFen(COMPANY_ID, order)).thenReturn(OptionalInt.empty());

		OrderPresalePaymentNode deposit = new OrderPresalePaymentNode();
		deposit.setAmount(6000);
		OrderPresalePaymentNode tail = new OrderPresalePaymentNode();
		tail.setAmount(14000);
		when(orderPresalePaymentNodeMapper.selectOne(any(LambdaQueryWrapper.class)))
				.thenReturn(deposit)
				.thenReturn(tail);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", ORDER_ID);
		out.put("total_fee", 20000);

		enricher.enrich(COMPANY_ID, out);

		assertThat(out)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("pay_status", "ADVANCE_PAY")
				.containsEntry("pay_fee", 0)
				.containsEntry("presale_deposit_fee", 6000)
				.containsEntry("presale_tail_fee", 14000);
	}

	@Test
	void enrich_fullPresale_setsPayFeeWithoutDepositTailBreakdown() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setPayStatus("NOTPAY");
		order.setPresaleSnapshot("{\"presale_type\":\"full\"}");
		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order);
		when(orderPresaleWxappPayFeeService.peekPayFeeFen(eq(COMPANY_ID), eq(order)))
				.thenReturn(OptionalInt.of(18000));

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", ORDER_ID);
		out.put("total_fee", 18000);

		enricher.enrich(COMPANY_ID, out);

		assertThat(out)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "full")
				.containsEntry("pay_status", "NOTPAY")
				.containsEntry("pay_fee", 18000)
				.doesNotContainKey("presale_deposit_fee")
				.doesNotContainKey("presale_tail_fee");
	}
}