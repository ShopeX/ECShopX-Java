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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导购购物车列表成功信封（salesperson front
 * SalespersonCartController.getCartdataList → SalespersonCartDataListService.buildCartdataList(isSubmit=false)）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", result)} —— **只有 data，无 code/msg**。
 *
 * <p>**data 两种形态**：
 * <ul>
 *   <li>购物车为空 / SKU 全部查无 → **只有 2 键** {@code {invalid_cart:[], valid_cart:[]}}（**无 is_check_store**）；</li>
 *   <li>正常 → **3 键** {@code valid_cart}（**按 shop_id 分组的店铺桶数组**）、{@code invalid_cart}（原始购物车行数组）、
 *       {@code is_check_store}（本链路恒 true）。</li>
 * </ul>
 *
 * <p>**店铺桶合计只统计 is_checked 为真且 num&gt;0 的行**；
 * {@code discount_fee}/{@code member_discount} 恒 0，
 * {@code used_activity}/{@code used_activity_ids}/{@code activity_grouping}/{@code gift_activity}/{@code plus_buy_activity}
 * 在本链路恒空数组（促销汇总覆盖只在结算链路发生）。
 *
 * <p>**副作用（GET 但有写）**：失效行批量 {@code is_checked=false}；
 * num ≤0 且仍有库存的行回写 num=1。
 */
@Schema(
		name = "SalespersonFrontCartListSuccessEnvelope",
		description = "导购购物车列表成功信封（**外层只有 data**；空车 2 键，正常 3 键含店铺桶）")
public class SalespersonFrontCartListSuccessEnvelopeDoc {

	@Schema(description = "购物车数据（空车 2 键；正常 3 键）")
	public SalespersonFrontCartListDataDoc data;

	@Schema(name = "SalespersonFrontCartListData", description = "购物车数据（valid_cart / invalid_cart / 条件 is_check_store）")
	public static class SalespersonFrontCartListDataDoc {

		@Schema(description = "有效商品**按店铺分组**的桶数组（空车/商品全失效 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "店铺桶数组（无有效行 → []）"),
				schema = @Schema(implementation = SalespersonFrontCartListShopDoc.class))
		public List<SalespersonFrontCartListShopDoc> valid_cart;

		@Schema(
				description = "失效购物车行（**未经 handle 富化的原始行**：10 键 + shop_type；"
						+ "命中失效判定的行会被批量回写 is_checked=false）")
		@ArraySchema(
				arraySchema = @Schema(description = "失效行（原始购物车行 + shop_type）"),
				schema = @Schema(implementation = SalespersonFrontCartListInvalidRowDoc.class))
		public List<SalespersonFrontCartListInvalidRowDoc> invalid_cart;

		@Schema(
				description = "**条件键（仅有有效行时出现）**：是否已校验库存（本链路恒 true；空车形态无此键）",
				example = "true")
		public Boolean is_check_store;
	}

	/** 店铺桶：24 键 + 条件 sales_promotion_id。 */
	@Schema(name = "SalespersonFrontCartListShop", description = "购物车店铺桶（24 键 + 条件 sales_promotion_id）")
	public static class SalespersonFrontCartListShopDoc {

		@Schema(description = "店铺 ID（分组键）", example = "12")
		public Long shop_id;

		@Schema(description = "店铺类型（本链路恒 distributor）", example = "distributor")
		public String shop_type;

		@Schema(description = "店铺名（查无 → 空串）", example = "示例店铺")
		public String shop_name;

		@Schema(description = "店铺地址（查无 → 空串）", example = "示例路 1 号")
		public String address;

		@Schema(description = "店铺电话（查无 → 空串）", example = "021-00000000")
		public String mobile;

		@Schema(description = "纬度（查无 → 空串）", example = "31.23")
		public String lat;

		@Schema(description = "经度（查无 → 空串）", example = "121.47")
		public String lng;

		@Schema(description = "营业时间（查无 → 空串）", example = "09:00-18:00")
		public String hour;

		@Schema(description = "是否支持自提（查无 → false）", example = "true")
		public Boolean is_ziti;

		@Schema(description = "是否支持配送（**查无 → true**）", example = "true")
		public Boolean is_delivery;

		@Schema(description = "商品金额合计（分；**只累计 is_checked 为真且 num>0 的行**）", example = "19800")
		public Long item_fee;

		@Schema(description = "购物车总价（分；= item_fee）", example = "19800")
		public Long cart_total_price;

		@Schema(description = "商品件数合计（同上过滤）", example = "2")
		public Long cart_total_num;

		@Schema(description = "购物车行数合计（同上过滤）", example = "1")
		public Long cart_total_count;

		@Schema(description = "优惠金额（**本链路恒 0**）", example = "0")
		public Long discount_fee;

		@Schema(description = "会员优惠（**本链路恒 0**）", example = "0")
		public Long member_discount;

		@Schema(description = "应付合计（分；= item_fee）", example = "19800")
		public Long total_fee;

		@Schema(description = "已用活动（**本链路恒 []**）", example = "[]")
		public List<Object> used_activity;

		@Schema(description = "已用活动 ID（**本链路恒 []**）", example = "[]")
		public List<Object> used_activity_ids;

		@Schema(description = "活动分组（**本链路恒 []**）", example = "[]")
		public List<Object> activity_grouping;

		@Schema(description = "会员等级引导文案（**本链路恒空串**）", example = "")
		public String vipgrade_guide_title;

		@Schema(description = "赠品活动（**本链路恒 []**）", example = "[]")
		public List<Object> gift_activity;

		@Schema(description = "加价购活动（**本链路恒 []**）", example = "[]")
		public List<Object> plus_buy_activity;

		@Schema(description = "该店铺下的有效购物车行")
		@ArraySchema(
				arraySchema = @Schema(description = "该店铺下的有效购物车行"),
				schema = @Schema(implementation = SalespersonFrontCartListLineDoc.class))
		public List<SalespersonFrontCartListLineDoc> list;

		@Schema(
				description = "**条件键（仅结算链路 GET /salesPromotion 且首个桶有商品时出现）**："
						+ "促销单 ID（按购物车 item_id 集合 MD5 幂等 upsert 后写入）",
				example = "5001")
		public Long sales_promotion_id;
	}

	/** 失效行：未经 handle 富化的原始购物车行（10 键）+ shop_type。 */
	@Schema(name = "SalespersonFrontCartListInvalidRow", description = "失效购物车行（11 键，无价格/商品富化字段）")
	public static class SalespersonFrontCartListInvalidRowDoc {

		@Schema(description = "购物车行 ID", example = "8002")
		public Long cart_id;

		@Schema(description = "导购员 ID", example = "301")
		public Long salesperson_id;

		@Schema(description = "商品 SKU ID", example = "1002")
		public Long item_id;

		@Schema(description = "组合商品明细", example = "")
		public String package_items;

		@Schema(description = "数量", example = "1")
		public Long num;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否选中（**失效判定后会被回写为 false**）", example = "false")
		public Boolean is_checked;

		@Schema(description = "店铺 ID", example = "12")
		public Long distributor_id;

		@Schema(description = "特殊类型（空 → normal）", example = "normal")
		public String special_type;

		@Schema(description = "店铺 ID（= distributor_id，null → 0）", example = "12")
		public Long shop_id;

		@Schema(description = "店铺类型（缺省 distributor）", example = "distributor")
		public String shop_type;
	}
}