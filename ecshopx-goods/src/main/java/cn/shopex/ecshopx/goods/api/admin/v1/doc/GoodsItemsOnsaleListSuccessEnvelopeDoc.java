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
 * 仅 OpenAPI 文档；可售商品列表成功信封（标准 ApiResult，ItemsController.getOnsaleItemsList）。
 * 证据：{@code GoodsItemsListFacadeService.listOnsaleItems}——data 恒 4 键 list/total_count/warning_store/filter；
 * 解析店铺 ID>0 时另附条件键 offline_warehouse_enabled（standard 线上库存规则消费）或 is_platform_store_buy（非 standard）。
 * 空形态（merchant 无有效店铺 / 文本过滤无命中）：list=[]、total_count=0、warning_store、filter 仍回显，无条件键。
 * filter 为解析后查询条件回显（{@code GoodsItemsListResponseFilterBuilder.build}，skuMode=true）：
 * 固定键 company_id/item_type=normal/type=0 + is_gift="0"/approve_status=[onsale,offline_sale]/audit_status=approved（店铺分支 filter 移除 approve_status）
 * + distributor_id（eq/in）/item_id（文本命中 ID 数组）/price|gt/price|lt/store|gt/store|lt/created|gte/created|lte + 其余透传键。
 */
@Schema(name = "GoodsItemsOnsaleListSuccessEnvelope")
public class GoodsItemsOnsaleListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键 + 解析店铺>0 条件键）")
	public GoodsItemsOnsaleListDataDoc data;

	@Schema(name = "GoodsItemsOnsaleListData")
	public static class GoodsItemsOnsaleListDataDoc {

		@Schema(description = "可售商品行（SKU 模式；基础行 + 富化 + onsale 专属键，见 GoodsItemsOnsaleListRow；空形态 []）")
		public List<GoodsItemsOnsaleListRowDoc> list;

		@Schema(description = "总条数（Long；空形态 0）", example = "1")
		public Long total_count;

		@Schema(description = "预警库存阈值（平台/供应商预警配置）", example = "10")
		public Integer warning_store;

		@Schema(
				description =
						"解析后查询条件回显（动态键对象）。固定键：company_id、item_type=normal、type=0、is_gift=\"0\"、"
								+ "approve_status=[onsale,offline_sale]（店铺分支移除）、audit_status=approved；"
								+ "distributor_id（eq 值/in 数组）、item_id（文本过滤命中 ID 数组）、price|gt/price|lt（分）、"
								+ "store|gt/store|lt、created|gte/created|lte 及其余透传键（含仅回显不参与查询的 supplier_id/item_source/item_id 原始串/"
								+ "supplier_name/is_warning/pathSource/from_page 等）。operate_source/is_sku/keywords/item_bn/barcode/tag_id_list/"
								+ "main_cat_id_list/category_list/price_gt/price_lt/store_gt/store_lt/store_status 不回显。",
				example = "{\"company_id\":1,\"item_type\":\"normal\",\"type\":0,\"is_gift\":\"0\",\"approve_status\":[\"onsale\",\"offline_sale\"],\"audit_status\":\"approved\"}")
		public Object filter;

		@Schema(
				description = "线下仓库启用（**条件键**：解析店铺>0 且 standard 线上库存规则消费时出现）",
				example = "false",
				nullable = true)
		public Boolean offline_warehouse_enabled;

		@Schema(
				description = "平台库存购买门（**条件键**：解析店铺>0 且非 standard 时出现；非 BBC menu_type 且门开启 → true）",
				example = "true",
				nullable = true)
		public Boolean is_platform_store_buy;
	}
}