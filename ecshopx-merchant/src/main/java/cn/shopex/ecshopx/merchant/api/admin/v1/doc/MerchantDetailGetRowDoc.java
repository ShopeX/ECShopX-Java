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
import java.util.List;

/**
 * 仅 OpenAPI 文档；商户详情行（默认模式 30 固定键 + 2 条件键 = 32 属性）。
 * 证据：{@code MerchantDetailQueryService.toSnakeRow}（:78-107，26 键，类型来自 {@code Merchant} 域）
 * + buildDetailRow（:54-76）：settlement_apply_id 非空且入驻申请 mobile 非空时追加 mobile/contact_mobile（**列原值，本方法不解密**）；
 * legal_cert_id/card_id_mask/bank_mobile 非空串先解密（SensitiveFieldEncryptor.decrypt）；
 * merchant_name 可被 Accept-Language 对应多语言表译文覆盖（MerchantOutsideLangReadService.applyMerchantRow，仅 merchant_name 一字段）；
 * main_category_selection/main_category_names/main_category_resolved_level3_ids 恒追加
 * （MerchantSettlementMainCategoryPortImpl.enrichDetailCategoryFields:99-130）。
 * 控制器 getDetail（:279-286）：action=edit → **无 datapass_block 键且不脱敏**（29 固定 + 2 条件）；
 * 否则追加 datapass_block 回显值，shouldMask 为真时 MerchantDataMasking.applyDetail 脱敏 7 键：
 * legal_cert_id（身份证）、contact_mobile/bank_mobile（手机号）、card_id_mask（银行卡）、
 * legal_certid_front_url/legal_cert_id_back_url/bank_card_front_url（图片）。
 */
@Schema(name = "MerchantDetailGetRow")
public class MerchantDetailGetRowDoc {

	@Schema(description = "商户 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID（nullable）", example = "1")
	public Long company_id;

	@Schema(description = "入驻申请 ID（nullable）", example = "1")
	public Long settlement_apply_id;

	@Schema(description = "商户名称（nullable；Accept-Language 对应多语言表有译文时被覆盖）", example = "示例商户")
	public String merchant_name;

	@Schema(description = "联系人姓名（nullable；详情脱敏不含此键）", example = "张三")
	public String contact_name;

	@Schema(description = "商户入驻类型：enterprise 企业 / soletrader 个体户（缺省空串）", example = "enterprise")
	public String settled_type;

	@Schema(description = "统一社会信用代码（nullable）", example = "91310000MA1FL0000X")
	public String social_credit_code_id;

	@Schema(description = "营业执照注册地址（nullable）", example = "上海市示例路 1 号")
	public String license_registered_address;

	@Schema(description = "营业执照法定代表人（nullable）", example = "张三")
	public String license_legal_representative;

	@Schema(description = "法人身份证号码（库内密文先解密；datapass 屏蔽时脱敏）", example = "310000199001010000")
	public String legal_cert_id;

	@Schema(description = "联系邮箱（nullable）", example = "merchant@example.com")
	public String email;

	@Schema(description = "银行账户类型：1 对公 / 2 对私（字符串；缺省空串）", example = "1")
	public String bank_acct_type;

	@Schema(description = "结算银行卡号（nullable；库内密文先解密；datapass 屏蔽时脱敏）", example = "6222020000000000000")
	public String card_id_mask;

	@Schema(description = "结算银行卡所属银行名称（nullable）", example = "示例银行")
	public String bank_name;

	@Schema(description = "银行预留手机号（nullable；库内密文先解密；datapass 屏蔽时脱敏）", example = "13800000000")
	public String bank_mobile;

	@Schema(description = "营业执照图片 url（nullable）", example = "https://example.com/license.jpg")
	public String license_url;

	@Schema(description = "法人手持身份证正面 url（nullable；datapass 屏蔽时图片脱敏）", example = "https://example.com/front.jpg")
	public String legal_certid_front_url;

	@Schema(description = "法人手持身份证反面 url（nullable；datapass 屏蔽时图片脱敏）", example = "https://example.com/back.jpg")
	public String legal_cert_id_back_url;

	@Schema(description = "结算银行卡正面 url（nullable；datapass 屏蔽时图片脱敏）", example = "https://example.com/bankcard.jpg")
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
					"**条件键**：入驻申请手机号（settlement_apply_id 非空且申请 mobile 非空时才有；列原值，本方法不解密）",
			example = "13800000000")
	public String mobile;

	@Schema(
			description =
					"**条件键**：同 mobile（同条件出现；datapass 屏蔽时脱敏）",
			example = "13800000000")
	public String contact_mobile;

	@Schema(description = "主营类目选择节点数组（恒在；存储 JSON 为空时 []；节点 5 键）")
	public List<MerchantDetailGetCategoryNodeDoc> main_category_selection;

	@Schema(description = "主营类目名称数组（恒在；与选择节点一一对应，类目查无时为空串）")
	public List<String> main_category_names;

	@Schema(description = "解析后的三级类目 ID 数组（恒在；level=3 直接收录，否则展开主营子类目中 level=3 者；去重）")
	public List<Long> main_category_resolved_level3_ids;

	@Schema(
			description =
					"**仅非 edit 模式**：datapass 屏蔽标记回显（string 或 integer）。优先级：query x-datapass-block（原样字符串）"
							+ " → request 属性（datapass 校验未通过时置整数 1）→ header X-Datapass-Block（trim 字符串）→ 缺省整数 0。"
							+ "非 0/非空即触发 7 键脱敏（见类注释）；action=edit 时本键不存在且不脱敏",
			example = "0")
	public Object datapass_block;

	/** 类目选择节点（恒 5 键）。证据：MerchantSettlementMainCategoryPortImpl.enrichDetailCategoryFields:110-124。 */
	@Schema(name = "MerchantDetailGetCategoryNode")
	public static class MerchantDetailGetCategoryNodeDoc {

		@Schema(description = "类目 ID（存储选择项 category_id）", example = "100")
		public Long category_id;

		@Schema(description = "选择层级（存储选择项 level）", example = "3")
		public Integer level;

		@Schema(description = "类目名称（类目查无时空串）", example = "示例类目")
		public String name;

		@Schema(description = "父级类目 ID（0 为顶级；类目查无时 0）", example = "0")
		public Long parent_id;

		@Schema(description = "类目路径（类目查无时空串）", example = "0,100")
		public String path;
	}
}