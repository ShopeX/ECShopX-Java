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
 * 仅 OpenAPI 文档；提交商户证照请求字段（{@code @FlexibleBody Map}，不改运行时签名）。
 * 证据：{@code OpenAccountController.normalizeSubmitLicenseBody} 读取的 19 键 +
 * {@code AdapayLicenseSubmitService.submit / validateActionParams} 校验。
 * URL 值须与 adapay_upload_license.file_url（上传接口返回）trim 后一致才能匹配到 pic_id。
 */
@Schema(
		name = "AdapayLicenseSubmitCreateBody",
		description =
			"提交商户证照字段（JSON 或 form 双通道）。所有值 toString（null → 空串，不 trim）；"
					+ "注意现状：服务在组装出站报文后恒抛「暂不支持开户流程」，本接口当前不可能返回成功")
public class AdapayLicenseSubmitCreateBodyDoc {

	@Schema(
			description = "法人身份证正面图片 URL；必填非空白（否则「法人身份证正面必传」）；须匹配已上传证照",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://example.com/storage/adapay/license/front.jpg")
	public String legal_certId_front_url;

	@Schema(
			description = "法人身份证反面图片 URL；必填非空白（否则「法人身份证反面必传」）；须匹配已上传证照",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://example.com/storage/adapay/license/back.jpg")
	public String legal_cert_id_back_url;

	@Schema(
			description = "开户许可证图片 URL；必填非空白（否则「开户许可证必传」）；须匹配已上传证照",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://example.com/storage/adapay/license/permit.jpg")
	public String account_opening_permit_url;

	@Schema(
			description = "是否短信提醒；必填非空白（否则「是否短信提醒必传」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String is_sms;

	@Schema(
			description =
					"三证合一码（营业执照）图片 URL；进件 entry_mer_type=1（企业商户）时必填"
							+ "（否则「商户类型为企业商户，三证合一码必传」）",
			example = "https://example.com/storage/adapay/license/social.jpg")
	public String social_credit_code_url;

	@Schema(
			description =
					"业务网址/商城地址；入驻 fee_type=01（线上）时必填"
							+ "（否则「入驻的费率类型为线上，请传入商户的业务网址或者商城地址」）",
			example = "https://shop.example.com")
	public String business_add;

	@Schema(
			description = "门店图片 URL；入驻 fee_type=02（线下）时必填（否则「入驻的费率类型为线下，门店必传」）",
			example = "https://example.com/storage/adapay/license/store.jpg")
	public String store_url;

	@Schema(description = "交易测试记录图片 URL；可选", example = "https://example.com/storage/adapay/license/test.jpg")
	public String transaction_test_record_url;

	@Schema(description = "网站截图 URL；可选", example = "https://example.com/storage/adapay/license/web.jpg")
	public String web_pic_url;

	@Schema(description = "租赁合同图片 URL；可选", example = "https://example.com/storage/adapay/license/lease.jpg")
	public String lease_contract_url;

	@Schema(
			description = "结算账户证明图片 URL；可选",
			example = "https://example.com/storage/adapay/license/settle.jpg")
	public String settle_account_certificate_url;

	@Schema(
			description = "业务辅助材料 URL；可选（匹配后取上传记录主键 id 而非 pic_id）",
			example = "https://example.com/storage/adapay/license/support.jpg")
	public String buss_support_materials_url;

	@Schema(
			description = "ICP 备案许可证 URL；可选（匹配后取上传记录主键 id 而非 pic_id）",
			example = "https://example.com/storage/adapay/license/icp.jpg")
	public String icp_registration_license_url;

	@Schema(description = "行业资质文档类型；可选（透传出站 industryQualifyDocType）", example = "1")
	public String industry_qualify_doc_type;

	@Schema(
			description = "行业资质证照 URL；可选",
			example = "https://example.com/storage/adapay/license/industry.jpg")
	public String industry_qualify_doc_license_url;

	@Schema(
			description =
					"股东身份证反面 URL；股东四字段（cert_back_image_url/cert_front_image_url/cert_id/cert_name）"
							+ "任一非空则四项全必填（否则「股东信息必填」）",
			example = "https://example.com/storage/adapay/license/sh-back.jpg")
	public String cert_back_image_url;

	@Schema(description = "股东身份证正面 URL；股东四字段联动必填", example = "https://example.com/storage/adapay/license/sh-front.jpg")
	public String cert_front_image_url;

	@Schema(
			description = "股东身份证号；非空时须匹配 18 位身份证正则（否则「股东身份证号格式错误」）；股东四字段联动必填",
			example = "110101199001011234")
	public String cert_id;

	@Schema(description = "股东姓名；股东四字段联动必填", example = "李四")
	public String cert_name;
}