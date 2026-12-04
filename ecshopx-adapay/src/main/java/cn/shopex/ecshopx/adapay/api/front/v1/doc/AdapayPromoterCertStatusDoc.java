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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分销员认证 cert_status（**有认证行时恒 6 键对象；无认证行时为空数组 []（多态）**）。
 * audit_value 映射：A→AUDIT_WAIT / B→AUDIT_FAIL / C→AUDIT_MEMBER_FAIL / D→AUDIT_ACCOUNT_FAIL / E→AUDIT_SUCCESS；其他/null → 空串。
 */
@Schema(name = "AdapayPromoterCertStatus")
public class AdapayPromoterCertStatusDoc {

	@Schema(description = "审核状态原值（null → 空串）", example = "E")
	public String audit_state;

	@Schema(description = "审核状态语义（5 枚举映射；未知 → 空串）", example = "AUDIT_SUCCESS")
	public String audit_value;

	@Schema(description = "审核描述（null → 空串）", example = "")
	public String audit_desc;

	@Schema(description = "错误信息（null → 空串）", example = "")
	public String error_info;

	@Schema(description = "创建时间（int 秒 → 字符串；null → 空串）", example = "1767225600")
	public String create_time;

	@Schema(description = "更新时间（int 秒 → 字符串；null → 空串）", example = "1767225600")
	public String update_time;
}
