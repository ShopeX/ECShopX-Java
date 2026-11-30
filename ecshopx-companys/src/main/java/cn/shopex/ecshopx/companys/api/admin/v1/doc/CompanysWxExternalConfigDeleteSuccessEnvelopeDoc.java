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
 * 仅 OpenAPI 文档；删除外部小程序配置成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}（WxExternalConfigController:139）。
 * 副作用（{@code WxExternalConfigDeleteService.deleteWxExternalConfig}:41-65，@Transactional）：
 * 按 company_id + wx_external_config_id 删除 wx_external_config 行，并级联删除
 * wx_external_routes 同配置路径行。**无存在性检查**：id 不存在（属当前公司）删除 0 行仍返回 status=true。
 */
@Schema(name = "CompanysWxExternalConfigDeleteSuccessEnvelope")
public class CompanysWxExternalConfigDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public CompanysWxExternalConfigDeleteDataDoc data;

	@Schema(name = "CompanysWxExternalConfigDeleteData")
	public static class CompanysWxExternalConfigDeleteDataDoc {

		@Schema(description = "固定 true（配置与路径行已删除；id 不存在时亦 true）", example = "true")
		public Boolean status;
	}
}