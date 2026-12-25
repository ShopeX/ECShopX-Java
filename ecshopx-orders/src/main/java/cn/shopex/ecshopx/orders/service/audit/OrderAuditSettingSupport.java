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

package cn.shopex.ecshopx.orders.service.audit;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class OrderAuditSettingSupport {

	private static final Pattern TIME = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$");

	private OrderAuditSettingSupport() {}

	public static boolean isAuditEnabled(Map<String, Object> setting) {
		return enabled(setting, "order_audit_enabled");
	}

	public static boolean isAutoAuditEnabled(Map<String, Object> setting) {
		return enabled(setting, "order_auto_audit_enabled");
	}

	public static List<String> autoAuditTimes(Map<String, Object> setting) {
		if (setting == null) {
			return List.of();
		}
		try {
			return normalizeTimes(setting.get("order_auto_audit_times"));
		} catch (ResourceException ex) {
			return List.of();
		}
	}

	public static List<String> normalizeTimes(Object raw) {
		if (raw == null) {
			return List.of();
		}
		List<?> items;
		if (raw instanceof List<?> list) {
			items = list;
		} else {
			String s = String.valueOf(raw).trim();
			if (s.isEmpty() || "[]".equals(s)) {
				return List.of();
			}
			throw new ResourceException("自动审单时间点格式错误");
		}
		LinkedHashSet<String> seen = new LinkedHashSet<>();
		List<String> out = new ArrayList<>();
		for (Object item : items) {
			String t = item == null ? "" : String.valueOf(item).trim();
			if (!TIME.matcher(t).matches()) {
				throw new ResourceException("自动审单时间点格式错误");
			}
			if (!seen.add(t)) {
				throw new ResourceException("自动审单时间点不能重复");
			}
			out.add(t);
		}
		return List.copyOf(out);
	}

	private static boolean enabled(Map<String, Object> setting, String key) {
		if (setting == null) {
			return false;
		}
		Object v = setting.get(key);
		if (v instanceof Number n) {
			return n.intValue() == 1;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		String s = v == null ? "" : String.valueOf(v).trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}
}