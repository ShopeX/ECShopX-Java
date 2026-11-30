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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取自提点列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * PickupLocationController:138）。data 恒 2 键（PickupLocationListService:187-190）：total_count（Long）、list（自提点行数组）。
 * 行 = 详情行（DistributionPickupLocationInfoRow，18 键）+ 附加 rel_distributor_name（allOf 组合）。
 * 店铺范围：distributor 传 rel_distributor_id 按关联查、未传按当前店铺自建；平台端传 rel 按 rel、未传仅总部自建（distributor_id=0）。只读。
 * @Activated(routeAlias="pickuplocation.list.get")。
 */
@Schema(name = "DistributionPickupLocationListSuccessEnvelope")
public class DistributionPickupLocationListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DistributionPickupLocationListDataDoc data;

	@Schema(name = "DistributionPickupLocationListData")
	public static class DistributionPickupLocationListDataDoc {

		@Schema(description = "总条数", example = "1")
		public Long total_count;

		@ArraySchema(
				schema =
						@Schema(
								allOf = {
									DistributionPickupLocationInfoRowDoc.class,
									DistributionPickupLocationListRowExtraDoc.class
								}),
				arraySchema = @Schema(description = "自提点行数组（详情行 18 键 + 附加 rel_distributor_name）"))
		public List<Object> list;
	}
}