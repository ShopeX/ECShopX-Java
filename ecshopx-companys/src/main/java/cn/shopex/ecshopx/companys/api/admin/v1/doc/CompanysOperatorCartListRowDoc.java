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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；shop 桶内有效购物车行。键来源（按处理顺序）：
 * {@code OperatorCartDataListFacadeImpl.operatorCartEntityToRowMap}（基础 10 键）→
 * {@code OperatorCartHandleValidCartService.handle}（展示/计价键）→
 * {@code GoodsItemsListPromotionEnrichmentService.enrich}（promotion_activity/activity_price）→
 * {@code WxappGoodsItemsDetailPromotionActivityService.getCurrentActivityByItemId} 经
 * {@code mergeActivityOntoRow} putIfAbsent（activity_type/list）→
 * {@code WxappGoodsItemsListMemberPriceApplyService.applyForRows}（userId&gt;0：member_grade_name/member_price/vip_price/svip_price）→
 * {@code WxappH5DistributorCartPromotionService}（POS 促销：promotions/activity_id/activity_info/
 * full_gift_id/plus_buy_id/limitedTimeSaleAct/activity_price/is_last_price，重写 price/discount_fee/total_fee）→
 * {@code NormalOrderCheckoutCouponFacade}（券：coupon_discount/coupon_valid/discount_info，重写 total_fee/discount_fee）→
 * {@code NormalOrderPointDeductionApplyService}/{@code NormalOrderPointUpvaluationDeductionService}
 * （积分，仅第一个桶：share_points/point_fee/point/share_uppoints/share_point_up，point_use&gt;0 时重写 total_fee）。
 * 金额单位均为分。total_fee/discount_fee 等键的 JSON 类型随覆盖阶段变化，见各字段说明。
 */
@Schema(name = "CompanysOperatorCartListRow", description = "有效购物车行（基础列 + 展示计价 + 促销/券/积分预览覆盖）")
public class CompanysOperatorCartListRowDoc {

	// ── 基础 10 键（operatorCartEntityToRowMap） ──

	@Schema(description = "购物车行 ID（companys_operator_cart 自增主键）", example = "631")
	public Long cart_id;

	@Schema(description = "租户 ID（JWT company_id）", example = "38")
	public Long company_id;

	@Schema(description = "操作员 ID（JWT 当前 acting：Operator operator_id / POS pos_store_account_id，回退 id）", example = "21")
	public Long operator_id;

	@Schema(description = "店铺 ID（落库 distributor_id；0=平台池/总部）", example = "129")
	public Long distributor_id;

	@Schema(description = "货品 ID（SKU 维度）", example = "7666")
	public Long item_id;

	@Schema(description = "数量（落库 num，null→1；库存不足时内存按剩余库存计价不回写；num≤0 且库存>0 时置 1 并回写）", example = "1")
	public Long num;

	@Schema(description = "是否勾选（落库 is_checked；汇总仅计勾选行）", example = "true")
	public Boolean is_checked;

	@Schema(description = "商品特殊类型（落库 special_type，null→normal；已知 normal / drug，非封闭枚举）", example = "normal")
	public String special_type;

	@Schema(description = "行店铺类型，本接口固定 shop_offline", example = "shop_offline")
	public String shop_type;

	@Schema(description = "分桶店铺 ID（=distributor_id，null→0）", example = "129")
	public Long shop_id;

	// ── handle() 展示/计价键 ──

	@Schema(description = "销售单价（分；SKU unitPriceFen）", example = "19900")
	public Long sale_price;

	@Schema(description = "单价（分；SKU unitPriceFen；限时特惠行重写为活动基础价 itemData.price）", example = "19900")
	public Long price;

	@Schema(
			description =
					"是否末级价（初始 false；限时特惠行置 true，跳过满减/满折自动算价）",
			example = "false")
	public Boolean is_last_price;

	@Schema(
			description =
					"行优惠额（分，数值）：初始 0；满减/满折累加分摊额；券预览累加行分摊（int）",
			example = "1000")
	public Long discount_fee;

	@Schema(
			description =
					"行应付（分）：类型随覆盖阶段变化——初始数值(price×num)；POS 促销后字符串；"
							+ "券命中行为 int；积分抵扣行（仅第一个桶）为数值。示例为促销后字符串形态",
			example = "19000")
	public Object total_fee;

	@Schema(description = "可售库存（店铺/平台池口径；num 超库存时按本值计价）", example = "100")
	public Long store;

	@Schema(description = "原价/市场价（分；SKU marketPriceFen，缺省 =sale_price）", example = "19900")
	public Long market_price;

	@Schema(description = "商品简介（SKU brief，缺省空串）")
	public String brief;

	@Schema(description = "商品类型（SKU itemType，缺省 services；测试样例 normal）", example = "normal")
	public String item_type;

	@Schema(description = "上架状态（SKU approve_status，缺省 onsale；saleDisabled→instock；有效行仅 onsale/offline_sale）", example = "onsale")
	public String approve_status;

	@Schema(description = "商品名称（SKU itemName，缺省空串）", example = "java 一个规格 仅一个sku")
	public String item_name;

