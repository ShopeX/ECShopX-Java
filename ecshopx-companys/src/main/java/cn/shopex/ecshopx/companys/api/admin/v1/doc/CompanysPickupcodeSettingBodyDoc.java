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
 * 仅 OpenAPI 文档；预售提货码状态读写 POST 请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.pickupcodeSetting}（query 首个非空白值 + body 覆盖，overlay 补显式空串）→
 * {@code PickupcodeSettingRedisService.handle}（仅读 pickupcode_status 一键；键出现且非 null 触发写入，
 * 仅 Boolean true 或字面量 "true"（区分大小写）存 true，其余存 false；缺失/null 为纯读）。
 */
@Schema(
		name = "CompanysPickupcodeSettingBody",
		description = "预售提货码状态读写 POST 请求体（仅 pickupcode_status 一键生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先；缺失/null 为纯读）")
public class CompanysPickupcodeSettingBodyDoc {

	@Schema(
			description = "预售提货码开关（可选；**键出现且非 null 即触发写入**：仅 JSON 布尔 true 或字面量 \"true\"（区分大小写）存 true，"
					+ "其余（含 1/\"1\"/\"TRUE\"/空串）存 false；缺失/null 为纯读，返回 Redis 现值或未设置 false）",
			example = "true")
	public Object pickupcode_status;
}