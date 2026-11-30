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
 * 仅 OpenAPI 文档；删除外部小程序路径成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}（WxExternalRoutesController:82）。
 * 副作用（{@code WxExternalRoutesDeleteService.deleteWxExternalRoutes}:34-53）：
 * 按 company_id + **wx_external_routes_id** 删除 wx_external_routes 行
 * （路径变量名为 wx_external_config_id，但服务实际按路径表主键删除——代码事实）。
 * **无存在性检查**：id 不存在删除 0 行仍 status=true。
 */
@Schema(name = "CompanysWxExternalRoutesDeleteSuccessEnvelope")
public class CompanysWxExternalRoutesDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public CompanysWxExternalRoutesDeleteDataDoc data;

	@Schema(name = "CompanysWxExternalRoutesDeleteData")
	public static class CompanysWxExternalRoutesDeleteDataDoc {

		@Schema(description = "固定 true（路径行已删除；id 不存在时亦 true）", example = "true")
		public Boolean status;
	}
}