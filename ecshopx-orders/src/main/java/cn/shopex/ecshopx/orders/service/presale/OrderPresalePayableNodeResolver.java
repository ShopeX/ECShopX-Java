package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import java.util.Map;
import org.springframework.util.StringUtils;

/** 按订单 pay_status 解析当前待付预售节点类型（与支付回调、列表一致）。 */
public final class OrderPresalePayableNodeResolver {

	private OrderPresalePayableNodeResolver() {}

	public static String resolveFromRow(Map<String, Object> row) {
		String payStatus = str(row.get("pay_status"));
		if ("NOTPAY".equals(payStatus)) {
			return "full".equals(presaleTypeOfRow(row)) ? "full" : "deposit";
		}
		if ("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus)) {
			return "tail";
		}
		return null;
	}

	public static String resolveFromOrder(NormalOrders order) {
		if (order == null) {
			return null;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("NOTPAY".equals(payStatus)) {
			return "full".equals(presaleTypeOfOrder(order)) ? "full" : "deposit";
		}
		if ("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus)) {
			return "tail";
		}
		return null;
	}

	private static String presaleTypeOfRow(Map<String, Object> row) {
		String type = str(row.get("presale_type"));
		if (StringUtils.hasText(type)) {
			return type;
		}
		Object snap = row.get("presale_snapshot");
		return snap == null ? "" : OrderPresaleSnapshotSupport.presaleType(String.valueOf(snap));
	}

	private static String presaleTypeOfOrder(NormalOrders order) {
		if (order.getPresaleSnapshot() != null
				&& order.getPresaleSnapshot().contains("\"presale_type\":\"full\"")) {
			return "full";
		}
		return "deposit";
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}
}