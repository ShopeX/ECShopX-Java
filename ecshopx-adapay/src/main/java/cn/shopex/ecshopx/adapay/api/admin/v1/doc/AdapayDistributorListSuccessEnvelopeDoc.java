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
 * （data 仅 list 一键；元素形态随 JWT operator_type）。
 */
@Schema(name = "AdapayDistributorListSuccessEnvelope")
public class AdapayDistributorListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（仅 list 键）")
	public AdapayDistributorListDataDoc data;

	@Schema(name = "AdapayDistributorListData")
	public static class AdapayDistributorListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = AdapayDistributorListRowDoc.class),
				arraySchema =
						@Schema(
								description =
										"店铺数组：admin → 租户店铺前 100 条（created 降序，{distributor_id,name}）；"
												+ "dealer → JWT distributor_ids 原样透传（通常 {name,distributor_id字符串}，"
												+ "来源 dealer/rel 维护）；其余 operator_type → []"))
		public List<AdapayDistributorListRowDoc> list;
	}
}