	@Schema(description = "展示图（优先规格图 spec_image_url，否则 pics 首图，否则空串）")
	public String pics;

	@Schema(description = "规格描述（本接口恒空串）", example = "")
	public String item_spec_desc;

	@Schema(description = "父行 ID，本接口恒 0", example = "0")
	public Integer parent_id;

	@Schema(description = "商品 ID（SKU goodsId>0 取之，否则 defaultItemId/item_id）", example = "7666")
	public Long goods_id;

	@Schema(description = "会员 ID（入参 user_id 归一；0=无会员）", example = "0")
	public Long user_id;

	@Schema(description = "商品分类（SKU itemCategory，字符串，可 null）")
	public String item_category;

	@Schema(description = "商品类型码（items.type：0 普通，1 跨境；type=1 的行入 invalid_cart）", example = "0")
	public Integer type;

	@Schema(description = "跨境税率（SKU crossborderTaxRate，缺省 \"0\"）", example = "0")
	public String crossborder_tax_rate;

	@Schema(description = "税策略 ID（SKU taxstrategyId，缺省 0）", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "计税数量（SKU taxationNum，缺省 0）", example = "0")
	public Integer taxation_num;

	@Schema(description = "原产国 ID（SKU origincountryId；缺省空串，故为数值或空串）", example = "0")
	public Object origincountry_id;

	@Schema(description = "是否药品（SKU isMedicine，缺省 0）", example = "0")
	public Integer is_medicine;

	@Schema(description = "是否处方药（仅 is_medicine=1 时出现；medicine_data.is_prescription 优先，缺省 0）", example = "0")
	public Integer is_prescription;

	@Schema(description = "起购数（SKU startNum，缺省 0）", example = "0")
	public Integer start_num;

	@Schema(description = "原产国名称，本接口恒空串", example = "")
	public String origincountry_name;

	@Schema(description = "原产国国旗图 URL，本接口恒空串", example = "")
	public String origincountry_img_url;

	// ── 促销标签富化（enrich） ──

