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
 * 仅 OpenAPI 文档；创建开户进件请求字段（{@code @FlexibleBody Map}，全键 toString、null → 空串）。
 * 证据：{@code AdapayMerchantEntryCreateService.createOrThrowDisabled} 校验的 24 键 +
 * entry_mer_type 覆盖。语义注释取自 {@code AdapayMerchantEntry} 实体。
 * 其余 body 键 normalize 后透传但当前无消费（服务恒抛「暂不支持开户流程」）。
 */
@Schema(
		name = "AdapayMerchantEntryCreateBody",
		description =
			"创建开户进件字段（JSON 或 form 双通道）。注意现状：校验通过后服务恒抛「暂不支持开户流程」，"
					+ "本接口当前不可能返回成功")
public class AdapayMerchantEntryCreateBodyDoc {

	@Schema(
			description = "注册手机号；必填 11 位纯数字，否则「注册手机号格式不正确」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String usr_phone;

	@Schema(
			description = "联系人姓名；必填非空白，否则「联系人姓名必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String cont_name;

	@Schema(
			description = "联系人手机号；必填 11 位纯数字，否则「联系人手机号码格式不正确」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String cont_phone;

	@Schema(
			description = "电子邮箱；必填且匹配邮箱正则，否则「电子邮箱格式不正确」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "a@b.com")
	public String customer_email;

	@Schema(
			description = "商户名（小微商户填负责人姓名）；必填非空白，否则「商户名必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String mer_name;

	@Schema(
			description = "商户名简称；必填非空白，否则「商户名简称必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技")
	public String mer_short_name;

	@Schema(
			description = "营业执照编码（三证合一传三证合一码）；必填（entry_mer_type 强制 1 企业），否则「营业执照编码 企业时必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "91110000123456789X")
	public String license_code;

	@Schema(
			description = "注册地址；必填非空白，否则「注册地址必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "北京市东城区示例路1号")
	public String reg_addr;

	@Schema(
			description = "经营地址；必填非空白，否则「经营地址必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "北京市东城区示例路1号")
	public String cust_addr;

	@Schema(
			description = "商户电话；必填非空白，否则「商户电话必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "010-12345678")
	public String cust_tel;

	@Schema(
			description = "商户有效日期（始）；YYYYMMDD；必填，否则「商户有效日期 企业时必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20231127")
	public String mer_start_valid_date;

	@Schema(
			description = "商户有效日期（至）；YYYYMMDD（长期有效固定 20991231）；必填",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20991231")
	public String mer_valid_date;

	@Schema(
			description = "法人/负责人姓名；必填非空白，否则「法人/负责人 姓名 必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String legal_name;

	@Schema(
			description = "法人/负责人证件号码；必填且匹配 18 位身份证正则，否则「法人/负责人证件号码格式不正确」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "110101199001011234")
	public String legal_idno;

	@Schema(
			description = "法人/负责人手机号；必填 11 位纯数字，否则「法人/负责人手机号格式不正确」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String legal_mp;

	@Schema(
			description = "法人/负责人身份证有效期（始）；YYYYMMDD；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20231127")
	public String legal_start_cert_id_expires;

	@Schema(
			description = "法人/负责人身份证有效期（至）；YYYYMMDD（长期 20991231）；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20991231")
	public String legal_id_expires;

	@Schema(
			description = "结算银行卡号；必填非空白，否则「结算银行卡号必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "622200")
	public String card_id_mask;

	@Schema(
			description = "结算银行卡所属银行 code；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "01020000")
	public String bank_code;

	@Schema(
			description = "结算银行卡开户姓名；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String card_name;

	@Schema(
			description = "结算银行账户类型：1 对公 / 2 对私；必填非空白（小微只能对私——当前 entry_mer_type 强制 1，该分支不可达）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String bank_acct_type;

	@Schema(
			description = "结算银行卡省份编码（四位码）；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0011")
	public String prov_code;

	@Schema(
			description = "结算银行卡地区编码（四位码）；必填非空白",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1100")
	public String area_code;

	@Schema(
			description = "是否短信提醒；必填非空白，否则「是否短信提醒必传」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String is_sms;

	@Schema(
			description = "商户类型：1 企业 / 2 小微；服务强制覆盖为 \"1\"（传入值无效）",
			example = "1")
	public String entry_mer_type;
}