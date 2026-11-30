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
 * 仅 OpenAPI 文档；购物车 shop 桶。基础 22 键来自
 * {@code SalespersonDistributorCartFormatAndTotalService.buildAggregatedShopCarts}；
 * 汇总 9 键被 {@code mergePromotionTotals} 用 POS 促销 totals 覆盖
 * （{@code WxappH5DistributorCartPromotionService.computeTotals} + 限时特惠聚合）；
 * gift_activity / plus_buy_activity / member_discount / vipgrade_guide_title 不参与覆盖，保持初始值。
 * 券预览（{@code OperatorCartPosCouponService}，deduct&gt;0 时）追加 coupon_discount_fee / coupon_info
 * 并累加 discount_fee、扣减 total_fee（全部桶）；积分预览
 * （{@code OperatorCartPointPreviewFacadeImpl} → {@code NormalOrderCheckoutPointDeductService}，
 * 仅第一个桶、userId&gt;0 且桶 total_fee&gt;0）按 15 键白名单合并积分字段。
 */
@Schema(name = "CompanysOperatorCartListShop", description = "购物车 shop 桶（店铺维度聚合 + 促销/券/积分预览汇总）")
public class CompanysOperatorCartListShopDoc {

	@Schema(description = "店铺 ID（行 shop_id 分桶键；0=平台池/总部）", example = "129")
	public Long shop_id;

	@Schema(description = "店铺类型键，本接口固定 distributor", example = "distributor")
	public String shop_type;

	@Schema(description = "店铺名称（distributors.name；无店铺记录时空串）", example = "示例门店")
	public String shop_name;

	@Schema(description = "店铺地址（distributors.address；缺省空串）")
	public String address;

	@Schema(description = "店铺电话（distributors.mobile；缺省空串）")
	public String mobile;

	@Schema(description = "纬度（distributors.lat；缺省空串）")
	public String lat;

	@Schema(description = "经度（distributors.lng；缺省空串）")
	public String lng;

	@Schema(description = "营业时间（distributors.hour；缺省空串）")
	public String hour;

	@Schema(description = "是否支持自提（distributors.is_ziti；无店铺记录时 false）", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否支持配送（distributors.is_delivery；无店铺记录时 true）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "勾选行商品总额（分；Σ price×num，POS 促销覆盖后同 cart_total_price）", example = "19900")
	public Long item_fee;

	@Schema(description = "购物车总价（分；=item_fee，促销覆盖后同口径）", example = "19900")
	public Long cart_total_price;

	@Schema(description = "勾选行件数合计（促销覆盖后为 int）", example = "1")
	public Long cart_total_num;

	@Schema(description = "勾选行数（促销覆盖后为 int）", example = "1")
	public Long cart_total_count;

	@Schema(
			description =
					"优惠总额（分）：初始 0，POS 促销覆盖为勾选行 discount_fee 合计；券预览 deduct>0 时再累加券优惠",
			example = "1000")
	public Long discount_fee;

	@Schema(description = "会员优惠（分），本接口恒 0（不参与促销覆盖）", example = "0")
	public Long member_discount;

	@Schema(
			description =
					"应付总额（分）：初始 =item_fee；促销覆盖为 item_fee−discount_fee（≥0）；"
							+ "券预览再减券优惠；积分预览 point_fee>0 时再减积分抵扣（仅第一个桶）",
			example = "18900")
	public Long total_fee;

