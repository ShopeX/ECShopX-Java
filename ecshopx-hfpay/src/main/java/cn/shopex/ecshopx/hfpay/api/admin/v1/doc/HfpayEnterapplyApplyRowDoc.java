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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付入驻信息详情行（84 键）。
 * 证据：{@code HfpayEnterapplyRowConverter.columnNamesData}（hfpay_enterapply 72 列键）
 * + {@code enterapplyDetail}：9 个 *_full_url（base=ecshopx.filesystem.import-image-public-base 去尾斜杠 + local 路径；
 * local 或 base 空白 → ""）+ 3 个 controlling_shareholder_* 展开键（JSON 数组首元素 custName/idCardType/idCard；
 * 空/非法 JSON → ""）。created_at/updated_at 格式化 "yyyy-MM-dd HH:mm:ss"（null 保留 null）。
 */
@Schema(name = "HfpayEnterapplyApplyRow", description = "入驻信息详情行（72 列键 + 9 图片完整 URL + 3 控股股东展开键）")
public class HfpayEnterapplyApplyRowDoc {

	@Schema(description = "入驻申请 ID", example = "1")
	public Long hfpay_enterapply_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（null 平台入驻）", nullable = true)
	public Long distributor_id;

	@Schema(description = "操作员用户 ID", nullable = true)
	public Long user_id;

	@Schema(description = "汇付用户客户号", nullable = true)
	public String user_cust_id;

	@Schema(description = "汇付账户 ID", nullable = true)
	public String acct_id;

	@Schema(description = "入驻类型（1 企业/2 个体户/3 个人）", example = "1", nullable = true)
	public String apply_type;

	@Schema(description = "企业证照类型（1 普通证照/2 三证合一；缺省 2）", example = "2", nullable = true)
	public String corp_license_type;

	@Schema(description = "企业名称", nullable = true)
	public String corp_name;

	@Schema(description = "营业执照号", nullable = true)
	public String business_code;

	@Schema(description = "组织机构代码", nullable = true)
	public String institution_code;

	@Schema(description = "税务登记号", nullable = true)
	public String tax_code;

	@Schema(description = "统一社会信用代码", nullable = true)
	public String social_credit_code;

	@Schema(description = "证照有效期起（原始串）", nullable = true)
	public String license_start_date;

	@Schema(description = "证照有效期止（原始串）", nullable = true)
	public String license_end_date;

	@Schema(description = "控股股东 JSON 数组原文（[{custName,idCardType,idCard}]）", nullable = true)
	public String controlling_shareholder;

	@Schema(description = "法人姓名", nullable = true)
	public String legal_name;

	@Schema(description = "法人证件类型", nullable = true)
	public String legal_id_card_type;

	@Schema(description = "法人证件号", nullable = true)
	public String legal_id_card;

	@Schema(description = "法人证件有效期起", nullable = true)
	public String legal_cert_start_date;

	@Schema(description = "法人证件有效期止", nullable = true)
	public String legal_cert_end_date;

	@Schema(description = "法人手机号", nullable = true)
	public String legal_mobile;

	@Schema(description = "联系人姓名", nullable = true)
	public String contact_name;

	@Schema(description = "联系人手机号", nullable = true)
	public String contact_mobile;

	@Schema(description = "联系人邮箱", nullable = true)
	public String contact_email;

	@Schema(description = "银行账户名", nullable = true)
	public String bank_acct_name;

	@Schema(description = "银行 ID", nullable = true)
	public String bank_id;

	@Schema(description = "银行名称", nullable = true)
	public String bank_name;

	@Schema(description = "银行账号", nullable = true)
	public String bank_acct_num;

	@Schema(description = "银行省编码", nullable = true)
	public String bank_prov;

	@Schema(description = "银行省名", nullable = true)
	public String bank_prov_name;

	@Schema(description = "银行市编码", nullable = true)
	public String bank_area;

	@Schema(description = "银行市名", nullable = true)
	public String bank_area_name;

	@Schema(description = "个体户名称", nullable = true)
	public String solo_name;

	@Schema(description = "个体户经营地址", nullable = true)
	public String solo_business_address;

	@Schema(description = "个体户注册地址", nullable = true)
	public String solo_reg_address;

	@Schema(description = "个体户固定电话", nullable = true)
	public String solo_fixed_telephone;

	@Schema(description = "经营范围", nullable = true)
	public String business_scope;

	@Schema(description = "职业", nullable = true)
	public String occupation;

	@Schema(description = "个人姓名", nullable = true)
	public String user_name;

	@Schema(description = "个人证件类型", nullable = true)
	public String id_card_type;

	@Schema(description = "个人证件号", nullable = true)
	public String id_card;

	@Schema(description = "个人手机号", nullable = true)
	public String user_mobile;

