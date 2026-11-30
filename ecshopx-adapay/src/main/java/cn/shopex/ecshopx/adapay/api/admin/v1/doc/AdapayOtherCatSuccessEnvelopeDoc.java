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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AdapayOpenAccountOtherCatService.otherCat}，data 固定三键）。
 */
@Schema(name = "AdapayOtherCatSuccessEnvelope")
public class AdapayOtherCatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "枚举字典")
	public AdapayOtherCatDataDoc data;

	@Schema(name = "AdapayOtherCatData")
	public static class AdapayOtherCatDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = AdapayOtherCatEntryDoc.class),
				arraySchema =
						@Schema(description = "费率类型，固定 [{01,标准费率线上},{02,标准费率线下}]"))
		public List<AdapayOtherCatEntryDoc> fee_type;

		@ArraySchema(
				schema = @Schema(implementation = AdapayOtherCatEntryDoc.class),
				arraySchema = @Schema(description = "入驻模式，固定 [{1,服务商模式}]"))
		public List<AdapayOtherCatEntryDoc> model_type;

		@ArraySchema(
				schema = @Schema(implementation = AdapayOtherCatEntryDoc.class),
				arraySchema =
						@Schema(
								description =
										"商户种类（按 merchant_type_name 过滤）：企业→[{2,国营企业},{3,私营企业}]；"
												+ "个体户→[{5,个体工商户}]；政府事业单位→[{1,政府机构},{7,事业单位}]；"
												+ "小微商户→[{8,小微}]；其他组织→[{4,外资企业}]；其余/缺失→[]"))
		public List<AdapayOtherCatEntryDoc> mer_type;
	}
}