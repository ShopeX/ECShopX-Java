package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;

public final class OrderCheckoutScope {

	private OrderCheckoutScope() {}

	public static boolean usesPayThenCreate(
			OrderValiditySettingRedisReadService settingReadService,
			long companyId,
			String orderType,
			String payType,
			int totalFee) {
		boolean switchOn =
				settingReadService != null && settingReadService.createOrderAfterPayEnabled(companyId);
		return usesPayThenCreate(switchOn, orderType, payType, totalFee);
	}

	public static boolean usesPayThenCreate(boolean switchOn, String orderType, String payType, int totalFee) {
		if (!switchOn || totalFee == 0) {
			return false;
		}
		String type = orderType == null ? "" : orderType.trim().toLowerCase();
		if ("membercard".equals(type)) {
			return false;
		}
		String pay = payType == null ? "" : payType.trim().toLowerCase();
		if ("offline_pay".equals(pay) || "offline".equals(pay) || "cod".equals(pay)) {
			return false;
		}
		return switch (type) {
			case "normal",
					"service",
					"normal_seckill",
					"service_seckill",
					"normal_groups",
					"service_groups",
					"groups",
					"bargain",
					"normal_bargain",
					"normal_drug",
					"normal_shopguide",
					"normal_community",
					"normal_employee_purchase",
					"normal_pointsmall",
					"normal_excard",
					"supplier_order" -> true;
			default -> false;
		};
	}
}