	@Schema(description = "汇付订单号", nullable = true)
	public String hf_order_id;

	@Schema(description = "汇付订单日期", nullable = true)
	public String hf_order_date;

	@Schema(description = "汇付申请 ID", nullable = true)
	public String hf_apply_id;

	@Schema(description = "状态（缺省 1；1 未提交进件信息/2 审核中/3 已开商户/4 审核失败）", example = "1", nullable = true)
	public String status;

	@Schema(description = "营业执照图片（汇付侧）", nullable = true)
	public String business_code_img;

	@Schema(description = "营业执照图片本地路径", nullable = true)
	public String business_code_img_local;

	@Schema(description = "组织机构代码证图片（汇付侧）", nullable = true)
	public String institution_code_img;

	@Schema(description = "组织机构代码证图片本地路径", nullable = true)
	public String institution_code_img_local;

	@Schema(description = "税务登记证图片（汇付侧）", nullable = true)
	public String tax_code_img;

	@Schema(description = "税务登记证图片本地路径", nullable = true)
	public String tax_code_img_local;

	@Schema(description = "统一社会信用代码证图片（汇付侧）", nullable = true)
	public String social_credit_code_img;

	@Schema(description = "统一社会信用代码证图片本地路径", nullable = true)
	public String social_credit_code_img_local;

	@Schema(description = "法人证件正面图片（汇付侧）", nullable = true)
	public String legal_card_imgz;

	@Schema(description = "法人证件正面图片本地路径", nullable = true)
	public String legal_card_imgz_local;

	@Schema(description = "法人证件反面图片（汇付侧）", nullable = true)
	public String legal_card_imgf;

	@Schema(description = "法人证件反面图片本地路径", nullable = true)
	public String legal_card_imgf_local;

	@Schema(description = "开户许可证图片（汇付侧）", nullable = true)
	public String bank_acct_img;

	@Schema(description = "开户许可证图片本地路径", nullable = true)
	public String bank_acct_img_local;

	@Schema(description = "汇付响应码", nullable = true)
	public String resp_code;

	@Schema(description = "汇付响应描述", nullable = true)
	public String resp_desc;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss；null 保留）", example = "2026-01-01 00:00:00", nullable = true)
	public String created_at;

	@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss；null 保留）", example = "2026-01-01 00:00:00", nullable = true)
	public String updated_at;

	@Schema(description = "开户支行", nullable = true)
	public String bank_branch;

	@Schema(description = "银行账号正面图片（汇付侧）", nullable = true)
	public String bank_acct_num_imgz;

	@Schema(description = "银行账号反面图片（汇付侧）", nullable = true)
	public String bank_acct_num_imgf;

	@Schema(description = "银行账号正面图片本地路径", nullable = true)
	public String bank_acct_num_imgz_local;

	@Schema(description = "银行账号反面图片本地路径", nullable = true)
	public String bank_acct_num_imgf_local;

	@Schema(description = "联系人证件号", nullable = true)
	public String contact_cert_num;

	@Schema(description = "开户许可证号", nullable = true)
	public String open_license_no;

	@Schema(description = "营业执照图片完整 URL（base+local；任一空白 → \"\"）", example = "")
	public String business_code_img_full_url;

	@Schema(description = "组织机构代码证图片完整 URL（同上规则）", example = "")
	public String institution_code_img_full_url;

	@Schema(description = "税务登记证图片完整 URL（同上规则）", example = "")
	public String tax_code_img_full_url;

	@Schema(description = "统一社会信用代码证图片完整 URL（同上规则）", example = "")
	public String social_credit_code_img_full_url;

	@Schema(description = "法人证件正面图片完整 URL（同上规则）", example = "")
	public String legal_card_imgz_full_url;

	@Schema(description = "法人证件反面图片完整 URL（同上规则）", example = "")
	public String legal_card_imgf_full_url;

	@Schema(description = "开户许可证图片完整 URL（同上规则）", example = "")
	public String bank_acct_img_full_url;

	@Schema(description = "银行账号正面图片完整 URL（同上规则）", example = "")
	public String bank_acct_num_imgz_full_url;

	@Schema(description = "银行账号反面图片完整 URL（同上规则）", example = "")
	public String bank_acct_num_imgf_full_url;

	@Schema(description = "控股股东姓名（JSON 数组首元素 custName；空/非法 → \"\"）", example = "")
	public String controlling_shareholder_cust_name;

	@Schema(description = "控股股东证件类型（首元素 idCardType；空/非法 → \"\"）", example = "")
	public String controlling_shareholder_id_card_type;

	@Schema(description = "控股股东证件号（首元素 idCard；空/非法 → \"\"）", example = "")
	public String controlling_shareholder_id_card;
}