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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；隐私设置 data（既有 DTO PrivacySettingData，恒 2 键；Redis 按 companyId+lang；无值/非法 JSON/null → 双空串；String.valueOf 规范化）。
 */
@Schema(name = "CompanysPrivacySettingData")
public class CompanysPrivacySettingDataDoc {

	@Schema(description = "PC 隐私内容（缺省空串）", example = "")
	public String pc_privacy_content;

	@Schema(description = "H5 隐私内容（缺省空串）", example = "")
	public String h5_privacy_content;
}
