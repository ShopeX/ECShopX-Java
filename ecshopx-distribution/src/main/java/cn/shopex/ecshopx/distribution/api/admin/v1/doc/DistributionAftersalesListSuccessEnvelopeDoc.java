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
 * 仅 OpenAPI 文档；获取可退货店铺列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * DistributorController:3234）。data 恒 2 键（OfflineAftersalesDistributorListService:137-140）：
 * list（门店行数组，复用管理端门店行 DistributionAdminListRow：formatStoreRow + 多语言；商户范围 effectiveMerchantId&gt;0 时移除 merchant_name）、
 * total_count（int；distributor_id&gt;0 且 page=1 时置顶当前店铺并 +1，已选模式仅 offline_aftersales_self≠0 才置顶）。
 * 过滤 is_valid=true、offline_aftersales_other=1、排除自身 distributor_id。只读查询。@Activated(routeAlias="distributor.aftersales.list")。
 */
@Schema(name = "DistributionAftersalesListSuccessEnvelope")
public class DistributionAftersalesListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DistributionAftersalesListDataDoc data;

	@Schema(name = "DistributionAftersalesListData")
	public static class DistributionAftersalesListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionAdminListRowDoc.class),
				arraySchema =
						@Schema(
								description =
										"可退货门店行数组（复用管理端门店行 89 键；商户范围时移除 merchant_name；可能含置顶当前店铺行）"))
		public List<DistributionAdminListRowDoc> list;

		@Schema(description = "总条数（含置顶行）", example = "1")
		public Integer total_count;
	}
}