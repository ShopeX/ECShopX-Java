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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；购物车结算订单行（items 元素）。
 * 证据链：OrderCreateFormatDataPortImpl.buildOrderLineSkeleton:949-998 + applyLineAmounts:1001-1008
 * + applyCheckoutCartPromotionMerge:590-696（activity_price/member_price/member_discount/discount_info）
 * + ShopadminNormalOrderTempInfoEnrichmentService.mergeSkuFieldsOntoLine:261-340 / enrichItemLines:343-397 / applyPhpResponseTypes:400-443
 * + NormalOrderPointDeductionApplyService（share_points/point_fee/point/total_fee）+ NormalOrderMarkdownApplyService（discount_fee/total_fee/discount_info）
 * + OrderDirectedCrowdDiscountPortImpl（coupon_discount/discount_fee/total_fee/discount_info）。
 * 金额单位分；phpTypes 将 item_id/goods_id/company_id/num/sale_price/commission_fee/default_item_id/market_price/cost_price/is_medicine/is_prescription/templates_id/item_category 转字符串。
 */
@Schema(name = "OrdersCheckoutItemRow")
public class OrdersCheckoutItemRowDoc {

	@Schema(description = "商品 ID（String）", example = "1")
	public String item_id;

	@Schema(description = "数量（String）", example = "1")
	public String num;

	@Schema(description = "公司 ID（String）", example = "1")
	public String company_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "店铺 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "门店 ID（恒 0）", example = "0")
	public Long shop_id;

	@Schema(description = "单价（分）", example = "9900")
	public Integer price;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "货品 ID（String；缺省 item_id）", example = "1")
	public String goods_id;

	@Schema(description = "商品编号", example = "BN001")
	public String item_bn;

	@Schema(description = "货品编号", example = "GBN001")
	public String goods_bn;

	@Schema(description = "单位", example = "个")
	public String item_unit;

	@Schema(description = "运费模板 ID（String；条件键，cart/sku 有值时）", example = "1")
	public String templates_id;

	@Schema(description = "重量（int；缺省 0）", example = "0")
	public Integer weight;

	@Schema(description = "体积（int；缺省 0）", example = "0")
	public Integer volume;

	@Schema(description = "图片 URL（规格图解析）", example = "https://example.com/item.jpg")
	public String pic;

	@Schema(description = "成本价（分；String）", example = "5000")
	public String cost_price;

	@Schema(description = "市场价（分；String；缺省 price）", example = "9900")
	public String market_price;

	@Schema(description = "是否总库存（Boolean；条件键，在线库存规则关闭时）", example = "true")
	public Boolean is_total_store;

	@Schema(description = "活动 ID（缺省 0）", example = "0")
	public Long activity_id;

	@Schema(description = "活动类型（normal/package/limited_time_sale 等）", example = "normal")
	public String activity_type;

	@Schema(description = "行优惠明细数组（活动 info 透传 + mark_down/coupon/专属优惠条目；元素键 type/id/info/rule/discount_fee 等，来源购物车 activity_info）")
	public List<Object> discount_info;

	@Schema(description = "行应付总额（分；购物车 total_fee 优先，否则 price*num-discount；积分/改价/专属优惠后调整）", example = "9900")
	public Long total_fee;

	@Schema(description = "行原价总额（分；price*num）", example = "9900")
	public Integer item_fee;

	@Schema(description = "行优惠总额（分；购物车 discount_fee + 改价 + 专属优惠累加）", example = "0")
	public Integer discount_fee;

	@Schema(description = "行类型（normal/package）", example = "normal")
	public String order_item_type;

	@Schema(description = "活动 ID（条件键；package 行）", example = "1")
	public Long act_id;

	@Schema(description = "订单 ID（String；enrichItemLines 写入）", example = "202311010001")
	public String order_id;

	@Schema(description = "汇率（订单 fee_rate 透传）", example = "1.0")
	public Object fee_rate;

	@Schema(description = "币种（订单 fee_type 透传）", example = "CNY")
	public Object fee_type;

	@Schema(description = "货币符号（订单 fee_symbol 透传）", example = "￥")
	public Object fee_symbol;

	@Schema(description = "会员手机号（订单 mobile 透传）", example = "13800000000")
	public String mobile;

	@Schema(description = "售价（分；String；缺省 price）", example = "9900")
	public String sale_price;

	@Schema(description = "佣金（String；缺省 \"0\"）", example = "0")
	public String commission_fee;

	@Schema(description = "返利（缺省 0）", example = "0")
	public Integer rebate;

	@Schema(description = "总返利（缺省 0）", example = "0")
	public Integer total_rebate;

	@Schema(description = "成本总额（分；cost_price*num）", example = "5000")
	public Integer cost_fee;

	@Schema(description = "行积分（缺省 0；pointsmall 分支不适用本端点）", example = "0")
	public Integer item_point;

	@Schema(description = "行积分（缺省 0；积分抵扣后 String）", example = "0")
	public Object point;

	@Schema(description = "是否物流（缺省 false）", example = "false")
	public Boolean is_logistics;

	@Schema(description = "规格描述", example = "")
	public String item_spec_desc;

	@Schema(description = "默认商品 ID（String；缺省 item_id）", example = "1")
	public String default_item_id;

	@Schema(description = "类型（缺省 \"0\"）", example = "0")
	public String type;

	@Schema(description = "跨境税率（缺省空串）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "税策略 ID（缺省 \"0\"）", example = "0")
	public String taxstrategy_id;

	@Schema(description = "计税数量（缺省 \"0\"）", example = "0")
	public String taxation_num;

	@Schema(description = "原产国 ID（缺省 \"0\"）", example = "0")
	public String origincountry_id;

	@Schema(description = "是否分润（\"0\"/\"1\"；布尔归一）", example = "0")
	public String is_profit;

	@Schema(description = "是否疫情商品（String；缺省 \"0\"）", example = "0")
	public String is_epidemic;

	@Schema(description = "供应商 ID（String；缺省 \"0\"）", example = "0")
	public String supplier_id;

	@Schema(description = "售后截止（缺省 0）", example = "0")
	public Integer aftersales_end_date;

	@Schema(description = "税率（String；缺省 \"0\"）", example = "0")
	public String tax_rate;

	@Schema(description = "是否药品（String；缺省 \"0\"）", example = "0")
	public String is_medicine;

	@Schema(description = "是否处方药（String；缺省 \"0\"）", example = "0")
	public String is_prescription;

	@Schema(description = "活动价（分；条件键，购物车 activity_price 非空时）", example = "9900")
	public Integer activity_price;

	@Schema(description = "会员价（分；条件键，购物车 member_price 非空时）", example = "9900")
	public Integer member_price;

	@Schema(description = "会员优惠（分；条件键，购物车 member_discount 非空时）", example = "0")
	public Integer member_discount;

	@Schema(description = "分摊积分（String；条件键，积分抵扣时）", example = "100")
	public String share_points;

	@Schema(description = "积分抵扣金额（分；条件键，积分抵扣时）", example = "100")
	public Integer point_fee;

	@Schema(description = "专属优惠金额（分；条件键，定向人群折扣时）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "商品类目（String；条件键，sku 有值时）", example = "1")
	public String item_category;
}