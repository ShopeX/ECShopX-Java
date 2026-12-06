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
 * 仅 OpenAPI 文档；分销商购物车店铺块（allOf 复用 OrdersFrontCartShopBlock + PostProcessor 覆写说明）。
 * 证据：WxappH5DistributorCartListPostProcessor ——
 * ensureShopPhpShapeAndTotals 补 is_ziti/is_delivery/used_activity/used_activity_ids/activity_grouping/
 * gift_activity/plus_buy_activity/vipgrade_guide_title 缺省，并**重算** cart_total_price/item_fee/discount_fee/
 * member_discount（Long 分）/cart_total_num/cart_total_count（Int）/total_fee（**字符串**，勾选行 total_fee 求和，
 * 无行 total_fee 时 item_fee-discount_fee 下限 0）——覆盖 distributor 营销合计与 pointsmall Int 合计。
 * applyCrossBorderTaxBeforeSplit：type=1 行 total_fee += cross_border_taxation（Java 侧无写入方，恒加 0）。
 * applyPlusBuyAdjustmentsFen：plus_item（Map 或 List）每件 total_fee+=plus_price、item_fee+=price、
 * discount_fee+=price-plus_price，调整后三键均**字符串**。
 * applyActivityGroupingAdjustmentsFen：full_minus/full_discount 分组 discount_fee（或 activityInfo.discount_fee）
 * 回加 total_fee（字符串）。
 * 每店仅取首块（mergeShopResponse blocks.get(0)）。
 */
@Schema(name = "OrdersFrontDistributorCartShopBlock", allOf = {OrdersFrontCartShopBlockDoc.class},
		description = "分销商购物车店铺块（基础键同 OrdersFrontCartShopBlock；合计经 PostProcessor 重算：item_fee/discount_fee/member_discount Long 分、total_fee 字符串、加价购调整后三键字符串）")
public class OrdersFrontDistributorCartShopBlockDoc {

	@Schema(description = "勾选行商品总额（分 Long 重算；加价购调整后字符串）", example = "20000")
	public Object item_fee;

	@Schema(description = "勾选行优惠合计（分 Long 重算；加价购调整后字符串）", example = "2000")
	public Object discount_fee;

	@Schema(description = "应付合计（**分字符串**重算：勾选行 total_fee 求和（含跨境税/加价购/满减回调）；无行 total_fee 时 item_fee-discount_fee 下限 0）", example = "18000")
	public String total_fee;

	@Schema(description = "勾选行商品总额（分 Long；同 item_fee 重算值）", example = "20000")
	public Long cart_total_price;

	@Schema(description = "勾选行数量合计（Int 重算）", example = "2")
	public Integer cart_total_num;

	@Schema(description = "勾选行数（Int 重算）", example = "1")
	public Integer cart_total_count;

	@Schema(description = "会员优惠合计（分 Long 重算；所有 shop_type 均有）", example = "0")
	public Long member_discount;

	@Schema(description = "付费会员引导（缺省补 {guide_title_desc:\"\"}；pointsmall 有文案）", example = "{\"guide_title_desc\":\"\"}")
	public OrdersFrontCartShopBlockDoc.OrdersFrontCartVipGuideDoc vipgrade_guide_title;

	@Schema(description = "该店有效行数组（行结构同 OrdersFrontCartLine；type=1 行 total_fee 已加跨境税键值）")
	public List<OrdersFrontCartLineDoc> list;
}