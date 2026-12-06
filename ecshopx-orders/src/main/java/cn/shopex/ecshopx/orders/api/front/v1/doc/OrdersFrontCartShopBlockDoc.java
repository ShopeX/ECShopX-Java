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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；购物车店铺块（valid_cart 元素）。
 * 基础恒 2 键（groupValidByShop：shop_id/list）。三分支富化：
 * distributor（默认）：enrichDistributorShopBlocks 命中店铺 +8 键（shop_name/address/mobile/lat/lng/hour/is_ziti/is_delivery）；
 * mergeDistributorPromotionTotalsIntoShopBlocks +11 键（item_fee/discount_fee/total_fee 字符串/cart_total_price/
 * cart_total_num/cart_total_count/used_activity/used_activity_ids/activity_grouping/gift_activity/plus_buy_activity，
 * computeTotals 仅统计 is_checked 真值行）；adjustGiftActivitiesForCart（check_gift_store 开启）改写 gift_activity。
 * pointsmall：applyPointsmallShopBlockTotals +15 键（is_ziti=false/is_delivery=true 缺省 + cart_total_price/item_fee/
 * cart_total_num/cart_total_count/discount_fee/total_fee/member_discount（分 Int）+ used_activity/used_activity_ids/
 * activity_grouping/gift_activity/plus_buy_activity 恒 [] + vipgrade_guide_title）。
 * 其他 shop_type（drug）：仅基础 2 键。
 */
@Schema(name = "OrdersFrontCartShopBlock", description = "店铺块（基础 shop_id/list；distributor +19 键；pointsmall +15 键；drug 仅 2 键）")
public class OrdersFrontCartShopBlockDoc {

	@Schema(description = "店铺 ID（Long；行 shop_id 分组键）", example = "9")
	public Long shop_id;

	@Schema(description = "该店有效购物车行数组（cart_id 降序）")
	public List<OrdersFrontCartLineDoc> list;

	@Schema(description = "店铺名（**distributor** 命中店铺；null → \"\"）", example = "示例门店")
	public String shop_name;

	@Schema(description = "店铺地址（**distributor**；null → \"\"）", example = "示例路1号")
	public String address;

	@Schema(description = "店铺电话（**distributor**；null → \"\"）", example = "13800000000")
	public String mobile;

	@Schema(description = "纬度（**distributor**；null → \"\"）", example = "31.23")
	public String lat;

	@Schema(description = "经度（**distributor**；null → \"\"）", example = "121.47")
	public String lng;

	@Schema(description = "营业时间（**distributor**；null → \"\"）", example = "09:00-21:00")
	public String hour;

	@Schema(description = "支持自提（distributor 店铺值；pointsmall 恒 false）", example = "true")
	public Boolean is_ziti;

	@Schema(description = "支持配送（distributor 店铺值；pointsmall 恒 true）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "勾选行商品总额（分；distributor Long=packageAware 主+子品合计；pointsmall Int=price*num）", example = "20000")
	public Object item_fee;

	@Schema(description = "勾选行优惠合计（分；distributor Long；pointsmall Int）", example = "2000")
	public Object discount_fee;

	@Schema(description = "勾选行应付合计（分；distributor **字符串**；pointsmall Int=max(0,item_fee-discount_fee)）", example = "18000")
	public Object total_fee;

	@Schema(description = "勾选行商品总额（分；同 item_fee）", example = "20000")
	public Object cart_total_price;

	@Schema(description = "勾选行数量合计", example = "2")
	public Object cart_total_num;

	@Schema(description = "勾选行数", example = "1")
	public Object cart_total_count;

	@Schema(description = "已生效满减/满折活动（{activity_id,activity_name} 数组；pointsmall 恒 []）")
	public List<OrdersFrontCartUsedActivityDoc> used_activity;

	@Schema(description = "已生效活动 ID 数组（pointsmall 恒 []）")
	public List<Long> used_activity_ids;

	@Schema(description = "活动分组（activity_grouping 元素；pointsmall 恒 []）")
	public List<OrdersFrontCartActivityGroupingDoc> activity_grouping;

	@Schema(description = "满赠活动数组（gift_activity 元素；pointsmall 恒 []；check_gift_store 开启时 gift_num/store clamp）")
	public List<OrdersFrontCartGiftActivityDoc> gift_activity;

	@Schema(description = "加价购活动数组（plus_buy_activity 元素；pointsmall 恒 []）")
	public List<OrdersFrontCartPlusBuyActivityDoc> plus_buy_activity;

	@Schema(description = "会员优惠合计（分 Int；**仅 pointsmall**，勾选行 member_discount 求和）", example = "0")
	public Integer member_discount;

	@Schema(description = "付费会员引导（**仅 pointsmall**；恒 1 键 guide_title_desc，未开通/无文案 \"\"）", example = "{\"guide_title_desc\":\"\"}")
	public OrdersFrontCartVipGuideDoc vipgrade_guide_title;

	@Schema(name = "OrdersFrontCartVipGuide", description = "pointsmall 店铺块 vipgrade_guide_title（恒 1 键）")
	public static class OrdersFrontCartVipGuideDoc {

		@Schema(description = "引导文案（vipgrade guide_title；未登录/无 \"\"）", example = "")
		public String guide_title_desc;
	}
}