	@Schema(description = "已用活动列表（优惠额>0 的满减/满折/限时特惠；元素见 CompanysOperatorCartListUsedActivity）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListUsedActivityDoc.class))
	public List<Object> used_activity;

	@Schema(description = "已用活动 ID 列表（与 used_activity 对应）")
	@ArraySchema(schema = @Schema(type = "integer", format = "int64"))
	public List<Object> used_activity_ids;

	@Schema(description = "活动分组明细（元素见 CompanysOperatorCartListActivityGrouping）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListActivityGroupingDoc.class))
	public List<Object> activity_grouping;

	@Schema(description = "VIP 等级引导标题，本接口恒空串（不参与促销覆盖）", example = "")
	public String vipgrade_guide_title;

	@Schema(description = "满赠活动列表，本接口恒 []（POS 促销范围仅满减/满折/限时特惠，不覆盖本键）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> gift_activity;

	@Schema(description = "加价购活动列表，本接口恒 []（同上，不覆盖本键）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> plus_buy_activity;

	@Schema(description = "桶内有效购物车行列表（元素见 CompanysOperatorCartListRow）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListRowDoc.class))
	public List<Object> list;

	// ── 券预览（OperatorCartPosCouponService，deduct>0 时写入；全部桶） ──

	@Schema(description = "券优惠金额（分；仅券预览 deduct>0 时出现）", example = "500")
	public Long coupon_discount_fee;

	@Schema(description = "券信息（仅券预览 deduct>0 时出现；元素键同 discount_info，见 CompanysOperatorCartListCouponInfo）")
	public CompanysOperatorCartListCouponInfoDoc coupon_info;

	// ── 积分预览（仅第一个桶；userId>0 且桶 total_fee>0） ──

	@Schema(description = "会员积分余额（字符串；point_member.point，无记录 \"0\"；守卫通过即写入，含 point_use=0）", example = "20000")
	public String user_point;

	@Schema(description = "本单最大可抵扣积分（规则关闭时 0；升值活动时为 long）", example = "15120")
	public Long max_point;

	@Schema(description = "本单积分使用上限（规则关闭时 0）", example = "15120")
	public Long limit_point;

	@Schema(description = "自提口径最大可抵扣积分（规则关闭时 0；升值活动时 =max_point）", example = "15120")
	public Long max_point_ziti;

	@Schema(description = "是否开启积分抵扣（isOpenMemberPoint && isOpenDeductPoint，Redis 开关）", example = "true")
	public Boolean is_open_deduct_point;

	@Schema(description = "积分抵扣规则（见 CompanysOperatorCartListDeductPointRule；关闭时 {0,0,false}）")
	public CompanysOperatorCartListDeductPointRuleDoc deduct_point_rule;

	@Schema(description = "升值活动最大可用赠送积分（仅积分升值活动 upvaluation>1 时出现）")
	public Long max_uppoint;

	@Schema(description = "积分升值活动快照（仅升值活动时出现；见 CompanysOperatorCartListPointUpvaluation）")
	public CompanysOperatorCartListPointUpvaluationDoc pointupvaluation;

	@Schema(description = "请求使用积分数（仅 point_use>0 时出现）", example = "1000")
	public Integer point_use;

	@Schema(description = "积分抵扣金额（分；仅 point_use>0 且执行抵扣时出现）", example = "100")
	public Long point_fee;

	@Schema(description = "商品部分积分抵扣金额（分；仅 point_use>0 且非升值活动；本接口运费恒 0，=point_fee）", example = "100")
	public Long point_fee_item;

	@Schema(description = "实际使用积分（仅 point_use>0；非升值活动为字符串，升值活动为数值）", example = "1000")
	public Object real_use_point;

	@Schema(description = "自提口径实际使用积分（字符串；仅 point_use>0 且非升值活动）", example = "1000")
	public String real_use_point_ziti;

	@Schema(description = "实际使用积分回显（仅 point_use>0；=real_use_point，类型随之）", example = "1000")
	public Object point;

	@Schema(description = "积分抵扣前应付总额快照（分；仅 point_use>0）", example = "15120")
	public Long before_point_deduction_total_fee;

	@Schema(name = "CompanysOperatorCartListUsedActivity")
	public static class CompanysOperatorCartListUsedActivityDoc {

		@Schema(description = "活动 ID（营销活动 marketing_id 或限时特惠 seckill_id）", example = "88")
		public Long activity_id;

		@Schema(description = "活动名称", example = "周末秒杀")
		public String activity_name;
	}

	@Schema(name = "CompanysOperatorCartListActivityGrouping")
	public static class CompanysOperatorCartListActivityGroupingDoc {

		@Schema(description = "活动 ID", example = "88")
		public Long activity_id;

		@Schema(description = "活动名称", example = "周末秒杀")
		public String activity_name;

		@Schema(description = "活动标签（promotion_tag；限时特惠缺省「限时优惠」）", example = "限时优惠")
		public String activity_tag;

		@Schema(
				description =
						"条件规则文案（仅满减/满折等营销活动分组携带，如「满100元减10元」；限时特惠分组无本键）")
		public String condition_rules;

		@Schema(description = "活动类型（full_minus / full_discount / limited_time_sale 等）", example = "limited_time_sale")
		public String activity_type;

		@Schema(description = "命中行 cart_id 列表（限时特惠为全部命中行；满减/满折为勾选行）")
		@ArraySchema(schema = @Schema(type = "integer", format = "int64"))
		public List<Object> cart_ids;

		@Schema(description = "该活动优惠额（分，字符串；限时特惠仅累计勾选行）", example = "1000")
		public String discount_fee;
	}

	@Schema(
			name = "CompanysOperatorCartListCouponInfo",
			description =
					"券信息对象（coupon_info 与行级 discount_info 元素同构；"
							+ "NormalOrderCheckoutCouponFacade.buildCouponDiscountInfoEntry，7 键均为字符串）")
	public static class CompanysOperatorCartListCouponInfoDoc {

		@Schema(description = "券卡 ID（card_id 字符串）", example = "501")
		public String id;

		@Schema(description = "券码（请求 coupon_discount trim 后优先，否则卡 code）", example = "CPN888")
		public String coupon_code;

		@Schema(description = "券标题（卡 title）", example = "满100减5代金券")
		public String info;

		@Schema(description = "大麦卡码（卡 dm_card_code；缺省空串）")
		public String dm_card_code;

		@Schema(description = "券类型：coupon_discount 折扣券 / cash_discount 代金券", example = "cash_discount")
		public String type;

		@Schema(description = "规则文案（「代金券满N元减M元」/「折扣券满N元减X%优惠」，元为整除）", example = "代金券满100元减5元")
		public String rule;

		@Schema(description = "优惠金额（分，字符串；coupon_info 为桶合计，discount_info 为行分摊）", example = "500")
		public String discount_fee;
	}

	@Schema(name = "CompanysOperatorCartListDeductPointRule")
	public static class CompanysOperatorCartListDeductPointRuleDoc {

		@Schema(
				description =
						"抵扣比例上限（默认 int 100；Redis 规则 JSON 可覆盖为任意类型；关闭时 int 0）",
				example = "100")
		public Object deduct_proportion_limit;

		@Schema(description = "每积分抵扣金额（默认 int 0；Redis 规则可覆盖；关闭时 int 0）", example = "0")
		public Object deduct_point;

		@Schema(description = "是否全额抵扣（应付>0 且等于最大可抵金额；关闭时 false）", example = "false")
		public Boolean full_amount;
	}

	@Schema(name = "CompanysOperatorCartListPointUpvaluation")
	public static class CompanysOperatorCartListPointUpvaluationDoc {

		@Schema(description = "升值倍数（>1 的活动才生效）", example = "2")
		public Integer upvaluation;

		@Schema(description = "今日已用赠送积分", example = "0")
		public Long uppoints;

		@Schema(description = "每日赠送积分上限（字符串）", example = "1000")
		public String max_up_point;
	}
}