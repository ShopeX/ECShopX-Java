package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * 后管「退定金」露出/入口：定金节点已付且尚未进入退款流程，且订单已取消。
 *
 * <p>节点 {@code refund_status} 为方案 B 主标记；空或 {@code NONE} 视为未退。
 */
public final class OrderPresaleDepositRefundEligibility {

	public static final String REFUND_NONE = "NONE";
	public static final String REFUND_PROCESSING = "PROCESSING";
	public static final String REFUND_SUCCESS = "SUCCESS";

	private OrderPresaleDepositRefundEligibility() {}

	/** 是否可露出按钮 / 调用补退接口。 */
	public static boolean canRefundDeposit(Map<String, Object> orderInfo, OrderPresalePaymentNode depositNode) {
		if (orderInfo == null || !OrderPresaleSnapshotSupport.isPresaleFlag(orderInfo.get("is_presale"))) {
			return false;
		}
		String orderStatus = str(orderInfo.get("order_status"));
		if (!"CANCEL".equalsIgnoreCase(orderStatus) && !"REFUND_SUCCESS".equalsIgnoreCase(orderStatus)) {
			return false;
		}
		if (depositNode == null || !"PAYED".equalsIgnoreCase(safe(depositNode.getPayStatus()))) {
			return false;
		}
		return isUnrefunded(depositNode.getRefundStatus());
	}

	public static boolean isUnrefunded(String refundStatus) {
		String s = safe(refundStatus);
		return s.isEmpty() || REFUND_NONE.equalsIgnoreCase(s);
	}

	public static boolean isInFlightOrDone(String refundStatus) {
		String s = safe(refundStatus);
		return REFUND_PROCESSING.equalsIgnoreCase(s) || REFUND_SUCCESS.equalsIgnoreCase(s);
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}

	public static boolean hasText(String s) {
		return StringUtils.hasText(s);
	}
}
