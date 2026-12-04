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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Web 菜单项排序请求体（@FlexibleBody(required=false) JsonNode）。
 * 取值优先级（resolveSortsNode）：body.sorts 非 null → 用之；否则 body.items 非 null → 用之；否则 body 本身为数组/对象 → 用之；标量 → 无操作。
 * 数组形态：[{id,sort}]（非对象/无 id 跳过；sort asInt 缺省 0）；对象形态：{"菜单项ID":排序值}（**仅纯数字键**，值 asInt 缺省 0）。
 * 空对集 → 直接成功无操作；逐对查项（不存在/跨菜单/跨公司 → **跳过不报错**）。
 */
@Schema(name = "ThemeWebMenuItemSortBody")
public class ThemeWebMenuItemSortBodyDoc {

	@Schema(description = "排序对数组（优先键；元素 {id,sort}）")
	public java.util.List<ThemeWebMenuItemSortPairDoc> sorts;

	@Schema(description = "排序对数组（sorts 缺失时的次选键，同构）")
	public java.util.List<ThemeWebMenuItemSortPairDoc> items;
}
