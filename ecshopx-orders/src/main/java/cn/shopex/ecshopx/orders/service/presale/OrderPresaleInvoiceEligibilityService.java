package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 预售订单开票资格（ECX-10811 / F-109）。
 *
 * <p>定金预售尾款未付 → DISABLED_TAIL_UNPAID（提示完成尾款后才可申请）；
 * 全部应付节点付清 → ENABLED；交易关闭 → BLOCKED_CLOSED；
 * 取消审核中/退款处理中 → BLOCKED_REFUND_PROCESSING（沿用现有发票规则限制）。
 */
@Service
public class OrderPresaleInvoiceEligibilityService {

	/** 开票资格状态（F-109）。 */
	public enum InvoiceStatus {
		ENABLED, DISABLED_TAIL_UNPAID, BLOCKED_CLOSED, BLOCKED_REFUND_PROCESSING
	}

	/** 评估开票资格，返回 invoice_request_status + message。 */
	public Map<String, Object> evaluate(NormalOrders order, List<OrderPresalePaymentNode> nodes, String presaleType) {
		InvoiceStatus status;
		String message;
		if ("CANCEL".equals(order.getOrderStatus())) {
			status = InvoiceStatus.BLOCKED_CLOSED;
			message = "交易关闭订单不可申请开票";
		} else if ("REFUND_PROCESS".equals(order.getCancelStatus()) || "WAIT_PROCESS".equals(order.getCancelStatus())) {
			status = InvoiceStatus.BLOCKED_REFUND_PROCESSING;
			message = "退款处理中，暂不可申请开票";
		} else if ("deposit".equals(presaleType) && !nodePayed(nodes, "tail")) {
			status = InvoiceStatus.DISABLED_TAIL_UNPAID;
			message = "完成尾款后才可申请开票";
		} else {
			status = InvoiceStatus.ENABLED;
			message = "可申请开票";
		}
		Map<String, Object> invoice = new LinkedHashMap<>();
		invoice.put("invoice_request_status", status.name());
		invoice.put("message", message);
		return invoice;
	}

	private boolean nodePayed(List<OrderPresalePaymentNode> nodes, String nodeType) {
		return nodes.stream()
				.anyMatch(n -> nodeType.equals(n.getNodeType()) && "PAYED".equals(n.getPayStatus()));
	}
}
