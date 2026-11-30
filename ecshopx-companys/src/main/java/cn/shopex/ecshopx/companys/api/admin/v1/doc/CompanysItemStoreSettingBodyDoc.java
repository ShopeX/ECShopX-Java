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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品库存显示状态读写请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.itemStoreSetting}（query 首个非空白值 + body 覆盖；
 * item_store_status 非 null 触发写）→ {@code ItemStoreSettingRedisService.setItemStoreSetting}
 * （**严格 Boolean.TRUE.equals**：仅 JSON 布尔 true 存 true；仅写此一键）。
 */
@Schema(
		name = "CompanysItemStoreSettingBody",
		description =
				"库存显示开关请求体（仅 item_store_status 一键；非 null 触发写分支——**仅 JSON 布尔 true 开启**，"
						+ "query 字符串形态/数值均存 false；缺失/null 等价读回显）")
public class CompanysItemStoreSettingBodyDoc {

	@Schema(
			description = "库存显示开关（写分支严格 Boolean.TRUE.equals：仅 JSON true 开启；"
					+ "\"true\"/\"1\"/1 等字符串与数值形态均存 false）",
			example = "true")
	public Object item_store_status;
}