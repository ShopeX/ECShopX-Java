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

package cn.shopex.ecshopx.goods.service.items;

import java.util.Set;

/**
 * 商品 URL 别名（{@code goods_ext_config.url_key}）保留词集合，防止与 {@code /items/*} 静态子路由及前端空值字面量冲突。
 */
public final class ItemsUrlKeyReservedWords {

	public static final Set<String> ALL = Set.of("filter", "batch", "null", "undefined");

	private ItemsUrlKeyReservedWords() {}

	public static boolean isReserved(String slug) {
		return slug != null && ALL.contains(slug);
	}
}
