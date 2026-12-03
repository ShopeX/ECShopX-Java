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
 * 仅 OpenAPI 文档；商户列表行（26 固定键 + 1 条件键 = 27 属性）。
 * 证据：{@code MerchantListQueryService.toListRow}（:116-145，26 键，类型来自 {@code Merchant} 域）
 * + query（:71-89）：settlement_apply_id 非空且入驻申请 mobile 非空白时追加 contact_mobile（**列原值，本方法不解密**）；
 * **列表仅解密 legal_cert_id/bank_mobile 两键**（DECRYPT_KEYS:35；card_id_mask 保持库内原值，与详情端点不同）；
 * merchant_name 可被 country_code 对应多语言表译文覆盖（MerchantOutsideLangReadService.applyMerchantRow，仅 merchant_name 一字段）。
 * datapass 屏蔽时（控制器 getList:243 MerchantDataMasking.applyListIfNeeded）仅脱敏 2 键：
 * contact_name（姓名脱敏）/ contact_mobile（手机号脱敏）。排序 created DESC；company_id 过滤。
 */
@Schema(name = "MerchantListRow")
public class MerchantListRowDoc {

	@Schema(description = "商户 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID（nullable）", example = "1")
	public Long company_id;

	@Schema(description = "入驻申请 ID（nullable）", example = "1")
	public Long settlement_apply_id;

	@Schema(description = "商户名称（nullable；country_code 对应多语言表有译文时被覆盖）", example = "示例商户")
	public String merchant_name;

	@Schema(description = "商户入驻类型：enterprise 企业 / soletrader 个体户（缺省空串）", example = "enterprise")
	public String settled_type;

	@Schema(description = "统一社会信用代码（nullable）", example = "91310000MA1FL0000X")
	public String social_credit_code_id;

	@Schema(description = "联系人姓名（nullable；datapass 屏蔽时脱敏）", example = "张三")
	public String contact_name;

	@Schema(description = "营业执照注册地址（nullable）", example = "上海市示例路 1 号")
	public String license_registered_address;

	@Schema(description = "营业执照法定代表人（nullable）", example = "张三")
	public String license_legal_representative;

	@Schema(description = "法人身份证号码（库内密文先解密）", example = "310000199001010000")
	public String legal_cert_id;

	@Schema(description = "联系邮箱（nullable）", example = "merchant@example.com")
	public String email;

	@Schema(description = "银行账户类型：1 对公 / 2 对私（字符串；缺省空串）", example = "1")
	public String bank_acct_type;

	@Schema(description = "结算银行卡号（nullable；**列表不解密，库内原值**）", example = "")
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

	@Schema(description = "合同 url（nullable）", example = "https://example.com/contract.pdf")
	public String contract_url;

	@Schema(description = "入驻成功发送时间：1 立即 / 2 商家 H5 确认入驻协议后（字符串；缺省 1）", example = "1")
	public String settled_succ_sendsms;

	@Schema(description = "是否需要平台审核商品（布尔）", example = "true")
	public Boolean audit_goods;

	@Schema(description = "来源：admin 平台管理员 / h5 h5 入驻（nullable；缺省 h5）", example = "h5")
	public String source;

	@Schema(description = "禁用（布尔）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；nullable）", example = "1700000000")
	public Integer updated;

	@Schema(
			description =
					"**条件键**：入驻申请手机号（settlement_apply_id 非空且申请 mobile 非空白时才有；列原值，本方法不解密；datapass 屏蔽时脱敏）",
			example = "13800000000")
	public String contact_mobile;
}