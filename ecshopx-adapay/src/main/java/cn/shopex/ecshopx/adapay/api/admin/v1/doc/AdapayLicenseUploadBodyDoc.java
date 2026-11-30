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
 * 仅 OpenAPI 文档；adapay.license.upload 的 multipart/form-data 全量 schema
 * （文件 part file + 字段 part file_type）。字段来源 {@code OpenAccountController#uploadLicense}。
 */
@Schema(
		name = "AdapayLicenseUploadBody",
		description = "上传商户证照 multipart/form-data 请求体：文件 part file + 字段 part file_type（file_type 也可经 query 提供）")
public class AdapayLicenseUploadBodyDoc {

	@Schema(
			description = "证照图片（multipart 文件 part）；必填非空，否则「请上传图片」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public String file;

	@Schema(
			description =
					"证照类型；必填；01 三证合一码/02 身份证正面/03 反面/04 门店/05 开户许可证/06 股东正面/"
							+ "07 股东反面/08 结算证明/09 网站截图/10 行业资质/11 ICP/12 租赁/13 交易测试/14 业务证明",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {
				"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14"
			},
			example = "02")
	public String file_type;
}