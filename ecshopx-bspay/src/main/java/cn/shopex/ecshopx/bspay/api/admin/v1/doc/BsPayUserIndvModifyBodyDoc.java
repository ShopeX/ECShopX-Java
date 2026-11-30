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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；修改个人用户对象(未开户)请求体（{@code @FlexibleBody Map}，必填）。
 * 证据：{@code UserIndvController.modify} → {@code UserIndvModifyService.modify}
 * （validateIndvModifyPrerequisites=id+create 同款校验 → checkIndvCertAndRegions → 双表更新+新申请）。
 * company_id 被 JWT 覆盖忽略；audit_state/audit_desc 由服务端重置为 A/""（入参不读取）；
 * 原 audit_state 为 D/E 时跳过个人表 cert_no 与卡持卡人姓名，但卡 cert_no 仍被覆盖；
 * card_regions_id 仅接受 2 元素数组，拆 prov_id/area_id（直传被覆盖）。
 */
@Schema(
		name = "BsPayUserIndvModifyBody",
		description =
				"修改个人用户请求体（13 个被读取键：id + create 同款 12 键；8 无条件必填 + 2 条件必填"
						+ "+ 3 可选；company_id/audit_state 入参被忽略）")
public class BsPayUserIndvModifyBodyDoc {

	@Schema(
			description =
					"个人进件 id（Number 或数字字符串，须 >0；缺失/空白/非数字/≤0 均报「Id必填」；"
							+ "按 id+company_id 查 bspay_user_indv，查无报「开户信息不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public Object id;

	@Schema(
			description =
					"个人姓名（trim 后非空，否则「个人姓名必填」；写个人表 name 与开户申请 user_name；"
							+ "原 audit_state 非 D/E 时同时写结算卡持卡人）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "王五")
	public String name;

	@Schema(
			description =
					"结算银行账户类型（Number intValue==1 或字符串 \"1\" 时 cert_no 必填；其他值不报错；"
							+ "本接口不更新卡类型（保持库值），入参值不持久化）",
			example = "1")
	public Object card_type;

	@Schema(
			description =
					"个人身份证号（trim；card_type=1 时必填，空报「个人身份证号必填」；非空时须匹配 18 位身份证正则"
							+ "否则「身份证号码格式错误」；原 audit_state 为 D/E 时不更新个人表本字段，但结算卡 cert_no 仍被覆盖）",
			example = "310101199203034567")
	public String cert_no;

	@Schema(
			description =
					"个人身份证有效期类型（整数或数字字符串；校验阶段仅允许 0 非长期有效 / 1 长期有效，"
							+ "其他值报「个人身份证有效期类型格式错误」；缺失「个人身份证有效期类型必填」）；"
							+ "=0 时 cert_end_date 必填；同时写结算卡 cert_validity_type",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object cert_validity_type;

	@Schema(
			description = "个人身份证有效期起始日期（yyyyMMdd；空报「个人身份证有效期起始日期必填」；同时写结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20180101")
	public String cert_begin_date;

	@Schema(
			description = "个人身份证有效期截止日期（yyyyMMdd；cert_validity_type=0 时必填，空报「个人身份证有效期截止日期必填」；同时写结算卡）",
			example = "20380101")
	public String cert_end_date;

	@Schema(
			description = "个人手机号（trim 后长度必须 11 位否则「手机号格式错误」；不校验数字）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13700137000")
	public String mobile_no;

	@Schema(
			description = "结算银行卡号（trim 后非空，否则「银行卡号必填」；不校验格式；写结算卡 card_no）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6217000010012345678")
	public String card_no;

	@Schema(
			description =
					"开户行所在省市 id（**仅接受 2 元素数组**：省/市，逗号字符串不支持；缺失报「银行卡开户地区必填」，"
							+ "非数组/非 2 元素/含空段报「开户行所在省市格式错误」；拆为 prov_id/area_id 写结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\"]")
	public List<String> card_regions_id;

	@Schema(description = "结算卡银行号（可选；trim 后原样写结算卡，本接口不校验必填）", example = "")
	public String bank_code;

	@Schema(description = "结算卡支行名称（可选；trim 后原样写结算卡，本接口不校验必填）", example = "")
	public String branch_name;

	@Schema(
			description = "银行预留手机号（trim 后长度必须 11 位否则「银行预留手机号格式错误」；不校验数字；写结算卡 mp）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13700137000")
	public String mp;
}