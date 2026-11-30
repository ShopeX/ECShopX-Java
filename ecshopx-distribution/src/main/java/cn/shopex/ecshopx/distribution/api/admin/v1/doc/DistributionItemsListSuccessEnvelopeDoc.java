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
 * 仅 OpenAPI 文档；获取店铺关联商品列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorController:1783-1785），对应 {@code DistributorItemsListOrchestratorImpl.list}。
 * data 恒 4 键 list（行见 DistributionItemsListRow）+ total_count（Long，countByParams 全量）+ warning_store（Integer，预警库存）
 * + filter（回显过滤快照，动态键）。distributor_id≤0/标签无匹配/类目无商品 → {list:[],total_count:0}（无 warning_store/filter）。
 */
@Schema(name = "DistributionItemsListSuccessEnvelope")
public class DistributionItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品列表结果（list + total_count + warning_store + filter）")
	public DistributionItemsListDataDoc data;

	@Schema(name = "DistributionItemsListData")
	public static class DistributionItemsListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionItemsListRowDoc.class),
				arraySchema = @Schema(description = "商品行（基础 106 键 + 条件 SKU/药品键；无匹配为 []）"))
		public List<DistributionItemsListRowDoc> list;

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Long total_count;

		@Schema(description = "店铺预警库存（getDistributorWarningStore）", example = "0")
		public Integer warning_store;

		@Schema(
				description =
						"过滤快照回显（toFilterSnapshot + distributor_id/company_id；动态键）。已证键：distributor_id、company_id、item_type、"
								+ "is_can_sale、is_default、item_id、item_category、supplier_id、store|gt、store|lt、store|lte、supplier_id|gte、audit_status、"
								+ "goods_bn、barcode、brand_id、approve_status、is_gift、templates_id、item_name、is_sku 等（按实际过滤条件出现）。"
								+ "样例：{\"company_id\":1,\"distributor_id\":1,\"item_type\":\"normal\",\"is_default\":true}")
		public Object filter;
	}
}