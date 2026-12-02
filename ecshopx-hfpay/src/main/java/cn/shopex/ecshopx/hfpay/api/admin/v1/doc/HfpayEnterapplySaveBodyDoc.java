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
 * 仅 OpenAPI 文档；保存入驻信息请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayEnterapplyController.saveEnterapply}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 强制取 JWT（Number 且 >0，否则真实 401 包装 401001）。
 * {@code HfpayEnterapplySaveService.saveEnterapply}：distributor_id 必填（null/空白/非数字 → 包装 422「缺少必填参数: distributor_id」）；
 * 已有行 status=2/3 → 包装 422「该状态下不允许编辑」；apply_type 必填 1/2/3（其他 → 包装 422「未知的入驻类型」）；
 * 按类型条件必填（checkCorp/checkSolo/checkUser，缺失 → 包装 422 对应「XX必填」文案）；
 * apply_type=1 时 controlling_shareholder 由 3 个展开键序列化覆写；
 * hfpay_enterapply_id 存在（已有行注入或客户端传入）→ updateApply 更新，否则 insert；
 * 其余列键经 {@code HfpayEnterapplyUpdateApplyService.applyColumnData} 白名单透传写入（未知键忽略）。
 */
@Schema(
		name = "HfpayEnterapplySaveBody",
		description = "保存入驻信息入参（distributor_id/apply_type 必填；按类型条件必填；其余列键可选透传写入）")
public class HfpayEnterapplySaveBodyDoc {

