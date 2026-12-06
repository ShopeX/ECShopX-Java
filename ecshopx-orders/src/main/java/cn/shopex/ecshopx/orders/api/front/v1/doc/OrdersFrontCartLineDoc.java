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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 购物车行（allOf 基础 25 键 + SKU 窄键 + 分支富化键）。
 * 证据链：WxappH5CartListService.cartToLineMap（SKU 窄键覆盖）→ CheckoutCartDistributorStoreOverlayService.applyForLines
 * （distributor/drug 店铺库存/价格覆盖：is_total_store/logistics_store/store/price）→
 * ItemLogisticsStoreEnricher.applyCartLinesDisplayStoreAfterOverlay（logistics_store/store 展示合成）→
 * partitionZeroStoreValidLines（可用库存 0 → store=0 移入 invalid_cart）→
 * WxappH5PackageCartSupport.enrichPackageCartLine（package 行：packages/主品价/数量 clamp）→
 * WxappH5DistributorCartPromotionService（distributor：limitedTimeSaleAct/activity_price/promotions/full_gift_id/
 * plus_buy_id/activity_id/activity_info/discount_fee/total_fee）→ WxappH5CartMemberPriceEnrichmentService
 * （member_price/member_discount/discount_fee/discount_desc/grade_name/activity_info）→
 * finalizeDistributorCartLineRows + ensurePhpLineDefaultsForCartList（distributor/pointsmall：cart_id 兜底 0、
 * isAccumulate/is_last_price=false、discount_fee=0、activity_info=[]、parent_id=0、type 字符串化、
 * origincountry_name/origincountry_img_url 条件、market_price/goods_id/item_category/item_spec_desc 字符串化、
 * pics 首图字符串、total_fee=max(0,price*num-discount_fee) 字符串；package 行 total_fee=主品+子品合计）。
 * 非 distributor/pointsmall 分支行仅 normalizePicsToJsonString（pics JSON 数组字符串）+ 聚合器促销标签
 * promotion_activity/activity_price（GoodsItemsListPromotionEnrichmentService.enrich）。
 * 会员优选不合格 → 原始 25 键行（pics 归一）直接进 invalid_cart。
 */
@Schema(name = "OrdersFrontCartLine", allOf = {OrdersFrontCartLineBaseDoc.class},
		description = "购物车行（基础 25 键 + 条件 SKU/富化键；键集随 shop_type/活动/会员价分支）")
public class OrdersFrontCartLineDoc {

	@Schema(description = "上架状态（SKU 覆盖：onsale/offline_sale 有效；distributor 店铺失效强制 instock；无效行进 invalid_cart）", example = "onsale")
	public String approve_status;

	@Schema(description = "简介（SKU 覆盖，可 null）", example = "null")
	public String brief;

	@Schema(description = "图片（**分支归一**：distributor/pointsmall=首图 URL 字符串（无图 \"\"）；其他 shop_type=JSON 数组字符串（空 \"[]\"）；规格图命中=单 URL）", example = "https://cdn.example.com/a.jpg")
	public Object pics;

	@Schema(description = "库存（SKU 覆盖 + 店铺 overlay + 展示合成；可用库存 0 的普通行 store=0 移入 invalid_cart）", example = "100")
	public Object store;

	@Schema(description = "市场价（SKU 覆盖；distributor/pointsmall 行字符串化，0 → \"0\"）", example = "12000")
	public Object market_price;

	@Schema(description = "货品 SPU ID（SKU 覆盖；distributor/pointsmall 行字符串化，空时回填 item_id 字符串）", example = "501")
	public Object goods_id;

	@Schema(description = "分类（SKU 覆盖；distributor/pointsmall 行字符串化）", example = "1|2")
	public Object item_category;

	@Schema(description = "商品类型（SKU 覆盖；distributor/pointsmall 行 parseIntLoose 后字符串化，缺省 \"0\"）", example = "0")
	public Object type;

	@Schema(description = "跨境税率（SKU 覆盖，distributor/drug/pointsmall）", example = "0")
	public Object crossborder_tax_rate;

	@Schema(description = "税费策略 ID（SKU 覆盖；pointsmall 恒 \"0\"）", example = "0")
	public Object taxstrategy_id;

	@Schema(description = "计税数量（SKU 覆盖；pointsmall 恒 \"0\"）", example = "0")
	public Object taxation_num;

	@Schema(description = "产地国 ID（SKU 覆盖）", example = "0")
	public Object origincountry_id;

	@Schema(description = "是否药品（SKU 覆盖；pointsmall 恒 0）", example = "0")
	public Object is_medicine;

	@Schema(description = "起购数（SKU 覆盖；pointsmall 恒 0）", example = "1")
	public Object start_num;

	@Schema(description = "规格描述（SKU 覆盖；distributor/pointsmall 缺省 \"\" 且字符串化）", example = "颜色:红")
	public Object item_spec_desc;

