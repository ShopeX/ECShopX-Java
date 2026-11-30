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
 * 仅 OpenAPI 文档；保存 MCP 设置成功信封，对应
 * {@code ApiResult.ok(McpSettingRedisService.saveSetting(...))}：保存后回读 getSetting，data 恒 3 键
 * （enabled/mcp_url/server_name，与 GET 同构，复用 CompanysMcpSettingGetData）。
 * 整键覆盖写 Redis mcpSetting:{companyId}；写入异常抛 IllegalStateException → HTTP 500 固定「服务器内部错误」。
 */
@Schema(name = "CompanysMcpSettingSetSuccessEnvelope")
public class CompanysMcpSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后回读结果（恒 3 键，CompanysMcpSettingGetData）")
	public CompanysMcpSettingGetSuccessEnvelopeDoc.CompanysMcpSettingGetDataDoc data;
}