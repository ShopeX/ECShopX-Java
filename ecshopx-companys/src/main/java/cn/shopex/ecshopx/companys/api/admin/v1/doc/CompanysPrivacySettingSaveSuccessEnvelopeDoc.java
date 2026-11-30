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
 * 仅 OpenAPI 文档；隐私更新成功信封，对应
 * {@code ApiResult.ok(CompanysPrivacySettingService.setPrivacySetting(companyId, lang, patch))}：
 * data 恒 2 键（先读现值再 patch 后的完整内容；未传键为现值，无值/损坏现值为空串）。
 */
@Schema(name = "CompanysPrivacySettingSaveSuccessEnvelope")
public class CompanysPrivacySettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后的完整隐私内容（恒 2 键）")
	public CompanysPrivacySettingSaveDataDoc data;

	@Schema(name = "CompanysPrivacySettingSaveData")
	public static class CompanysPrivacySettingSaveDataDoc {

		@Schema(description = "PC 端隐私协议内容（本次覆盖值或保留的现值）", example = "<p>PC 隐私协议（修订版）</p>")
		public String pc_privacy_content;

		@Schema(description = "H5 端隐私协议内容（本次覆盖值或保留的现值）", example = "<p>H5 隐私协议（修订版）</p>")
		public String h5_privacy_content;
	}
}