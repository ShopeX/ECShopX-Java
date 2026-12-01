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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；管理端商品列表成功信封（标准 ApiResult，ItemsController.getItemsList）。
 * 证据：{@code GoodsItemsListFacadeService.list}——data 恒 4 键 list/total_count/warning_store/filter。
 * 空形态（emptyResponse）：list=[]、total_count=0、warning_store、filter 仍回显。
 * filter 为解析后查询条件回显（{@code GoodsItemsListResponseFilterBuilder}）：平台路径蛇形 DSL 键
 * （company_id/item_type/is_default/supplier_id/distributor_id/item_id/item_category/price|gt/price|lt/store|gt/store|lt/store|lte/created|gte/created|lte/type/regions_id 等）
 * + 内部/查询快照透传键；供应商路径仅 company_id(字符串)/item_type/type/supplier_id/regions_id/is_default。
 */
@Schema(name = "GoodsItemsListSuccessEnvelope")
public class GoodsItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键）")
	public GoodsItemsListDataDoc data;

	@Schema(name = "GoodsItemsListData")
	public static class GoodsItemsListDataDoc {

		@Schema(description = "商品行（基础行 + 富化覆盖/药品条件键，见 GoodsItemsAdminListRow；空形态 []）")
		public List<GoodsItemsAdminListRowDoc> list;

		@Schema(description = "总条数（Long；空形态 0）", example = "1")
		public Long total_count;

		@Schema(description = "预警库存阈值（平台/供应商预警配置）", example = "10")
		public Integer warning_store;

		@Schema(
				description =
						"解析后查询条件回显（动态键对象）。平台路径固定键：company_id、item_type（缺省 services）、is_default=true（非 SKU）、"
								+ "supplier_id（供应商模式 supplier_id|gte=1+audit_status=approved / 非供应商 supplier_id=0 / eq / in）、"
								+ "distributor_id（eq/in；pathSource → distributor_id|gt=0）、item_id（命中 ID 数组）、item_category（主类目展开键数组）、"
								+ "price|gt/price|lt（分）、store|gt/store|lt/store|lte（预警）、created|gte/created|lte、type、regions_id 及其余透传键；"
								+ "供应商路径仅 company_id（字符串）/item_type/type/supplier_id/regions_id/is_default。operate_source 不回显。",
				example = "{\"company_id\":1,\"item_type\":\"normal\",\"is_default\":true}")
		public Object filter;
	}
}