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
 * 仅 OpenAPI 文档；获取有效的门店列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({list,total_count,tagList})}，
 * DistributorController:2044-2048）。storesOnlyMode=true：仅非分销员门店（is_distributor=false），无虚拟门店/商户/员工 scope，
 * province/city/area 精确匹配。data 恒 3 键 list（行见 DistributionAdminListRow）+ total_count（Integer）+ tagList（顶层去重标签，13 键）。
 * 分页 page 缺省 1、pageSize 缺省 1000；scope 空/标签无匹配 → {list:[],total_count:0,tagList:[]}。
 */
@Schema(name = "DistributionGetShopSuccessEnvelope")
public class DistributionGetShopSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "门店列表结果（list + total_count + tagList 三键）")
	public DistributionGetShopDataDoc data;

	@Schema(name = "DistributionGetShopData")
	public static class DistributionGetShopDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionAdminListRowDoc.class),
				arraySchema = @Schema(description = "门店行（81 固定键 + 条件 *_lang；无匹配为 []）"))
		public List<DistributionAdminListRowDoc> list;

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = DistributionAdminListRowDoc.DistributionAdminListTagRowDoc.class),
				arraySchema = @Schema(description = "本页店铺关联的顶层去重标签（13 键；无则 []）"))
		public List<DistributionAdminListRowDoc.DistributionAdminListTagRowDoc> tagList;
	}
}