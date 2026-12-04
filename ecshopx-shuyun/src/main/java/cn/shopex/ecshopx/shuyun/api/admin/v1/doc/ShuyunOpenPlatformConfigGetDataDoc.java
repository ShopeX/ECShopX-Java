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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云开放网关配置 data（OpenPlatformConfigService.getAdminView，**恒 7 键**）。
 * 无配置记录时返回默认视图（plat_code=OFFLINE、字符串键空串、is_enabled=false）。
 * **app_secret_masked 与 access_token 均为掩码**（ECX-10945：不返回原文）：空白 → 空串；长度≤4 → ****；否则 ****+末 4 位。
 */
@Schema(name = "ShuyunOpenPlatformConfigGetData")
public class ShuyunOpenPlatformConfigGetDataDoc {

	@Schema(description = "公司ID（Operator JWT）", example = "1")
	public Long company_id;

	@Schema(description = "平台编码（保存时恒置 OFFLINE；无记录默认 OFFLINE）", example = "OFFLINE")
	public String plat_code;

	@Schema(description = "应用ID（无记录为空串）", example = "sy-app-001")
	public String app_id;

	@Schema(description = "应用密钥掩码（****+末 4 位；≤4 位 → ****；空白 → 空串）", example = "****9f3a")
	public String app_secret_masked;

	@Schema(description = "访问令牌**掩码**（规则同 app_secret_masked；不返回原文）", example = "****b7c2")
	public String access_token;

	@Schema(description = "是否启用（is_enabled==1 → true）", example = "true")
	public Boolean is_enabled;

	@Schema(description = "令牌是否过期标记（字符串 \"0\"/\"1\"；无记录为空串；保存 access_token 时置 \"0\"）", example = "0")
	public String is_over_due;
}
