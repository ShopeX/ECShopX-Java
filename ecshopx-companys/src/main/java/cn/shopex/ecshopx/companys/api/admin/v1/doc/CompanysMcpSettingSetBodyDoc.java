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
 * 仅 OpenAPI 文档；保存 MCP 设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code McpSettingController.setMcpSetting}（query 首个非空白值 + body 覆盖）→
 * {@code McpSettingRedisService.saveSetting}（仅读 enabled 一键：Boolean 原样 / "1"/"true"/"yes" 不分大小写 → true /
 * "0"/"false"/"no" → false / 其余含缺失 → false；整键覆盖写入）。
 */
@Schema(
		name = "CompanysMcpSettingSetBody",
		description = "保存 MCP 设置请求体（仅 enabled 一键生效，其余键忽略；"
				+ "**未传键会被重置为 false**；query 与 body 同名键 body 优先）")
public class CompanysMcpSettingSetBodyDoc {

	@Schema(
			description = "MCP 开关（可选；Boolean true / \"1\"/\"true\"/\"yes\"（不分大小写）存 true；"
					+ "Boolean false / \"0\"/\"false\"/\"no\" / 缺失/其他值存 false）",
			example = "true")
	public Object enabled;
}