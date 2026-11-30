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
 * 仅 OpenAPI 文档；商户证照详情 data，对应
 * {@code AdapaySubmitLicenseInfoService.submitLicenseInfo}：
 * 23 固定列（SUBMIT_LICENSE_COLUMN_ORDER）+ 股东派生 4 条件键 +
 * 12 个按 file_type 解析的 *_url 条件键 + file_dir 条件键。
 * 查无记录时 data 为 []（空数组，见信封 example）。
 */
@Schema(
		name = "AdapayLicenseSubmitInfoData",
		description =
			"商户证照详情（23 固定键 + 条件键；查无记录时整个 data 为 []）。pic_id truthy=非空白且非\"0\"")
public class AdapayLicenseSubmitInfoDataDoc {

	// ── 23 固定列 ──

	@Schema(description = "提交记录 id（adapay_submit_license.id）", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "渠道商下商户 apiKey", example = "api_live_x")
	public String sub_api_key;

	@Schema(description = "统一社会信用代码图片 pic_id（企业商户必填，小微不填）", nullable = true, example = "pic_social")
	public String social_credit_code_id;

	@Schema(description = "法人身份证正面 pic_id", example = "pic_front")
	public String legal_certId_front_id;

	@Schema(description = "法人身份证反面 pic_id", example = "pic_back")
	public String legal_cert_id_back_id;

	@Schema(description = "开户许可证 pic_id", example = "pic_permit")
	public String account_opening_permit_id;

	@Schema(description = "业务网址/商城地址（线上费率必填）", nullable = true, example = "https://shop.example.com")
	public String business_add;

	@Schema(description = "门店 pic_id（线下费率必填）", nullable = true)
	public String store_id;

	@Schema(description = "交易测试记录截图 pic_id", nullable = true)
	public String transaction_test_record_id;

	@Schema(description = "网站截图 pic_id", nullable = true)
	public String web_pic_id;

	@Schema(description = "租赁合同 pic_id", nullable = true)
	public String lease_contract_id;

	@Schema(description = "结算账号开户证明 pic_id", nullable = true)
	public String settle_account_certificate_id;

	@Schema(description = "业务场景证明材料 pic_id", nullable = true)
	public String buss_support_materials_id;

	@Schema(description = "ICP 备案许可 pic_id", nullable = true)
	public String icp_registration_license_id;

	@Schema(
			description = "行业资质文件类型：1 游戏类；2 直播类；3 小说图书类；4 其他",
			nullable = true,
			example = "4")
	public String industry_qualify_doc_type;

	@Schema(description = "行业资质文件 pic_id", nullable = true)
	public String industry_qualify_doc_license_id;

	@Schema(
			description =
					"股东信息 JSON 字符串原样（[{certId,certName,certBackImageId,certFrontImageId}]）；"
							+ "truthy 时另派生 cert_id/cert_name 等键；非法 JSON 报「股东信息格式错误」",
			nullable = true,
			example = "[{\"certId\":\"110101199001011234\",\"certName\":\"李四\","
					+ "\"certBackImageId\":\"pic_sh_back\",\"certFrontImageId\":\"pic_sh_front\"}]")
	public String shareholder_info_list;

	@Schema(description = "是否短信提醒：1 是 / 0 否", nullable = true, example = "1")
	public String is_sms;

	@Schema(description = "审核状态：W 待补充；I 初始；P 通过；R 拒绝", nullable = true, example = "P")
	public String audit_status;

	@Schema(description = "审核拒绝原因", nullable = true, example = "")
	public String audit_desc;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	// ── 股东派生条件键（shareholder_info_list truthy 且为非空 JSON 数组才出现）──

	@Schema(description = "股东身份证号（首个股东 certId；条件键；缺失为 null）", nullable = true, example = "110101199001011234")
	public String cert_id;

	@Schema(description = "股东姓名（首个股东 certName；条件键）", nullable = true, example = "李四")
	public String cert_name;

	@Schema(
			description = "股东身份证反面下载 URL（条件键：certBackImageId 匹配到上传记录且 file_url 非空；私有链接 3600 秒）",
			example = "https://example.com/storage/adapay/license/sh-back.jpg")
	public String cert_back_image_url;

	@Schema(description = "股东身份证正面下载 URL（条件键，同上）", example = "https://example.com/storage/adapay/license/sh-front.jpg")
	public String cert_front_image_url;

	// ── 按 file_type 解析的 *_url 条件键（对应 pic_id truthy 且匹配上传记录才出现）──

	@Schema(description = "三证合一码下载 URL（条件键；上传 file_type=01；私有链接 3600 秒）", example = "https://example.com/storage/adapay/license/social.jpg")
	public String social_credit_code_url;

	@Schema(description = "法人身份证正面下载 URL（条件键；file_type=02）", example = "https://example.com/storage/adapay/license/front.jpg")
	public String legal_certId_front_url;

	@Schema(description = "法人身份证反面下载 URL（条件键；file_type=03）", example = "https://example.com/storage/adapay/license/back.jpg")
	public String legal_cert_id_back_url;

	@Schema(description = "门店下载 URL（条件键；file_type=04）", example = "https://example.com/storage/adapay/license/store.jpg")
	public String store_url;

	@Schema(description = "开户许可证下载 URL（条件键；file_type=05）", example = "https://example.com/storage/adapay/license/permit.jpg")
	public String account_opening_permit_url;

	@Schema(description = "结算账户证明下载 URL（条件键；file_type=08）", example = "https://example.com/storage/adapay/license/settle.jpg")
	public String settle_account_certificate_url;

	@Schema(description = "网站截图下载 URL（条件键；file_type=09）", example = "https://example.com/storage/adapay/license/web.jpg")
	public String web_pic_url;

	@Schema(description = "行业资质证照下载 URL（条件键；file_type=10）", example = "https://example.com/storage/adapay/license/industry.jpg")
	public String industry_qualify_doc_license_url;

	@Schema(description = "ICP 备案许可下载 URL（条件键；file_type=11）", example = "https://example.com/storage/adapay/license/icp.jpg")
	public String icp_registration_license_url;

	@Schema(description = "租赁合同下载 URL（条件键；file_type=12）", example = "https://example.com/storage/adapay/license/lease.jpg")
	public String lease_contract_url;

	@Schema(description = "交易测试记录下载 URL（条件键；file_type=13）", example = "https://example.com/storage/adapay/license/test.jpg")
	public String transaction_test_record_url;

	@Schema(description = "业务辅助材料下载 URL（条件键；file_type=14）", example = "https://example.com/storage/adapay/license/support.jpg")
	public String buss_support_materials_url;

	@Schema(
			description =
					"URL 键 → 存储路径映射（条件键：至少解析出一个 URL 才出现；键集合为上方已出现的 *_url 键）",
			example = "{\"legal_certId_front_url\":\"adapay/license/front.jpg\","
					+ "\"legal_cert_id_back_url\":\"adapay/license/back.jpg\"}")
	public Object file_dir;
}