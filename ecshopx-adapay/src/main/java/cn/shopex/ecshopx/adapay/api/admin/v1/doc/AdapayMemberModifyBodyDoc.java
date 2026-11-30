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
 * 仅 OpenAPI 文档；修改个人用户（未开户）请求字段（{@code @FlexibleBody Map}，不改运行时签名）。
 * 证据：{@code AdapayPersonMemberModifyService.normalizeBody} 读取的 8 键 +
 * validateActionRules / checkParams 校验。所有值 toString 后 trim。
 */
@Schema(
		name = "AdapayMemberModifyBody",
		description = "修改个人用户字段（JSON 或 form 双通道）；校验失败均为 HTTP 200 + Dingo 422 信封")
public class AdapayMemberModifyBodyDoc {

	@Schema(
			description =
					"开户会员主键（adapay_member.id）；必填正整数，否则「id必填」；按 id+company_id 查无报"
							+ "「开户信息不存在」；原审核态 D/E 时不改姓名/证件（仅手机号与银行卡号/预留手机号）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String member_id;

	@Schema(
			description = "手机号；必填 11 位纯数字，否则「手机号码必须是11位」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String tel_no;

	@Schema(
			description =
					"姓名；必填非空白且 ≤15 字符（码点），否则「姓名必填且不能超过15个字符」；原审核态 D/E 时不落库",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String user_name;

	@Schema(
			description =
					"身份证号；必填 18 位且匹配身份证正则；原审核态 D/E 时不落库",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String cert_id;

	@Schema(
			description =
					"开户人姓名（银行卡户名）；必填非空白且 ≤15 字符（码点）；原审核态 D/E 时不落库",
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
					"开户人身份证号；必填 18 位且匹配身份证正则；原审核态 D/E 时不落库",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String bank_cert_id;
}