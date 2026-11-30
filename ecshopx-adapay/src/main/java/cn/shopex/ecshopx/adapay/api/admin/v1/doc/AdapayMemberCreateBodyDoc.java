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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建个人用户请求字段（{@code @FlexibleBody Map}，不改运行时签名）。
 * 证据：{@code AdapayPersonMemberCreateService.normalizeBody} 读取的 9 键 +
 * validateActionRules / checkParams 校验。所有值 toString 后 trim。
 */
@Schema(
		name = "AdapayMemberCreateBody",
		description = "创建个人用户字段（JSON 或 form 双通道）；校验失败均为 HTTP 200 + Dingo 422 信封")
public class AdapayMemberCreateBodyDoc {

	@Schema(
			description = "手机号；必填 11 位纯数字，否则「手机号码必须是11位」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String tel_no;

	@Schema(
			description = "姓名；必填非空白且 ≤15 字符（码点），否则「姓名必填且不能超过15个字符」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String user_name;

	@Schema(
			description =
					"身份证号；必填 18 位且匹配身份证正则（否则「身份证号必须是18位」/「身份证号码格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String cert_id;

	@Schema(description = "证件类型；可选；空白落库默认 \"00\"（身份证）", example = "00")
	public String cert_type;

	@Schema(
			description = "开户人姓名（银行卡户名）；必填非空白且 ≤15 字符（码点），否则「开户人姓名必填且不能超过15个字符」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String bank_card_name;

	@Schema(
			description = "银行预留手机号；必填 11 位纯数字，否则「银行预留手机号必须是11位」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String bank_tel_no;

	@Schema(
			description = "银行账号（借记卡号）；必填非空白，否则「银行账号必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "622200")
	public String bank_card_id;

	@Schema(
			description =
					"开户人身份证号；必填 18 位且匹配身份证正则（否则「开户人身份证号必须是18位」/「开户人身份证号码格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String bank_cert_id;

	@Schema(
			description = "开户人证件类型；normalizeBody 读取并 trim，但创建服务未消费（结算账户 cert_type 取 cert_type 值）",
			example = "00")
	public String bank_cert_type;
}