	@Schema(
			description =
					"促销标签列表（守卫通过恒为列表，可空；元素见 CompanysOperatorCartListPromotionTag；"
							+ "店铺范围/人群过滤后按 activity_price DESC）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListPromotionTagDoc.class))
	public List<Object> promotion_activity;

	@Schema(
			description =
					"活动价（分）：enrich 对 single_group/normal/limited_time_sale 标签写最低通过价；"
							+ "限时特惠行重写为 itemData.activity_price（不改 price）",
			example = "19000")
	public Long activity_price;

	// ── 详情活动合并（mergeActivityOntoRow，putIfAbsent） ──

	@Schema(
			description =
					"活动类型：seckill / limited_time_sale / group / limited_buy（详情活动合并）；"
							+ "满减/满折命中后被覆盖为 marketing_type（full_minus / full_discount）",
			example = "limited_time_sale")
	public String activity_type;

	@Schema(
			description =
					"活动 SKU 价目表（动态键：货品 ID 字符串 → 单元格对象；仅详情活动命中时出现）。"
							+ "seckill/limited_time_sale 单元格：seckill_id/item_id/limit_num/sales_store/price/activity_price"
							+ "（seckill_type=normal 另有 store）；group 单元格：item_id/limit_num/price/activity_price/store；"
							+ "limited_buy 单元格：item_id/limit_num/price=9999/sales_store=0。"
							+ "样例为 group 分支测试真实值",
			example = "{\"100\":{\"item_id\":100,\"activity_price\":8800,\"store\":10,\"price\":5000}}")
	public Object list;

	// ── 会员价（userId>0） ──

	@Schema(description = "会员等级名（等级解析结果；回退等级为空串；仅 userId>0）", example = "普通会员")
	public String member_grade_name;

	@Schema(description = "会员价（分；自定义等级价优先，否则 price−price×discount/100 四舍五入；仅 userId>0 且命中）", example = "18905")
	public Integer member_price;

	@Schema(description = "VIP 价（分；仅配置了 lv_type=vip 的 VIP 等级且命中自定义价/特权折扣时出现）")
	public Integer vip_price;

	@Schema(description = "SVIP 价（分；仅配置了 lv_type=svip 的 VIP 等级且命中时出现）")
	public Integer svip_price;

	// ── POS 促销覆盖（WxappH5DistributorCartPromotionService） ──

	@Schema(
			description =
					"命中的营销活动列表（满减/满折等，元素为活动对象去掉 items；见 CompanysOperatorCartListPromotion；"
							+ "full_gift/plus_price_buy 不入本列表，分别写 full_gift_id/plus_buy_id）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListPromotionDoc.class))
	public List<Object> promotions;

	@Schema(description = "命中营销活动 ID（attachPromotions 写入；满减/满折分摊时覆盖为 marketing_id）", example = "301")
	public Long activity_id;

	@Schema(description = "行优惠明细列表（限时特惠/满减/满折分摊描述；元素见 CompanysOperatorCartListActivityInfo）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListActivityInfoDoc.class))
	public List<Object> activity_info;

	@Schema(description = "命中满赠活动 ID 列表（仅 full_gift 命中行）")
	@ArraySchema(schema = @Schema(type = "integer", format = "int64"))
	public List<Object> full_gift_id;

	@Schema(description = "命中加价购活动 ID 列表（仅 plus_price_buy 命中行）")
	@ArraySchema(schema = @Schema(type = "integer", format = "int64"))
	public List<Object> plus_buy_id;

	@Schema(description = "限时特惠活动对象（仅 limited_time_sale 行；见 CompanysOperatorCartListLimitedTimeSaleAct）")
	public CompanysOperatorCartListLimitedTimeSaleActDoc limitedTimeSaleAct;

	@Schema(description = "营销类型（仅加价购 Redis 已选换购品时写 plus_price_buy）", example = "plus_price_buy")
	public String marketing_type;

	// ── 券预览行级（NormalOrderCheckoutCouponFacade，行分摊>0） ──

	@Schema(description = "行券优惠（分，字符串；仅券命中行）", example = "495")
	public String coupon_discount;

	@Schema(description = "券适用标记（仅折扣券命中行写 true；代金券不写本键）", example = "true")
	public Boolean coupon_valid;

	@Schema(
			description =
					"行优惠信息列表（既有元素保留 + 追加券分摊条目；元素键同 coupon_info，"
							+ "见 CompanysOperatorCartListCouponInfo，type=coupon_discount/cash_discount）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListShopDoc.CompanysOperatorCartListCouponInfoDoc.class))
	public List<Object> discount_info;

	// ── 积分预览行级（仅第一个桶） ──

	@Schema(
			description =
					"行分摊积分（仅第一个桶、point_use>0；升值活动 MAX 阶段 point_use=0 也写；"
							+ "非升值活动为字符串，升值活动为数值）",
			example = "1000")
	public Object share_points;

	@Schema(description = "行积分抵扣金额（分，数值；条件同 share_points，上限为行 total_fee）", example = "100")
	public Long point_fee;

	@Schema(description = "行分摊积分回显（=share_points，类型随之）", example = "1000")
	public Object point;

	@Schema(description = "行分摊赠送积分（仅升值活动；MAX 阶段 point_use=0 也写）", example = "0")
	public Long share_uppoints;

	@Schema(description = "基础/赠送积分拆分值（仅升值活动部分使用分支：point_use>0 且超出基础可用）")
	public Long share_point_up;

	@Schema(name = "CompanysOperatorCartListPromotionTag")
	public static class CompanysOperatorCartListPromotionTagDoc {

		@Schema(description = "促销标签 ID（promotions_items_tag；实体非 null 时出现）", example = "205")
		public Long promotion_id;

		@Schema(description = "标签类型（single_group/normal/limited_time_sale/full_discount/full_minus/full_gift/self_select/plus_price_buy/member_preference）", example = "limited_time_sale")
		public String tag_type;

		@Schema(description = "标签活动价（分；非 null 时出现）", example = "100")
		public Long activity_price;

		@Schema(description = "生效开始时间（epoch 秒；非 null 时出现）")
		public Integer start_time;

		@Schema(description = "生效结束时间（epoch 秒；非 null 时出现）")
		public Integer end_time;

		@Schema(description = "货品 ID（非 null 时出现）", example = "6745")
		public Long item_id;
	}

	@Schema(name = "CompanysOperatorCartListActivityInfo")
	public static class CompanysOperatorCartListActivityInfoDoc {

		@Schema(description = "优惠类型：limited_time_sale / full_minus / full_discount", example = "limited_time_sale")
		public String type;

		@Schema(description = "活动 ID（限时特惠 seckill_id / 营销活动 marketing_id）", example = "88")
		public Long id;

		@Schema(description = "规则文案（限时特惠=promotion_tag；满减/满折=discount_desc.rule）", example = "限时优惠")
		public String rule;

		@Schema(description = "活动名称（marketing_name）", example = "周末秒杀")
		public String info;

		@Schema(description = "行优惠额（分，字符串）", example = "1000")
		public String discount_fee;
	}

	@Schema(name = "CompanysOperatorCartListLimitedTimeSaleAct")
	public static class CompanysOperatorCartListLimitedTimeSaleActDoc {

		@Schema(description = "限时特惠活动 ID（seckill_id）", example = "88")
		public Long activity_id;

		@Schema(description = "营销类型，固定 limited_time_sale", example = "limited_time_sale")
		public String marketing_type;

		@Schema(description = "活动名称（seckill activity_name）", example = "周末秒杀")
		public String marketing_name;

		@Schema(description = "活动总限额（分；seckill limit_total_money）")
		public Long limit_total_money;

		@Schema(description = "单笔最低购买额（分；seckill limit_money）")
		public Long limit_money;

		@Schema(description = "有效期（seckill validity_period）")
		public Integer validity_period;

		@Schema(description = "是否包邮（seckill is_free_shipping）", example = "false")
		public Boolean is_free_shipping;

		@Schema(description = "第三方扩展参数（seckill otherext JSON 解析为对象；空/非法为 null）")
		public Object third_params;

		@Schema(description = "促销标签，固定「限时优惠」", example = "限时优惠")
		public String promotion_tag;
	}
}