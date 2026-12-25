package cn.shopex.ecshopx.orders.service.audit;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;

public final class OrderAuditShipGuard {
	private OrderAuditShipGuard() {}

	public static void assertApprovedForShip(NormalOrders order) {
		if (order == null) {
			return;
		}
		if ("PAYED".equalsIgnoreCase(safe(order.getOrderStatus()))
				&& "processing".equalsIgnoreCase(safe(order.getAuditStatus()))) {
			throw new ResourceException("订单未审核通过，不能发货");
		}
	}

	private static String safe(String v) {
		return v == null ? "" : v.trim();
	}
}