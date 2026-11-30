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
 * 仅 OpenAPI 文档；创建企业用户 multipart 请求体（{@code @FlexibleBody Map} 18 键 + 2 个文件 part，不改运行时签名）。
 * 证据：{@code CorpMemberController.create} 读取的 18 个 body 键 +
 * {@code AdapayCorpMemberCreateService.validateActionRules / checkParams} 校验 +
 * {@code @RequestPart attach_file / confirm_letter_file}。
 * springdoc 完整管线中 {@code @RequestPart} 会把 body schema 覆盖成 part 对象，故文件 part 用 {@code @Hidden}
 * 从参数面隐藏，统一并入本 multipart schema。
 */
@Schema(
		name = "AdapayCorpMemberCreateBody",
		description =
			"创建企业用户 multipart/form-data 请求体：18 个字段 part（toString 后 trim，空值按空串参与校验）"
					+ " + 2 个文件 part（attach_file 必填、confirm_letter_file 可选）")
public class AdapayCorpMemberCreateBodyDoc {

	@Schema(
			description = "企业名称；必填非空白，超 30 字符（码点）截断；bank_acct_type=1 时须与 card_name 一致",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String name;

	@Schema(
			description =
					"地区，格式「省code,市code」（adapay_regions.area_code 四位码，逗号分隔恰好两段）；"
							+ "必填；格式错误报「地区数据格式错误」，编号查无报「地区编号不存在」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0011,1100")
	public String area;

	@Schema(description = "企业邮箱；可选；非空时校验邮箱格式，不符报「邮箱格式有误」", example = "a@b.com")
	public String email;

	@Schema(
			description = "银行账户类型：1-对公；2-对私；必填，其余值报「银行账户类型错误」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"1", "2"},
			example = "1")
	public String bank_acct_type;

	@Schema(
			description = "营业执照号（统一社会信用代码）；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "91110000123456789X")
	public String social_credit_code;

	@Schema(
			description = "商户有效日期（营业执照有效期）；必填非空白；YYYYMMDD 形态（长期有效 20991231）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20991231")
	public String social_credit_code_expires;

	@Schema(
			description = "经营范围；必填非空白；超 500 字符（码点）截断",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "软件开发与销售")
	public String business_scope;

	@Schema(
			description = "法人姓名；必填非空白；超 20 字符（码点）截断",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String legal_person;

	@Schema(
			description =
					"法人身份证号；必须 18 位且匹配身份证正则（^[1-9]\\d{5}(19|20)\\d{2}[01]\\d[0123]\\d\\d{3}[X\\d]$），"
							+ "否则报「法人身份证号码必须是18位」/「法人身份证号码格式错误」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String legal_cert_id;

	@Schema(
			description = "法人身份证有效期；必填非空白；YYYYMMDD 形态（长期有效 20991231）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20991231")
	public String legal_cert_id_expires;

	@Schema(
			description = "法人手机号；必须 11 位纯数字，否则报「法人手机号必须是11位」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String legal_mp;

	@Schema(
			description = "企业地址；必填非空白；超 60 字符（码点）截断",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "北京市东城区示例路1号")
	public String address;

	@Schema(description = "邮编；可选；超 6 字符（码点）截断，空值落库空串", example = "100000")
	public String zip_code;

	@Schema(description = "企业电话；可选（注意拼写 telphone，非 telephone）", example = "010-12345678")
	public String telphone;

	@Schema(
			description =
					"结算银行代码（adapay_bank_codes.bank_code）；必填；查无报「请选择正确的结算银行卡所属银行」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "01020000")
	public String bank_code;

	@Schema(
			description = "银行卡号；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "622200")
	public String card_no;

	@Schema(
			description =
					"银行卡户名；必填非空白且 ≤20 字符（码点）；bank_acct_type=1（对公）时必须与 name 一致，"
							+ "否则报「银行卡对应的户名，必须与企业名称一致」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String card_name;

	@Schema(
			description = "Controller 读取并 trim 后传入服务，但创建服务未消费该键（无校验/落库效果）",
			example = "")
	public String submit_review;

	@Schema(
			description =
					"开户附件（multipart 文件 part）；必填；仅 .zip 扩展名（否则「文件类型不符合要求」），"
							+ "大小 <8.5MiB（≥ 报「附件不能超过8M」）；缺失报「附件必须上传」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public String attach_file;

	@Schema(
			description =
					"确认函附件（multipart 文件 part）；可选；仅校验大小 <8.5MiB；"
							+ "创建流程不落库该文件（confirm_letter_file 落库恒空串）",
			type = "string",
			format = "binary")
	public String confirm_letter_file;
}