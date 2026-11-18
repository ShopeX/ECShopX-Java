package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预售预计发货（ECX-10805 / F-106）：从订单快照与支付节点计算 {@code estimated_ship_at}。
 *
 * <p>{@code specified_date}：全部应付节点付清后取快照 {@code ship_date}；
 * {@code tail_days}：尾款节点付清后 {@code tail.pay_time + ship_days}。
 */
@Service
public class OrderPresaleEstimatedShipService {

	private static final int SECONDS_PER_DAY = 86_400;

	public Map<String, Object> buildShipping(String presaleSnapshotJson, List<OrderPresalePaymentNode> nodes) {
		Map<String, Object> shipping = new LinkedHashMap<>();
		String rule = OrderPresaleSnapshotSupport.shipRule(presaleSnapshotJson);
		Integer shipDate = OrderPresaleSnapshotSupport.shipDateEpoch(presaleSnapshotJson);
		Integer shipDays = OrderPresaleSnapshotSupport.shipDays(presaleSnapshotJson);
		if (rule != null) {
			shipping.put("ship_rule", rule);
		}
		if (shipDate != null) {
			shipping.put("ship_date", shipDate);
		}
		if (shipDays != null) {
			shipping.put("ship_days", shipDays);
		}
		if (!StringUtils.hasText(rule)) {
			shipping.put("estimated_ship_status", "pending_rule");
			return shipping;
		}
		if ("specified_date".equals(rule)) {
			applySpecifiedDateRule(shipping, shipDate, nodes);
			return shipping;
		}
		if ("tail_days".equals(rule)) {
			applyTailDaysRule(shipping, shipDays, nodes);
			return shipping;
		}
		shipping.put("estimated_ship_status", "pending_rule");
		return shipping;
	}

	/** {@code status=confirmed} 时镜像到 {@code orderInfo}，便于只读 orderInfo 的 C 端壳。 */
	public static void mirrorConfirmedShipAt(Map<String, Object> orderInfo, Map<String, Object> presaleDetail) {
		if (orderInfo == null || presaleDetail == null) {
			return;
		}
		Object shippingObj = presaleDetail.get("shipping");
		if (!(shippingObj instanceof Map<?, ?> raw)) {
			return;
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> shipping = (Map<String, Object>) raw;
		if (!"confirmed".equals(String.valueOf(shipping.get("estimated_ship_status")))) {
			return;
		}
		Object at = shipping.get("estimated_ship_at");
		if (at != null) {
			orderInfo.put("estimated_ship_at", at);
		}
	}

	private static void applySpecifiedDateRule(
			Map<String, Object> shipping, Integer shipDate, List<OrderPresalePaymentNode> nodes) {
		if (!allPayableNodesPaid(nodes)) {
			shipping.put("estimated_ship_status", "pending_tail_pay");
			return;
		}
		if (shipDate == null || shipDate <= 0) {
			shipping.put("estimated_ship_status", "pending_rule");
			return;
		}
		shipping.put("estimated_ship_status", "confirmed");
		shipping.put("estimated_ship_at", shipDate);
	}

	private static void applyTailDaysRule(
			Map<String, Object> shipping, Integer shipDays, List<OrderPresalePaymentNode> nodes) {
		OrderPresalePaymentNode tail = findNode(nodes, "tail");
		if (tail == null || !"PAYED".equals(tail.getPayStatus())) {
			shipping.put("estimated_ship_status", "pending_tail_pay");
			return;
		}
		Integer payTime = tail.getPayTime();
		if (payTime == null || payTime <= 0) {
			shipping.put("estimated_ship_status", "pending_tail_pay");
			return;
		}
		if (shipDays == null || shipDays < 1) {
			shipping.put("estimated_ship_status", "pending_rule");
			return;
		}
		long estimated = payTime.longValue() + (long) shipDays * SECONDS_PER_DAY;
		shipping.put("estimated_ship_status", "confirmed");
		shipping.put("estimated_ship_at", estimated > Integer.MAX_VALUE ? (int) Integer.MAX_VALUE : (int) estimated);
	}

	private static boolean allPayableNodesPaid(List<OrderPresalePaymentNode> nodes) {
		if (nodes == null || nodes.isEmpty()) {
			return false;
		}
		for (OrderPresalePaymentNode node : nodes) {
			if ("CLOSED".equals(node.getPayStatus())) {
				continue;
			}
			if (!"PAYED".equals(node.getPayStatus())) {
				return false;
			}
		}
		return true;
	}

	private static OrderPresalePaymentNode findNode(List<OrderPresalePaymentNode> nodes, String type) {
		if (nodes == null) {
			return null;
		}
		for (OrderPresalePaymentNode node : nodes) {
			if (type.equals(node.getNodeType())) {
				return node;
			}
		}
		return null;
	}
}