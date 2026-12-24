package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingDefaults;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import java.time.Instant;
import java.util.Map;

/** Submit-path countdown for checkout paying snapshots ({@code order_cancel_time}). */
public final class OrderCheckoutSubmitExpireAtSupport {

	private static final int DEFAULT_MINUTES = 15;
	private static final int MIN_MINUTES = 5;

	private OrderCheckoutSubmitExpireAtSupport() {}

	public static long resolveSubmitExpireAtEpochSeconds(
			long companyId, OrderValiditySettingRedisReadService validitySettingReadService) {
		int minutes = resolveSubmitCancelMinutes(companyId, validitySettingReadService);
		return Instant.now().getEpochSecond() + minutes * 60L;
	}

	static int resolveSubmitCancelMinutes(
			long companyId, OrderValiditySettingRedisReadService validitySettingReadService) {
		if (validitySettingReadService == null) {
			return DEFAULT_MINUTES;
		}
		Map<String, Object> setting = validitySettingReadService.getOrderSetting(companyId);
		Object raw =
				setting != null
						? setting.get("order_cancel_time")
						: OrderValiditySettingDefaults.DEFAULTS.get("order_cancel_time");
		int minutes = intVal(raw, DEFAULT_MINUTES);
		if (minutes < MIN_MINUTES) {
			minutes = MIN_MINUTES;
		}
		return minutes;
	}

	private static int intVal(Object o, int defaultValue) {
		if (o == null) {
			return defaultValue;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}
}