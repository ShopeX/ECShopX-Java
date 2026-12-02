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
 * 仅 OpenAPI 文档；可售商品列表行（allOf 管理端列表行 GoodsItemsAdminListRow + onsale 专属键）。
 * 证据：{@code GoodsItemsListFacadeService.listOnsaleItems}——
 * {@code DistributorItemsListSkuSpecApplier.apply}（item_spec/item_spec_desc，nospec 归一 Boolean、default_item_id≤0 回落 item_id）、
 * {@code ItemLogisticsStoreEnricher.enrichListRowsWithLogisticsStore}（logistics_store）、
 * 店铺分支 {@code DistributorItemsRelListCoreService.applyDistributorSkuReplace}（item_owner_distributor_id/platform_price/
 * platform_store/distributor_store/goods_can_sale/is_can_sale/is_total_store，价/库存/上架按店铺关系替换）、
 * {@code OnsalePlatformStoreSupport.appendPlatformStoreForOnsaleSkuList}（平台表分支门开启时附 platform_store）、
 * {@code OfflineOnsaleStoreSupport.applyOfflineWarehouseStoreForOnsaleSkuList}（standard：行 offline_warehouse_enabled + 掩码 platform_store）。
 */
@Schema(name = "GoodsItemsOnsaleListRow", allOf = {GoodsItemsAdminListRowDoc.class})
public class GoodsItemsOnsaleListRowDoc {

	@Schema(description = "规格列表（item_spec 属性关系组装，键见 GoodsItemsOnsaleSpec；无规格 []）")
	public List<GoodsItemsOnsaleSpecDoc> item_spec;

	@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；无规格 \"\"）", example = "颜色:白色,尺码:XL")
	public String item_spec_desc;

	@Schema(description = "物流库存（平台库存富化恒写入；店铺替换分支被覆盖为替换前平台库存）", example = "100")
	public Integer logistics_store;

	@Schema(description = "商品原归属店铺 ID（**店铺替换分支条件键**：替换前 distributor_id）", example = "0")
	public Long item_owner_distributor_id;

	@Schema(description = "平台价（单位分；**店铺替换分支条件键**：替换前 price）", example = "10000")
	public Integer platform_price;

	@Schema(
			description =
					"云仓可购量（**店铺替换分支**；standard：门店有货→0，门店无货且 offline_warehouse_enabled→仓池；"
							+ "非 standard：非 BBC 且 is_platform_store_buy 时出现）",
			example = "100")
	public Integer platform_store;

	@Schema(
			description =
					"线下仓库规则开关（**standard 且店铺>0 条件键**：SKU 门店×SPU 规则是否允许云仓兜底；"
							+ "与门店是否有货无关；即时购买/云仓入口读此行 + platform_store）",
			example = "true",
			nullable = true)
	public Boolean offline_warehouse_enabled;

	@Schema(description = "门店库存（**店铺替换分支条件键**：店铺关系 store；无店铺关系 -1）", example = "5")
	public Integer distributor_store;

	@Schema(description = "店铺关系商品可售（**店铺替换分支条件键**；无店铺关系 false）", example = "true")
	public Boolean goods_can_sale;

	@Schema(description = "店铺关系可售（**店铺替换分支条件键**；无店铺关系 false；false/null → approve_status 替换为 instock）", example = "true")
	public Boolean is_can_sale;

	@Schema(description = "店铺关系是否共享总库存（**店铺替换分支条件键**；无店铺关系 false）", example = "false")
	public Boolean is_total_store;

	@Schema(name = "GoodsItemsOnsaleSpec", description = "可售列表规格项（item_spec 属性关系；自定义值名优先）")
	public static class GoodsItemsOnsaleSpecDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "2")
		public Long spec_value_id;

		@Schema(description = "规格名（属性缺失 \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无自定义 null）", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "规格值名（自定义优先，否则属性值；缺失 \"\"）", example = "白色")
		public String spec_value_name;

		@Schema(description = "商品规格图 URL 列表（无 []）")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（商品图优先，否则属性值图；无 \"\"）", example = "")
		public String spec_image_url;
	}
}