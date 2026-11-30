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
 * 仅 OpenAPI 文档；获取 MCP 设置成功信封，对应
 * {@code ApiResult.ok(McpSettingRedisService.getSetting(companyId, requestBaseUrl))}：data 恒 3 键。
 * enabled 读 Redis mcpSetting:{companyId}（缺失/读取/解析失败静默归 false）；
 * mcp_url = ecx.mcp.public-base-url（缺省回退请求基址：X-Forwarded-Proto+Host 或 requestURL 去 URI）去尾 / + ecx.mcp.path（缺省 /api/mcp）；
 * server_name 恒 ecshopx-admin。
 */
@Schema(name = "CompanysMcpSettingGetSuccessEnvelope")
public class CompanysMcpSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "MCP 设置（恒 3 键，CompanysMcpSettingGetData）")
	public CompanysMcpSettingGetDataDoc data;

	@Schema(name = "CompanysMcpSettingGetData")
	public static class CompanysMcpSettingGetDataDoc {

		@Schema(description = "MCP 开关（布尔；存储归一：Boolean 原样 / \"1\"/\"true\"/\"yes\" 不分大小写 → true /"
				+ " \"0\"/\"false\"/\"no\" → false / 其余含缺失 → false）", example = "false")
		public Boolean enabled;

		@Schema(description = "MCP 服务端点 URL（配置 public-base-url 优先，否则请求基址；去尾 / 后拼接 mcp path）",
				example = "https://shop.example.com/api/mcp")
		public String mcp_url;

		@Schema(description = "MCP 服务名（恒 ecshopx-admin）", example = "ecshopx-admin")
		public String server_name;
	}
}