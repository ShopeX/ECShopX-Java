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
 * 仅 OpenAPI 文档；更新商户请求体（{@code MerchantController.collectUpdateMerchantParams}，
 * 白名单 UPDATE_MERCHANT_PARAM_KEYS 恒 20 键，全部可选——仅提交且非 null 的键参与 UPDATE，
 * {@code MerchantUpdateMerchantService.setIfPresent/isSet}）。
 * 双通道：query/form 同名参数（含 {@code key[]} 数组变体）与 application/json body 等价，JSON body 覆盖同名 query/form 值；
 * JSON 非对象 → 422「请求体须为JSON对象」；JSON 解析失败 → 422「请求体JSON格式错误」。
 * 校验证据：{@code MerchantUpdateMerchantParamValidator.validateAndNormalizeForUpdate}——
 * contact_mobile 须 ^1[3456789]\d{9}$；legal_cert_id trim 后须 18 位；
 * bank_acct_type="2" 且同时提交 bank_mobile 非空时须 CN 手机号；
 * audit_goods 归一为 !"false".equals(String.valueOf(v))（null/其他值 → true）。
 */
@Schema(name = "MerchantUpdateBody")
public class MerchantUpdateBodyDoc {

	@Schema(
			description =
					"主营类目选择：JSON 数组（或数组的 JSON 字符串），元素恒 2 键 category_id（long）/level（int，须 2 或 3 且与类目实际级别一致）；"
							+ "空 → 422「商户类目必填」；类目查无 → 422「商户类目不存在或不可用」；非主类目 → 422「请选择管理分类下的商户类目」；"
							+ "级别不符 → 422「商户类目级别不正确」；格式错 → 422「商户类目格式不正确」。"
							+ "证据：MerchantSettlementMainCategoryPortImpl.validateNormalizeAndSerialize",
			example = "[{\"category_id\":1001,\"level\":2},{\"category_id\":1002,\"level\":3}]")
	public Object main_category_selection;

	@Schema(
			description = "入驻类型（enterprise 企业 / soletrader 个体工商户；更新不校验枚举，原样存字符串。取值证据：MerchantCreateParamValidator.validateAdminCreate）",
			example = "enterprise")
	public String settled_type;

	@Schema(description = "商户名称（同时按 Accept-Language 写多语言表 outside_item_multi_lang_mod_lang_{suffix}）", example = "示例商户")
	public String merchant_name;

	@Schema(description = "统一社会信用代码（更新不校验位数；创建时须 18 位）", example = "91310000MA1FL0000X")
	public String social_credit_code_id;

	@Schema(description = "营业执照注册地址", example = "上海市某区某路100号")
	public String license_registered_address;

	@Schema(description = "法定代表人", example = "张三")
	public String license_legal_representative;

	@Schema(description = "联系人姓名", example = "李四")
	public String contact_name;

	@Schema(
			description =
					"联系人手机号（提交即校验 ^1[3456789]\\d{9}$，否则 422「手机号格式不正确，请确认后再重试」；"
							+ "同公司其他未驳回申请占用 → 422「账号的手机号已经存在，请确认后再重试」；"
							+ "其他商户登录账号占用 → 422「该手机号已被使用」；通过后同步 merchant_settlement_apply.mobile）",
			example = "13800138000")
	public String contact_mobile;

	@Schema(
			description = "法人身份证号（提交即校验 trim 后 18 位，否则 422「身份证号码必须是18位」；加密存储 SensitiveFieldEncryptor）",
			example = "310101199001011234")
	public String legal_cert_id;

	@Schema(description = "联系邮箱", example = "shop@example.com")
	public String email;

	@Schema(
			description =
					"是否审核商品：归一为布尔 !\"false\".equals(String.valueOf(v))——仅 false/\"false\" 为 false，其余（含 null）为 true。"
							+ "证据：MerchantUpdateMerchantParamValidator:37-40",
			example = "true")
	public Object audit_goods;

	@Schema(description = "营业执照图片 URL", example = "https://cdn.example.com/license.jpg")
	public String license_url;

	@Schema(description = "手持身份证正面图片 URL", example = "https://cdn.example.com/id-front.jpg")
	public String legal_certid_front_url;

	@Schema(description = "手持身份证反面图片 URL", example = "https://cdn.example.com/id-back.jpg")
	public String legal_cert_id_back_url;

	@Schema(description = "银行卡正面图片 URL", example = "https://cdn.example.com/bank-card.jpg")
	public String bank_card_front_url;

	@Schema(description = "合同图片 URL", example = "https://cdn.example.com/contract.jpg")
	public String contract_url;

	@Schema(
			description = "银行账户类型（\"1\" 需开户银行 bank_name / \"2\" 需银行预留手机号 bank_mobile；更新时仅在与 bank_mobile 同时提交且为 \"2\" 时校验手机号）",
			example = "1")
	public String bank_acct_type;

	@Schema(description = "结算银行账号（加密存储 SensitiveFieldEncryptor）", example = "6222020200112233445")
	public String card_id_mask;

	@Schema(description = "开户银行", example = "招商银行上海分行")
	public String bank_name;

	@Schema(
			description = "银行预留手机号（bank_acct_type=\"2\" 且同时提交、非空时须 CN 手机号，否则 422「银行预留手机号格式不正确，请确认后再重试」；加密存储）",
			example = "13800138000")
	public String bank_mobile;
}