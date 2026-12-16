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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除经销商商品成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorController:1951）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorItemsDeleteService.deleteByFilter}）：先按待删行 default_item_id 调度该店搜索索引 DELETE，
 * 再按 company_id + distributor_id + goodsIds 删除 distributor_items 关联（goodsIds 空则直接返回，删除 0 行仍 status:true）；
 * 成功后写操作日志（log_type=operator，operator_name=删除经销商商品）。
 */
@Schema(name = "DistributionItemsDeleteSuccessEnvelope")
public class DistributionItemsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public DistributionItemsDeleteDataDoc data;

	@Schema(name = "DistributionItemsDeleteData")
	public static class DistributionItemsDeleteDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}