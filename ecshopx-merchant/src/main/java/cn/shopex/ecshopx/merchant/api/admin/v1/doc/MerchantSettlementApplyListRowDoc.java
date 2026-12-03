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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户入驻申请列表行（恒 26 键）。
 * 证据：{@code MerchantSettlementApplyListQueryService.toListRow}（:95-124，类型来自 {@code MerchantSettlementApply} 域）
 * + query（:77-87）：legal_cert_id/card_id_mask/bank_mobile 非空串先解密（DECRYPT_KEYS:35）；
 * **mobile 为列原值（不解密）**；本端点无 @DataPass：**无脱敏、无 datapass_block、无多语言覆盖、无类目富化**。
 * 查询：company_id 过滤 + audit_status/settled_type 精确、merchant_name 模糊 LIKE（**未转义通配符**）、created 范围；created DESC。
 */
@Schema(name = "MerchantSettlementApplyListRow")
public class MerchantSettlementApplyListRowDoc {

	@Schema(description = "入驻申请 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID（nullable）", example = "1")
	public Long company_id;

	@Schema(description = "申请手机号（mobile 列原值，不解密、不脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "是否同意入驻协议（布尔）", example = "true")
	public Boolean is_agree_agreement;

	@Schema(description = "入驻类型：enterprise 企业 / soletrader 个体户（缺省空串）", example = "enterprise")
	public String settled_type;

	@Schema(description = "商户名称（nullable；本端点无多语言覆盖）", example = "示例商户")
	public String merchant_name;

	@Schema(description = "联系人姓名（nullable）", example = "张三")
	public String contact_name;

	@Schema(description = "统一社会信用代码（nullable）", example = "91310000MA1FL0000X")
	public String social_credit_code_id;

	@Schema(description = "营业执照注册地址（nullable）", example = "上海市示例路 1 号")
	public String license_registered_address;

	@Schema(description = "营业执照法定代表人（nullable）", example = "张三")
	public String license_legal_representative;

	@Schema(description = "法人身份证号码（库内密文先解密）", example = "310000199001010000")
	public String legal_cert_id;

	@Schema(description = "银行账户类型：1 对公 / 2 对私（字符串；缺省空串）", example = "1")
	public String bank_acct_type;

	@Schema(description = "结算银行卡号（nullable；库内密文先解密）", example = "6222020000000000000")
	public String card_id_mask;

	@Schema(description = "结算银行卡所属银行名称（nullable）", example = "示例银行")
	public String bank_name;

	@Schema(description = "银行预留手机号（nullable；库内密文先解密）", example = "13800000000")
	public String bank_mobile;

	@Schema(description = "营业执照图片 url（nullable）", example = "https://example.com/license.jpg")
	public String license_url;

	@Schema(description = "法人手持身份证正面 url（nullable）", example = "https://example.com/front.jpg")
	public String legal_certid_front_url;

	@Schema(description = "法人手持身份证反面 url（nullable）", example = "https://example.com/back.jpg")
	public String legal_cert_id_back_url;

	@Schema(description = "结算银行卡正面 url（nullable）", example = "https://example.com/bankcard.jpg")
	public String bank_card_front_url;

	@Schema(description = "审核状态：1 审核中 / 2 审核成功 / 3 审核驳回（字符串；nullable；缺省 1）", example = "1")
	public String audit_status;

	@Schema(description = "审核备注（nullable）", example = "")
	public String audit_memo;

	@Schema(description = "来源：admin 平台管理员 / h5 h5 入驻（nullable；缺省 h5）", example = "h5")
	public String source;

	@Schema(description = "是否需要平台审核商品（布尔）", example = "true")
	public Boolean audit_goods;

	@Schema(description = "禁用（布尔）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；nullable）", example = "1700000000")
	public Integer updated;
}