	@Schema(description = "物流仓库存（distributor/drug SKU 窄键 + overlay/enricher 写入）", example = "0")
	public Integer logistics_store;

	@Schema(description = "供应商 ID（distributor/drug SKU 窄键）", example = "0")
	public Object supplier_id;

	@Schema(description = "供应商 SKU ID（distributor/drug SKU 窄键）", example = "0")
	public Object supplier_item_id;

	@Schema(description = "商品编号（**仅 pointsmall** SKU 窄键）", example = "BN001")
	public String item_bn;

	@Schema(description = "运费模板 ID（**仅 pointsmall** SKU 窄键）", example = "0")
	public Object templates_id;

	@Schema(description = "重量（**仅 pointsmall** SKU 窄键，Double）", example = "0.0")
	public Double weight;

	@Schema(description = "默认 SKU ID（**仅 pointsmall** SKU 窄键）", example = "1001")
	public Object default_item_id;

	@Schema(description = "是否总库存（**条件**：distributor/drug 店铺 overlay；bbc/standard 模式移除）", example = "true")
	public Boolean is_total_store;

	@Schema(description = "产地国名（**distributor/pointsmall 行**：type≠1 恒 \"\"；type=1 缺省 \"\"）", example = "")
	public String origincountry_name;

	@Schema(description = "产地国国旗（**distributor/pointsmall 行**：type≠1 恒 \"\"；type=1 缺省 \"\"）", example = "")
	public String origincountry_img_url;

	@Schema(description = "是否累计（**distributor/pointsmall 行** PHP 对齐缺省 false）", example = "false")
	public Boolean isAccumulate;

	@Schema(description = "是否最终价（**distributor/pointsmall 行**缺省 false；限时价/package 主品覆写 true，跳过会员价/满减）", example = "false")
	public Boolean is_last_price;

	@Schema(description = "父行 ID（**distributor/pointsmall 行**缺省 0；package 主品 0）", example = "0")
	public Object parent_id;

	@Schema(description = "行优惠（分；缺省 0；会员价=member_discount；满减分摊后为 Long；package 主品 0）", example = "0")
	public Object discount_fee;

	@Schema(description = "行应付（分字符串；distributor=max(0,price*num-discount_fee)，package=主品+子品合计；限时价=activity_price*num）", example = "20000")
	public String total_fee;

	@Schema(description = "活动明细数组（缺省 []；会员价 1 行 5 键；限时特惠 1 行 5 键 type=limited_time_sale；满减分摊追加 discount_desc 拷贝+discount_fee 字符串）")
	public List<OrdersFrontCartActivityInfoRowDoc> activity_info;

	@Schema(description = "会员价单价（分；**条件**：等级自定义价或折扣命中）", example = "9000")
	public Integer member_price;

	@Schema(description = "会员优惠合计（分；**条件**：同 member_price）", example = "2000")
	public Long member_discount;

	@Schema(description = "优惠文案（**条件**：会员价命中；VIP 引导=加入X立省N元 / 等级=等级名为您节省N元；无优惠 \"\"）", example = "")
	public String discount_desc;

	@Schema(description = "会员等级名（**条件**：会员价富化命中）", example = "VIP1")
	public String grade_name;

	@Schema(description = "限时特惠活动价（分；**条件**：distributor 限时特惠命中）", example = "8000")
	public Long activity_price;

	@Schema(description = "限时特惠活动信息（**条件**：distributor 限时特惠命中，9 键）")
	public OrdersFrontCartLimitedTimeSaleActDoc limitedTimeSaleAct;

	@Schema(description = "限购活动信息（**条件**：limited_buy 且 shop_type≠shop_offline 且等级命中，8 键）")
	public OrdersFrontCartLimitedBuyDoc limitedBuy;

	@Schema(description = "可用营销活动行数组（**条件**：distributor attachPromotions 命中；活动行去掉 items 键）")
	public List<OrdersFrontCartPromotionRowDoc> promotions;

	@Schema(description = "满赠活动 ID 数组（**条件**：full_gift 命中）")
	public List<Long> full_gift_id;

	@Schema(description = "加价购活动 ID 数组（**条件**：plus_price_buy 命中且 user_device≠pc；本端点 userDevice=null 恒可命中）")
	public List<Long> plus_buy_id;

	@Schema(description = "赠品无货提示（**条件**：distributor check_gift_store 开启且关联活动全部赠品无货；多活动用「；」拼接）", example = "赠品「示例赠品」暂时无货")
	public String gift_unavailable_tip;

	@ArraySchema(schema = @Schema(implementation = OrdersFrontCartPackageChildDoc.class),
			arraySchema = @Schema(description = "组合商品子品行数组（**条件**：activity_type=package 且校验通过；15 键）"))
	public List<OrdersFrontCartPackageChildDoc> packages;

	@Schema(description = "促销标签数组（**条件**：非 distributor/pointsmall 分支聚合器 enrich；6 条件键）")
	public List<OrdersFrontCartPromotionTagDoc> promotion_activity;
}