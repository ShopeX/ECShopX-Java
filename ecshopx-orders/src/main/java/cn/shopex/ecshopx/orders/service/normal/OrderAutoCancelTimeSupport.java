/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.service.normal;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;
import org.springframework.util.StringUtils;

/** 订单 {@code auto_cancel_time} / {@code auto_cancel_seconds} 与 PHP 口径对齐（Unix 秒截止 + 剩余秒数）。 */
public final class OrderAutoCancelTimeSupport {

	/** 历史代码曾用的一年窗口（分钟），仅用于识别并纠偏旧单。 */
	public static final int LEGACY_OFFLINE_CANCEL_MINUTES = 24 * 60 * 365;

	private static final int DEFAULT_ONLINE_CANCEL_MINUTES = 15;

	/** 未配置线下转账设置时的默认自动取消（小时），与后台常见默认值一致。 */
	public static final int DEFAULT_OFFLINE_CANCEL_HOURS = 72;

	private static final long LEGACY_OFFLINE_CANCEL_WINDOW_SECONDS = (long) LEGACY_OFFLINE_CANCEL_MINUTES * 60L;

	private static final long OFFLINE_WINDOW_TOLERANCE_SECONDS = 86400L;

	private static final DateTimeFormatter LEGACY_DATE_TIME =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();

	private OrderAutoCancelTimeSupport() {}

	public static boolean isOfflinePayType(String payType) {
		if (!StringUtils.hasText(payType)) {
			return false;
		}
		String t = payType.trim();
		return "offline".equals(t) || "offline_pay".equals(t);
	}

	public static int parseOfflineCancelHours(Map<String, Object> offlinePaySetting) {
		if (offlinePaySetting == null || offlinePaySetting.isEmpty()) {
			return DEFAULT_OFFLINE_CANCEL_HOURS;
		}
		Object raw = offlinePaySetting.get("auto_cancel_time");
		if (raw instanceof Number n) {
			return Math.max(1, n.intValue());
		}
		if (raw == null) {
			return DEFAULT_OFFLINE_CANCEL_HOURS;
		}
		try {
			return Math.max(1, Integer.parseInt(String.valueOf(raw).trim()));
		} catch (Exception e) {
			return DEFAULT_OFFLINE_CANCEL_HOURS;
		}
	}

	/** 截止时间偏移：在线=分钟；线下=payment/setting 小时×60。 */
	public static int resolveCancelMinutes(
			String payType, Map<String, Object> platformSetting, Map<String, Object> offlinePaySetting) {
		if (isOfflinePayType(payType)) {
			return parseOfflineCancelHours(offlinePaySetting) * 60;
		}
		if (platformSetting == null) {
			return DEFAULT_ONLINE_CANCEL_MINUTES;
		}
		Object raw = platformSetting.get("order_cancel_time");
		if (raw instanceof Number n) {
			return Math.max(1, n.intValue());
		}
		if (raw == null) {
			return DEFAULT_ONLINE_CANCEL_MINUTES;
		}
		try {
			return Math.max(1, Integer.parseInt(String.valueOf(raw).trim()));
		} catch (Exception e) {
			return DEFAULT_ONLINE_CANCEL_MINUTES;
		}
	}

	public static long parseEpochSeconds(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return normalizeEpochMagnitude(v);
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t) || "0".equals(t) || "null".equalsIgnoreCase(t)) {
			return 0L;
		}
		if (t.chars().allMatch(Character::isDigit)) {
			try {
				return normalizeEpochMagnitude(Long.parseLong(t));
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			LocalDateTime ldt = LocalDateTime.parse(t, LEGACY_DATE_TIME);
			return ldt.atZone(DEFAULT_ZONE).toEpochSecond();
		} catch (DateTimeParseException e) {
			return 0L;
		}
	}

	private static long normalizeEpochMagnitude(long v) {
		if (v <= 0L) {
			return 0L;
		}
		if (v > 9_999_999_999L) {
			return v / 1000L;
		}
		return v;
	}

	public static long computeDeadlineEpochSeconds(long baseEpochSec, int cancelMinutes) {
		return baseEpochSec + (long) cancelMinutes * 60L;
	}

	/**
	 * 写入 API 用 {@code auto_cancel_time} / {@code auto_cancel_seconds}。
	 * 在线单误带一年窗口、线下单历史一年窗口时，按各支付方式正确配置重算展示（ECX-11587）。
	 */
	public static void putAutoCancelApiFields(
			Map<String, Object> target,
			NormalOrders order,
			Map<String, Object> platformSetting,
			Map<String, Object> offlinePaySetting,
			long nowEpochSec) {
		long createSec = order.getCreateTime() == null || order.getCreateTime() <= 0L ? nowEpochSec : order.getCreateTime();
		long cancelAt = parseEpochSeconds(order.getAutoCancelTime());
		String payType = order.getPayType();
		boolean legacyYearWindow =
				cancelAt > createSec
						&& cancelAt - createSec
								>= LEGACY_OFFLINE_CANCEL_WINDOW_SECONDS - OFFLINE_WINDOW_TOLERANCE_SECONDS;
		if (legacyYearWindow) {
			int minutes = resolveCancelMinutes(payType, platformSetting, offlinePaySetting);
			cancelAt = computeDeadlineEpochSeconds(createSec, minutes);
		}
		long remaining = cancelAt - nowEpochSec;
		target.put("auto_cancel_time", cancelAt > 0L ? String.valueOf(cancelAt) : order.getAutoCancelTime());
		target.put("auto_cancel_seconds", Math.max(0L, remaining));
	}

	public static long deadlineFromFinalPayType(
			String payType,
			Map<String, Object> platformSetting,
			Map<String, Object> offlinePaySetting,
			long baseEpochSec) {
		int minutes = resolveCancelMinutes(payType, platformSetting, offlinePaySetting);
		return computeDeadlineEpochSeconds(baseEpochSec, minutes);
	}

	public static long epochNow() {
		return Instant.now().getEpochSecond();
	}
}