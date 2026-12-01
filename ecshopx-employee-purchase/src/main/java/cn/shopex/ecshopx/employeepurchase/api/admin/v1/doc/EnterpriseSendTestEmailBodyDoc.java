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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发送测试邮件请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code EnterpriseController.sendTestemail}（:1058-1071）→ {@code mergeInputLikeFlexibleResolver} →
 * {@code EnterpriseSendTestEmailService.sendTestEmail}（:48-126）：readEnterpriseId（enterprise_id 必填）、readValidatedEmail（email 必填且格式校验）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价。
 */
@Schema(
		name = "EnterpriseSendTestEmailBody",
		description = "发送测试邮件请求体（enterprise_id、email 均必填）")
public class EnterpriseSendTestEmailBodyDoc {

	@Schema(
			description = "企业 ID（必填；字符串或数字；缺失/空白/非数字 → 422「企业ID不能为空」；企业未配置发件邮箱 → 422「企业未配置发件邮箱」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object enterprise_id;

	@Schema(
			description = "收件邮箱（必填；空白/格式非法 → 422「收件邮箱格式不正确」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "test@example.com")
	public String email;
}