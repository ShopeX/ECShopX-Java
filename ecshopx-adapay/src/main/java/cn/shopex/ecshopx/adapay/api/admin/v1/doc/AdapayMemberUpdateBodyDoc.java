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
 * 仅 OpenAPI 文档；更新个人用户（已开户，重建结算账户）请求字段（{@code @FlexibleBody Map}）。
 * 证据：{@code AdapayPersonMemberUpdateService.update} 直接读取 member_id/cert_id/bank_cert_id/
 * bank_tel_no/bank_card_id；buildLogPayload 固定归档 11 键；其余 body 键按字母序原样并入
 * 修改日志（加密存档，动态键，来源=调用方请求体）。
 */
@Schema(
		name = "AdapayMemberUpdateBody",
		description =
			"更新个人用户字段（JSON 或 form 双通道）。仅 member_id 必填；cert_id/bank_cert_id 非空才校验正则；"
					+ "全部键（含未列出的动态键）都会写入加密修改日志")
public class AdapayMemberUpdateBodyDoc {

	@Schema(
			description =
					"开户会员主键；必填（空白「id必填」；非整数/≤0/查无「开户信息不存在」）；"
							+ "结算账户查无报「结算账户不存在」（embedded 400）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String member_id;

	@Schema(
			description = "身份证号；可选；非空须匹配 18 位身份证正则（否则「身份证号码格式错误」）；仅入修改日志",
			example = "110101199001011234")
	public String cert_id;

	@Schema(
			description = "开户人身份证号；可选；非空须匹配 18 位正则（否则「开户人身份证号码格式错误」）；仅入修改日志",
			example = "110101199001011234")
	public String bank_cert_id;

	@Schema(
			description = "银行预留手机号；可选（toString+trim）；写入结算账户 tel_no 并随重建出站",
			example = "13800138000")
	public String bank_tel_no;

	@Schema(
			description = "银行账号；可选（toString+trim）；写入结算账户 card_id 并随重建出站",
			example = "622200")
	public String bank_card_id;

	@Schema(description = "手机号；可选；仅归档修改日志（本接口不更新 member.tel_no）", example = "13800138000")
	public String tel_no;

	@Schema(description = "姓名；可选；仅归档修改日志", example = "李四")
	public String user_name;

	@Schema(description = "证件类型；可选；仅归档修改日志", example = "00")
	public String cert_type;

	@Schema(description = "开户人姓名；可选；仅归档修改日志（结算账户户名沿用库值重建）", example = "李四")
	public String bank_card_name;

	@Schema(description = "开户人证件类型；可选；仅归档修改日志", example = "00")
	public String bank_cert_type;

	@Schema(description = "提交审核标记；可选；仅归档修改日志（无校验/分支效果）", example = "")
	public String submit_review;
}