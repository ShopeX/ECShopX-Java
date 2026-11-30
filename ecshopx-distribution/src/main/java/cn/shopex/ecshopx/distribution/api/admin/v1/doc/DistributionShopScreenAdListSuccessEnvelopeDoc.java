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
 * 仅 OpenAPI 文档；开屏广告列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ShopScreenController:283）。data 恒 2 键（ShopScreenAdvertisementListService:47-65）：total_count（int）、list（广告行 11 键数组）。
 * 按 company_id + distributor_id 过滤，sort/created 倒序分页。只读查询。本方法无 @Activated。
 */
@Schema(name = "DistributionShopScreenAdListSuccessEnvelope")
public class DistributionShopScreenAdListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DistributionShopScreenAdListDataDoc data;

	@Schema(name = "DistributionShopScreenAdListData")
	public static class DistributionShopScreenAdListDataDoc {

		@Schema(description = "总条数", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = DistributionShopScreenAdListRowDoc.class),
				arraySchema = @Schema(description = "广告行数组（11 键；空则 []）"))
		public List<DistributionShopScreenAdListRowDoc> list;
	}
}