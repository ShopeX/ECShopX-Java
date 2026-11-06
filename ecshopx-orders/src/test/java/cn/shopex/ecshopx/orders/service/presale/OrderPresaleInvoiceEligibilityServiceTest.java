package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** ECX-10811 / F-109 开票资格评估（AC-001～003 + 边界）。 */
class OrderPresaleInvoiceEligibilityServiceTest {

	private final OrderPresaleInvoiceEligibilityService service = new OrderPresaleInvoiceEligibilityService();

	private NormalOrders order(String orderStatus, String cancelStatus) {
		NormalOrders o = new NormalOrders();
		o.setIsPresale(true);
		o.setOrderStatus(orderStatus);
		o.setCancelStatus(cancelStatus);
		return o;
	}

	private OrderPresalePaymentNode node(String type, String payStatus) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		return n;
	}

	/** AC-001：定金已付尾款未付 → disabled 并提示先完成尾款。 */
	@Test
	void depositTailUnpaidDisablesInvoice() {
		Map<String, Object> r = service.evaluate(
				order("NOTPAY", "NO_APPLY_CANCEL"),
				List.of(node("deposit", "PAYED"), node("tail", "NOTPAY")),
				"deposit");
		assertThat(r).containsEntry("invoice_request_status", "DISABLED_TAIL_UNPAID")
				.containsEntry("message", "完成尾款后才可申请开票");
	}

	/** AC-002：尾款付清 → enabled。 */
	@Test
	void tailPayedEnablesInvoice() {
		Map<String, Object> r = service.evaluate(
				order("PAYED", "NO_APPLY_CANCEL"),
				List.of(node("deposit", "PAYED"), node("tail", "PAYED")),
				"deposit");
		assertThat(r).containsEntry("invoice_request_status", "ENABLED");
	}

	/** AC-003：全款付清 → enabled。 */
	@Test
	void fullPayedEnablesInvoice() {
		Map<String, Object> r = service.evaluate(
				order("PAYED", "NO_APPLY_CANCEL"),
				List.of(node("full", "PAYED")),
				"full");
		assertThat(r).containsEntry("invoice_request_status", "ENABLED");
	}

	/** 边界：退款处理中 → blocked；交易关闭 → blocked。 */
	@Test
	void refundProcessingAndClosedBlockInvoice() {
		Map<String, Object> refund = service.evaluate(
				order("PAYED", "REFUND_PROCESS"),
				List.of(node("deposit", "PAYED"), node("tail", "PAYED")),
				"deposit");
		assertThat(refund).containsEntry("invoice_request_status", "BLOCKED_REFUND_PROCESSING");

		Map<String, Object> closed = service.evaluate(
				order("CANCEL", "NO_APPLY_CANCEL"),
				List.of(node("deposit", "PAYED"), node("tail", "PAYED")),
				"deposit");
		assertThat(closed).containsEntry("invoice_request_status", "BLOCKED_CLOSED");
	}
}
