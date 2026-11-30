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
 * 仅 OpenAPI 文档；自营商品起订量读写请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.itemStartNumSetting}（query 显式空串补入；item_start_num 非 null 触发写）→
 * {@code ItemStartNumSettingRedisService.setItemStartNumSetting}（!looselyEqualsFalseString 存布尔）。
 */
@Schema(
		name = "CompanysItemStartNumSettingBody",
		description = "起订量开关请求体（仅 item_start_num 一键；非 null 触发写分支，缺失/null 等价读回显）")
public class CompanysItemStartNumSettingBodyDoc {

	@Schema(
			description = "起订量开关（写分支：布尔 true、字符串 \"false\"、LEGACY 模式数值 0 判等 → 存 false；"
					+ "其余（含 \"0\"/\"true\"/数值/空串）→ 存 true；query 同名键含空串也并入）",
			example = "false")
	public Object item_start_num;
}