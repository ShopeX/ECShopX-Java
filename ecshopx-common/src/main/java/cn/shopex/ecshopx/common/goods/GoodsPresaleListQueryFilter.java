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

package cn.shopex.ecshopx.common.goods;

import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * F-211（ECX-10977）：后台商品列表 {@code is_presale} / {@code exclude_presale} 筛选，与 {@code goods_presale_config} 有效预售口径一致。
 */
public final class GoodsPresaleListQueryFilter {

	public static final String EXISTS_SQL_ITEMS =
			activePresaleExistsSql("items.goods_id");
	public static final String EXISTS_SQL_SUPPLIER_ITEMS =
			activePresaleExistsSql("supplier_items.goods_id");

	private GoodsPresaleListQueryFilter() {
	}

	/** {@code is_presale=1} 仅预售；{@code 0} 仅非预售；{@code exclude_presale=1} 等价于 0。 */
	public static Integer resolvePresaleGoodsFilter(Map<String, Object> p) {
		if (p == null) {
			return null;
		}
		if (p.containsKey("is_presale")) {
			Integer parsed = parseZeroOneFilter(p.get("is_presale"));
			if (parsed != null) {
				return parsed;
			}
		}
		if (p.containsKey("exclude_presale") && truthy(p.get("exclude_presale"))) {
			return 0;
		}
		return null;
	}

	public static String activePresaleExistsSql(String goodsIdColumnRef) {
		return "SELECT 1 FROM goods_presale_config gpc WHERE gpc.goods_id = "
				+ goodsIdColumnRef
				+ " AND gpc.enabled = 1 AND gpc.end_status <> 'ended'";
	}

	private static Integer parseZeroOneFilter(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			int v = n.intValue();
			return v == 0 || v == 1 ? v : null;
		}
		String s = raw.toString().trim();
		if ("0".equals(s)) {
			return 0;
		}
		if ("1".equals(s)) {
			return 1;
		}
		return null;
	}

	private static boolean truthy(Object o) {
		if (o == null) {
			return false;
		}
		if (o instanceof Boolean b) {
			return b;
		}
		String s = o.toString().trim();
		return "true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s);
	}
}