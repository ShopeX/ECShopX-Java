package cn.shopex.ecshopx.orders.service.presale;

import java.util.Map;
import org.springframework.util.StringUtils;

/** 预售订单列表/C 端 {@code order_status_msg}（支付阶段；履约阶段走通用文案）。 */
public final class OrderPresaleListStatusSupport {

	private OrderPresaleListStatusSupport() {}

	/**
	 * 预售支付阶段文案；返回 null 表示走 {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderDetailStatusAppApplier} 默认逻辑。
	 */
	public static String tryResolvePaymentPhaseMessage(Map<String, Object> order) {
		if (!OrderPresaleSnapshotSupport.isPresaleFlag(order.get("is_presale"))) {
			return null;
		}
		String cancelStatus = str(order.get("cancel_status"));
		if ("WAIT_PROCESS".equals(cancelStatus) || "REFUND_PROCESS".equals(cancelStatus)) {
			// 定金/尾款阶段库表仍为 NOTPAY，与普通已付单取消一致走 PAYED_WAIT_PROCESS + confirmcancel
			order.put("order_status_des", "PAYED_WAIT_PROCESS");
			return "退款处理中";
		}
		String orderStatus = str(order.get("order_status"));
		if (!"NOTPAY".equals(orderStatus) && !"PART_PAYMENT".equals(orderStatus)) {
			return null;
		}
		String payStatus = str(order.get("pay_status"));
		String presaleType = str(order.get("presale_type"));
		if (!StringUtils.hasText(presaleType)) {
			presaleType = OrderPresaleSnapshotSupport.presaleType(str(order.get("presale_snapshot")));
		}
		if ("NOTPAY".equals(payStatus)) {
			if ("full".equals(presaleType)) {
				order.put("order_status_des", "PRESALE_WAIT_FULL");
				return "待付全款";
			}
			if ("deposit".equals(presaleType)) {
				order.put("order_status_des", "PRESALE_WAIT_DEPOSIT");
				return "待付定金";
			}
			return null;
		}
		if ("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus)) {
			order.put("order_status_des", "PRESALE_WAIT_TAIL");
			return "待付尾款";
		}
		return null;
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o);
	}
}