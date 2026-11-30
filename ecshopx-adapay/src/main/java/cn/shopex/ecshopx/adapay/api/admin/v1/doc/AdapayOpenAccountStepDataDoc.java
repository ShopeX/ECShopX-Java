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
 * 仅 OpenAPI 文档；商户开户步骤 data，对应
 * {@code AdapayOpenAccountStepService.openAccountStep}（step + info 三子对象）。
 * 子对象查无记录时为 null（ApiResult NON_NULL 序列化下键被省略；SubmitLicense null 时为 []）。
 */
@Schema(name = "AdapayOpenAccountStepData", description = "开户步骤与三段详情")
public class AdapayOpenAccountStepDataDoc {

	@Schema(
			description =
					"开户步骤：1 未进件成功；2 进件 succeeded；3 进件+入驻 succeeded；4 三段完成（证照审核 P）。"
							+ "step=3 且入驻超 5 天未提交证照（审核态非 I）时回退 1 并把进件/入驻置 failed（写副作用）",
			example = "4")
	public Integer step;

	@Schema(description = "三段详情")
	public AdapayOpenAccountStepInfoDoc info;

	@Schema(name = "AdapayOpenAccountStepInfo")
	public static class AdapayOpenAccountStepInfoDoc {

		@Schema(
				description =
						"进件详情（键集见 AdapayMerchantEntryInfoData；查无为 null，NON_NULL 下键省略）。"
								+ "DataPass 屏蔽态（x-datapass-block truthy 或 demo 租户）时 cont_name/legal_name "
								+ "脱敏姓名、cust_tel/legal_mp/cont_phone 脱敏手机号、legal_idno 脱敏身份证、"
								+ "card_id_mask 脱敏银行卡、card_name 脱敏姓名",
				nullable = true)
		public AdapayMerchantEntryInfoDataDoc MerchantEntry;

		@Schema(
				description = "入驻详情（键集见 AdapayMerchantResidentInfoData；查无为 null，NON_NULL 下键省略）",
				nullable = true)
		public AdapayMerchantResidentInfoDataDoc MerchantResident;

		@Schema(
				description =
						"证照详情（键集见 AdapayLicenseSubmitInfoData；查无为 []）。屏蔽态时 cert_name 脱敏姓名、"
								+ "cert_id 脱敏身份证，legal_certId_front_url/legal_cert_id_back_url/"
								+ "account_opening_permit_url/cert_front_image_url/cert_back_image_url"
								+ " 替换为固定占位图 URL",
				example = "[]")
		public Object SubmitLicense;
	}
}