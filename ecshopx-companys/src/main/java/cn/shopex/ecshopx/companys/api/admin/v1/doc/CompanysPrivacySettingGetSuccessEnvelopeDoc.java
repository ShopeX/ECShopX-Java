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
 * 仅 OpenAPI 文档；隐私获取成功信封，对应
 * {@code ApiResult.ok(CompanysPrivacySettingService.getPrivacySetting(companyId, lang))}：
 * data 恒 2 键（PrivacySettingData 全路径均 set 两字段，NON_NULL 不省略）；
 * Redis PrivacySetting:{companyId}_{lang} 无值/空白/JSON 损坏/解析 null 均为空串。
 */
@Schema(name = "CompanysPrivacySettingGetSuccessEnvelope")
public class CompanysPrivacySettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "隐私协议内容（恒 2 键；未设置/缓存损坏时为空串）")
	public CompanysPrivacySettingGetDataDoc data;

	@Schema(name = "CompanysPrivacySettingGetData")
	public static class CompanysPrivacySettingGetDataDoc {

		@Schema(description = "PC 端隐私协议内容（缓存 pc_privacy_content String.valueOf；缺省/损坏空串）", example = "<p>PC 隐私协议</p>")
		public String pc_privacy_content;

		@Schema(description = "H5 端隐私协议内容（同 pc 规则）", example = "<p>H5 隐私协议</p>")
		public String h5_privacy_content;
	}
}