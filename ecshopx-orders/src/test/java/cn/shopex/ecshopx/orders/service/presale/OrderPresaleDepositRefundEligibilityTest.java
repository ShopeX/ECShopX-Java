package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderPresaleDepositRefundEligibilityTest {

	@Test
	@DisplayName("已取消+定金已付+未退：可补退")
	void cancelPaidUnrefundedAllows() {
		Map<String, Object> order = order("CANCEL");
		OrderPresalePaymentNode deposit = deposit("PAYED", null);
		assertThat(OrderPresaleDepositRefundEligibility.canRefundDeposit(order, deposit)).isTrue();
	}

	@Test
	@DisplayName("PROCESSING 中不可再补退")
	void processingBlocks() {
		Map<String, Object> order = order("CANCEL");
		OrderPresalePaymentNode deposit = deposit("PAYED", "PROCESSING");
		assertThat(OrderPresaleDepositRefundEligibility.canRefundDeposit(order, deposit)).isFalse();
	}

	@Test
	@DisplayName("非取消态不露出")
	void notCancelBlocks() {
		Map<String, Object> order = order("PAYED");
		OrderPresalePaymentNode deposit = deposit("PAYED", "NONE");
		assertThat(OrderPresaleDepositRefundEligibility.canRefundDeposit(order, deposit)).isFalse();
	}

	private static Map<String, Object> order(String status) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("is_presale", true);
		m.put("order_status", status);
		m.put("company_id", 1L);
		m.put("order_id", 2L);
		return m;
	}

	private static OrderPresalePaymentNode deposit(String payStatus, String refundStatus) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setNodeType("deposit");
		n.setPayStatus(payStatus);
		n.setRefundStatus(refundStatus);
		n.setAmount(1000);
		return n;
	}
}
