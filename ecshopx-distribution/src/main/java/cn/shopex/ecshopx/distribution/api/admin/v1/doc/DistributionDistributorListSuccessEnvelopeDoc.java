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
 * 仅 OpenAPI 文档；获取店铺列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorController:589）。data 恒 5 键（DistributorListQueryHandlerImpl.handle:135-141）：
 * list（门店行数组，基础行 DistributionAdminListRow + 附加键 allOf）、total_count（int）、tagList（顶部标签行 13 键）、
 * distributor_self（**Long 标量**：平台总店 distributor_id，无则 0）、datapass_block（int 1/0，x-datapass-block 真值时 1 并脱敏 mobile/contact）。
 * 只读查询。@Activated(routeAlias="distributor.list")。
 */
@Schema(name = "DistributionDistributorListSuccessEnvelope")
public class DistributionDistributorListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 5 键）")
	public DistributionDistributorListDataDoc data;

	@Schema(name = "DistributionDistributorListData")
	public static class DistributionDistributorListDataDoc {

		@ArraySchema(
				schema =
						@Schema(
								allOf = {
									DistributionAdminListRowDoc.class,
									DistributionDistributorListRowExtraDoc.class
								}),
				arraySchema = @Schema(description = "门店行数组（基础门店行 + 附加键 is_openAccount/link/discountCardList[/itemList]）"))
		public List<Object> list;

		@Schema(description = "总条数", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = DistributionAdminListRowDoc.DistributionAdminListTagRowDoc.class),
				arraySchema = @Schema(description = "顶部标签关联行数组（恒 13 键）"))
		public List<DistributionAdminListRowDoc.DistributionAdminListTagRowDoc> tagList;

		@Schema(description = "平台总店 distributor_id（Long 标量；无总店则 0）", example = "1")
		public Long distributor_self;

		@Schema(description = "数据通行证拦截标记（1 拦截并脱敏 mobile/contact；0 否）", example = "0")
		public Integer datapass_block;
	}
}