	@Schema(description = "店铺 ID（必填；数字/数字串；null/空白/非数字 → 包装 422「缺少必填参数: distributor_id」；平台入驻传 0）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object distributor_id;

	@Schema(description = "入驻类型（必填；1 企业/2 个体户/3 个人；其他/缺失 → 包装 422「未知的入驻类型」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public String apply_type;

	@Schema(description = "企业证照类型（apply_type=1 必填；1 普通证照/2 三证合一；缺失 →「企业证照类型必填」；其他 →「企业证照类型不正确」）", example = "2")
	public String corp_license_type;

	@Schema(description = "企业名称（apply_type=1 必填；缺失 →「企业名称必填」）")
	public String corp_name;

	@Schema(description = "营业执照注册号（apply_type=1 且 corp_license_type=1，或 apply_type=2 必填；缺失 →「营业执照注册号必填」）")
	public String business_code;

	@Schema(description = "组织机构代码（apply_type=1 且 corp_license_type=1 必填；缺失 →「组织机构代码必填」）")
	public String institution_code;

	@Schema(description = "税务登记证号（apply_type=1 且 corp_license_type=1 必填；缺失 →「税务登记证号必填」）")
	public String tax_code;

	@Schema(description = "统一社会信用代码（apply_type=1 且 corp_license_type=2 必填；缺失 →「统一社会信用代码必填」）")
	public String social_credit_code;

	@Schema(description = "证照起始日期（apply_type=1/2 必填；缺失 →「证照起始日期必填」）")
	public String license_start_date;

	@Schema(description = "证照结束日期（apply_type=1/2 必填；缺失 →「证照结束日期必填」）")
	public String license_end_date;

	@Schema(description = "控股股东姓名（apply_type=1 必填；缺失 →「控股股东姓名必填」；序列化入 controlling_shareholder JSON）")
	public String controlling_shareholder_cust_name;

	@Schema(description = "控股股东证件类型（apply_type=1 必填；缺失 →「控股股东证件类型必填」）")
	public String controlling_shareholder_id_card_type;

	@Schema(description = "控股股东证件号（apply_type=1 必填；缺失 →「控股股东证件号必填」）")
	public String controlling_shareholder_id_card;

	@Schema(description = "法人姓名（apply_type=1/2 必填；缺失 →「法人姓名必填」）")
	public String legal_name;

	@Schema(description = "法人证件类型（apply_type=1/2 必填；缺失 →「法人证件类型必填」）")
	public String legal_id_card_type;

	@Schema(description = "法人证件号码（apply_type=1/2 必填；缺失 →「法人证件号码必填」）")
	public String legal_id_card;

	@Schema(description = "法人证件起始日期（apply_type=1/2 必填；缺失 →「法人证件起始日期必填」）")
	public String legal_cert_start_date;

	@Schema(description = "法人证件结束日期（apply_type=1/2 必填；缺失文案代码原文为「法人证件起始日期必填」）")
	public String legal_cert_end_date;

	@Schema(description = "法人手机号码（apply_type=1/2 必填；缺失 →「法人手机号码必填」）")
	public String legal_mobile;

	@Schema(description = "企业联系人姓名（apply_type=1/2 必填；缺失 →「企业联系人姓名必填」）")
	public String contact_name;

	@Schema(description = "联系人手机号（apply_type=1/2 必填；缺失 →「联系人手机号必填」）")
	public String contact_mobile;

	@Schema(description = "联系人邮箱（apply_type=1/2 必填；缺失 →「联系人邮箱必填」）")
	public String contact_email;

	@Schema(description = "开户银行账户名（apply_type=1 必填；缺失 →「开户银行账户名必填」）")
	public String bank_acct_name;

	@Schema(description = "开户银行（apply_type=1 必填；缺失 →「开户银行必填」）")
	public String bank_id;

	@Schema(description = "开户银行账号（apply_type=1/2 必填 →「开户银行账号必填」；apply_type=3 必填 →「银行卡号必填」）")
	public String bank_acct_num;

	@Schema(description = "开户银行省份（apply_type=1 必填；缺失 →「开户银行省份必填」）")
	public String bank_prov;

	@Schema(description = "开户银行地区（apply_type=1 必填；缺失 →「开户银行地区必填」）")
	public String bank_area;

	@Schema(description = "企业开户银行支行名称（apply_type=1 必填；缺失文案代码原文为「企业开户银行的支行名称」）")
	public String bank_branch;

	@Schema(description = "个体户名称（apply_type=2 必填；缺失 →「个体户名称必填」）")
	public String solo_name;

	@Schema(description = "个体户经营地址（apply_type=2 必填；缺失 →「个体户经营地址必填」）")
	public String solo_business_address;

	@Schema(description = "个体户注册地址（apply_type=2 必填；缺失 →「个体户注册地址必填」）")
	public String solo_reg_address;

	@Schema(description = "个体户固定电话（apply_type=2 必填；缺失 →「个体户固定电话必填」）")
	public String solo_fixed_telephone;

	@Schema(description = "经营范围（apply_type=2 必填；缺失 →「经营范围必填」）")
	public String business_scope;

	@Schema(description = "职业（apply_type=2 必填；缺失 →「职业必填」）")
	public String occupation;

	@Schema(description = "用户姓名（apply_type=3 必填；缺失 →「用户姓名必填」）")
	public String user_name;

	@Schema(description = "证件类型（apply_type=3 必填；缺失 →「证件类型必填」）")
	public String id_card_type;

	@Schema(description = "身份证号（apply_type=3 必填；缺失 →「身份证号必填」）")
	public String id_card;

	@Schema(description = "手机号（apply_type=3 必填；缺失 →「手机号必填」）")
	public String user_mobile;

	@Schema(description = "入驻申请 ID（可选；已有行自动注入；客户端传入非空值 → 强制走更新路径，行不存在 → 包装 422「未查询到更新数据」）", nullable = true)
	public Object hfpay_enterapply_id;

	@Schema(description = "操作员用户 ID（可选透传写入）", nullable = true)
	public Object user_id;

	@Schema(description = "汇付用户客户号（可选透传写入）", nullable = true)
	public String user_cust_id;

	@Schema(description = "汇付账户 ID（可选透传写入）", nullable = true)
	public String acct_id;

	@Schema(description = "控股股东 JSON 原文（可选；apply_type=1 时被 3 展开键序列化覆写；2/3 透传写入）", nullable = true)
	public String controlling_shareholder;

	@Schema(description = "汇付订单号（可选透传写入）", nullable = true)
	public String hf_order_id;

	@Schema(description = "汇付订单日期（可选透传写入）", nullable = true)
	public String hf_order_date;

	@Schema(description = "汇付申请 ID（可选透传写入）", nullable = true)
	public String hf_apply_id;

	@Schema(description = "状态（可选透传写入；新行强制 1；已有行 status=2/3 拒绝编辑）", nullable = true)
	public String status;

	@Schema(description = "汇付响应码（可选透传写入）", nullable = true)
	public String resp_code;

	@Schema(description = "汇付响应描述（可选透传写入）", nullable = true)
	public String resp_desc;

	@Schema(description = "银行名称（可选透传写入）", nullable = true)
	public String bank_name;

	@Schema(description = "银行省名（可选透传写入）", nullable = true)
	public String bank_prov_name;

	@Schema(description = "银行市名（可选透传写入）", nullable = true)
	public String bank_area_name;

	@Schema(description = "联系人证件号（可选透传写入）", nullable = true)
	public String contact_cert_num;

	@Schema(description = "开户许可证号（可选透传写入）", nullable = true)
	public String open_license_no;

	@Schema(description = "营业执照图片・汇付侧（可选透传写入）", nullable = true)
	public String business_code_img;

	@Schema(description = "营业执照图片本地路径（可选透传写入）", nullable = true)
	public String business_code_img_local;

	@Schema(description = "组织机构代码证图片・汇付侧（可选透传写入）", nullable = true)
	public String institution_code_img;

	@Schema(description = "组织机构代码证图片本地路径（可选透传写入）", nullable = true)
	public String institution_code_img_local;

	@Schema(description = "税务登记证图片・汇付侧（可选透传写入）", nullable = true)
	public String tax_code_img;

	@Schema(description = "税务登记证图片本地路径（可选透传写入）", nullable = true)
	public String tax_code_img_local;

	@Schema(description = "统一社会信用代码证图片・汇付侧（可选透传写入）", nullable = true)
	public String social_credit_code_img;

	@Schema(description = "统一社会信用代码证图片本地路径（可选透传写入）", nullable = true)
	public String social_credit_code_img_local;

	@Schema(description = "法人证件正面图片・汇付侧（可选透传写入）", nullable = true)
	public String legal_card_imgz;

	@Schema(description = "法人证件正面图片本地路径（可选透传写入）", nullable = true)
	public String legal_card_imgz_local;

	@Schema(description = "法人证件反面图片・汇付侧（可选透传写入）", nullable = true)
	public String legal_card_imgf;

	@Schema(description = "法人证件反面图片本地路径（可选透传写入）", nullable = true)
	public String legal_card_imgf_local;

	@Schema(description = "开户许可证图片・汇付侧（可选透传写入）", nullable = true)
	public String bank_acct_img;

	@Schema(description = "开户许可证图片本地路径（可选透传写入）", nullable = true)
	public String bank_acct_img_local;

	@Schema(description = "银行账号正面图片・汇付侧（可选透传写入）", nullable = true)
	public String bank_acct_num_imgz;

	@Schema(description = "银行账号反面图片・汇付侧（可选透传写入）", nullable = true)
	public String bank_acct_num_imgf;

	@Schema(description = "银行账号正面图片本地路径（可选透传写入）", nullable = true)
	public String bank_acct_num_imgz_local;

	@Schema(description = "银行账号反面图片本地路径（可选透传写入）", nullable = true)
	public String bank_acct_num_imgf_local;
}