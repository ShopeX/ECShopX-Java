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
 * 仅 OpenAPI 文档；SKU 列表成功信封（标准 ApiResult，ItemsController.getSkuList）。
 * 证据：{@code GoodsItemsListFacadeService.listSku}——data 恒 4 键 list/total_count/warning_store/filter。
 * 空形态（emptySkuListResponse：category/tag_id/item_bn 无命中、item_id 交集为空）：list=[]、total_count=0，
 * warning_store/filter 仍回显，且 filter 恒用平台回显形态（build 而非 buildForPath）。
 * warning_store：平台路径或 supplier 路径非 supplier 操作员 → 平台预警配置；supplier 路径 supplier 操作员 → 供应商预警配置。
 * filter（{@code GoodsItemsListResponseFilterBuilder}）：平台路径蛇形 DSL 键 + 解析后查询条件透传；
 * 供应商路径仅 company_id(字符串)/item_type/type/supplier_id/regions_id/is_default。
 */
@Schema(name = "GoodsSkuListSuccessEnvelope")
public class GoodsSkuListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键）")
	public GoodsSkuListDataDoc data;

	@Schema(name = "GoodsSkuListData")
	public static class GoodsSkuListDataDoc {

		@Schema(description = "SKU/商品行（见 GoodsSkuListRow；空形态 []）")
		public List<GoodsSkuListRowDoc> list;

		@Schema(description = "总条数（Long；空形态 0；SKU 模式带 ID 过滤时全量返回但 total_count 仍为命中总数）", example = "1")
		public Long total_count;

		@Schema(description = "预警库存阈值（平台/供应商预警配置）", example = "10")
		public Integer warning_store;

		@Schema(
				description =
						"解析后查询条件回显（动态键对象）。平台路径固定键：company_id、item_type（缺省 services）、"
								+ "is_default=true（仅非 SKU 模式）、distributor_id（非 SKU 模式 eq 整数值；SKU 模式或显式 item_id 且 distributor_id=0 时移除店铺过滤，回显 query 快照 long 值）、"
								+ "item_id（category/item_id/tag_id/item_bn 命中 ID 数组）、item_category（主类目展开键数组）、"
								+ "price|gt/price|lt（分）、store|gt/store|lt、store|lte（is_warning 真值）、type，"
								+ "及其余解析后透传键（is_gift 0/1、item_name、consume_type、templates_id、regions_id、nospec、approve_status、audit_status、"
								+ "rebate 0..3、rebate_type、special_type、is_warning、brand_id 等）；operate_source 不回显。"
								+ "供应商路径仅 company_id（字符串）/item_type/type（字符串）/supplier_id（supplier 操作员 eq）/regions_id/is_default（非 SKU）。"
								+ "空形态 filter 恒用平台形态。",
				example = "{\"company_id\":1,\"item_type\":\"normal\",\"is_default\":true}")
		public Object filter;
	}
}