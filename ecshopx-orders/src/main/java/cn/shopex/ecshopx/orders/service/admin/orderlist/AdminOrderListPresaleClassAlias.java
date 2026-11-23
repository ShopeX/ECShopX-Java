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

package cn.shopex.ecshopx.orders.service.admin.orderlist;

import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * 后管普通单列表：前端「订单类型」仍改 {@code order_class}，预售落库是 {@code is_presale}（ECX-11173）。
 *
 * <p>{@code order_class=presale} → {@code is_presale=1}；{@code order_class=normal}（且 {@code
 * order_type=normal}）→ {@code is_presale=0}。二者均不作为真实 {@code order_class} 分发键。
 */
public final class AdminOrderListPresaleClassAlias {

	private AdminOrderListPresaleClassAlias() {}

	/** 分发用 order_class：预售别名清空（同 point/deposit）。 */
	public static String orderClassForRegistry(String orderClassParam) {
		if ("presale".equals(orderClassParam)) {
			return "";
		}
		return orderClassParam == null ? "" : orderClassParam;
	}

	/**
	 * 在 filter 上写入 {@code is_presale}（{@code "0"} / {@code "1"}）；非别名场景不写入。
	 *
	 * @param orderType request {@code order_type}
	 * @param orderClass request {@code order_class}
	 */
	public static void applyToFilter(Map<String, Object> filter, String orderType, String orderClass) {
		if (filter == null) {
			return;
		}
		if (!"normal".equalsIgnoreCase(trim(orderType))) {
			return;
		}
		String oc = trim(orderClass);
		if ("presale".equals(oc)) {
			filter.put("is_presale", "1");
		} else if ("normal".equals(oc)) {
			filter.put("is_presale", "0");
		}
	}

	/** 仅当 filter 含 {@code is_presale=0|1} 时返回 Optional 布尔；否则 empty。 */
	public static java.util.Optional<Boolean> parseIsPresaleConstraint(Object raw) {
		if (raw == null) {
			return java.util.Optional.empty();
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t)) {
			return java.util.Optional.empty();
		}
		if ("0".equals(t)) {
			return java.util.Optional.of(Boolean.FALSE);
		}
		if ("1".equals(t)) {
			return java.util.Optional.of(Boolean.TRUE);
		}
		return java.util.Optional.empty();
	}

	private static String trim(String s) {
		return s == null ? "" : s.trim();
	}
}
