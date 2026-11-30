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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后详情 detail.orderItem（{@code AdminOrderDetailPayloadMaps.itemToMap} 65 基础键
 * + 5 跨境条件键（type=1）+ supplier_name，经 {@code AftersalesAdminDetailPhpParityApplier.normalizeOrderItem}：
 * 移除 add_service_info/coupon_discount_desc/member_discount_desc/type/up_share_points → 60 固定键 +
 * 5 条件键 + supplier_name = 61/66 键；9 个 id 键转字符串，fee_rate/weight 整数归一，
 * supplier_name 空对象归 ""）。无匹配订单商品时 orderItem 为 null。
 */
@Schema(name = "AftersalesDetailOrderItem", description = "订单商品行（60 固定键 + 5 跨境条件键 + supplier_name；无匹配为 null）")
public class AftersalesDetailOrderItemDoc {

	@Schema(description = "订单商品记录 id（字符串化）", example = "1")
	public String id;

	@Schema(description = "订单 id（字符串化）", example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串化）", example = "1")
	public String company_id;

	@Schema(description = "会员 id（字符串化）", example = "5")
	public String user_id;

	@Schema(description = "货品 id（字符串化）", example = "1")
	public String goods_id;

	@Schema(description = "商品 item id（字符串化）", example = "1")
	public String item_id;

	@Schema(description = "商品货号", nullable = true, example = "BN001")
	public String item_bn;

	@Schema(description = "货品货号", nullable = true, example = "GBN001")
	public String goods_bn;

	@Schema(description = "成本（分）", nullable = true, example = "0")
	public Integer cost_fee;

	@Schema(description = "佣金（分）", nullable = true, example = "0")
	public Integer commission_fee;

	@Schema(description = "门店 id（字符串化）", example = "0")
	public String shop_id;

	@Schema(description = "活动 id（字符串化）", example = "0")
	public String act_id;

	@Schema(description = "是否总仓", nullable = true, example = "false")
	public Boolean is_total_store;

	@Schema(description = "店铺 id（字符串化）", example = "0")
	public String distributor_id;

	@Schema(description = "商品名称", nullable = true, example = "示例商品")
	public String item_name;

	@Schema(description = "单位", nullable = true, example = "件")
	public String item_unit;

	@Schema(description = "商品图", nullable = true)
	public String pic;

	@Schema(description = "数量", nullable = true, example = "1")
	public Integer num;

	@Schema(description = "单价（分）", nullable = true, example = "100")
	public Integer price;

	@Schema(description = "成本价（分）", nullable = true, example = "0")
	public Integer cost_price;

	@Schema(description = "市场价（分）", nullable = true, example = "100")
	public Integer market_price;

	@Schema(description = "总金额（分）", nullable = true, example = "100")
	public Integer total_fee;

	@Schema(description = "返利", nullable = true, example = "0")
	public Integer rebate;

	@Schema(description = "返利合计", nullable = true, example = "0")
	public Integer total_rebate;

	@Schema(description = "运费模板 id", nullable = true, example = "0")
	public Integer templates_id;

	@Schema(description = "商品金额（分）", nullable = true, example = "100")
	public Integer item_fee;

	@Schema(description = "会员优惠（分）", nullable = true, example = "0")
	public Integer member_discount;

	@Schema(description = "券优惠（分）", nullable = true, example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠合计（分；库 0/null 时取会员+券优惠）", example = "0")
	public Integer discount_fee;

	@Schema(
			description = "优惠明细数组（discount_info JSON 解析；或 coupon/member_discount_desc 解析加 type）",
			example = "[]")
	public Object discount_info;

	@Schema(description = "订单商品类型", nullable = true, example = "normal")
	public String order_item_type;

	@Schema(description = "是否评价", nullable = true, example = "false")
	public Boolean is_rate;

	@Schema(description = "自动关闭售后时间（Unix 秒）", nullable = true, example = "0")
	public Integer auto_close_aftersales_time;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;

	@Schema(description = "物流公司", nullable = true)
	public String delivery_corp;

	@Schema(description = "物流单号", nullable = true)
	public String delivery_code;

	@Schema(description = "物流凭证图", nullable = true)
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "发货状态", nullable = true, example = "PENDING")
	public String delivery_status;

	@Schema(description = "售后状态（字符串）", nullable = true, example = "NO_APPLY")
	public String aftersales_status;

	@Schema(description = "已退金额（分）", nullable = true, example = "0")
	public Integer refunded_fee;

	@Schema(description = "币种", nullable = true, example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（整数值输出整数，否则小数）", nullable = true, example = "1")
	public Object fee_rate;

	@Schema(description = "币种符号", nullable = true, example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（汇率×总额四舍五入，分）", example = "100")
	public Integer cny_fee;

	@Schema(description = "商品积分", nullable = true, example = "0")
	public Integer item_point;

	@Schema(description = "积分", nullable = true, example = "0")
	public Integer point;

	@Schema(description = "规格描述", nullable = true)
	public String item_spec_desc;

	@Schema(description = "体积", nullable = true, example = "0")
	public Integer volume;

	@Schema(description = "重量（整数值输出整数，否则小数）", nullable = true, example = "0")
	public Object weight;

	@Schema(description = "积分金额", nullable = true, example = "0")
	public Integer point_fee;

	@Schema(description = "是否物流", nullable = true, example = "false")
	public Boolean is_logistics;

	@Schema(description = "分摊积分", nullable = true, example = "0")
	public Integer share_points;

	@Schema(description = "已发货数量", nullable = true, example = "0")
	public Integer delivery_item_num;

	@Schema(description = "已取消数量", nullable = true, example = "0")
	public Integer cancel_item_num;

	@Schema(description = "获得积分", nullable = true, example = "0")
	public Integer get_points;

	@Schema(description = "供应商 id（operator_id）", nullable = true, example = "0")
	public Integer supplier_id;

	@Schema(description = "是否处方", nullable = true, example = "0")
	public Integer is_prescription;

	@Schema(description = "是否开票", nullable = true, example = "0")
	public Integer is_invoice;

	// ── 跨境条件键（源 type=1 时输出；type 本身已被 PHP 对齐移除）──

	@Schema(description = "税率（条件键：跨境商品 type=1 时出现）", nullable = true)
	public String tax_rate;

	@Schema(description = "跨境税（分；条件键 type=1）", nullable = true, example = "0")
	public Integer cross_border_tax;

	@Schema(description = "原产国名（条件键 type=1）", nullable = true)
	public String origincountry_name;

	@Schema(description = "原产国国旗图（条件键 type=1）", nullable = true)
	public String origincountry_img_url;

	@Schema(description = "应税额（分；条件键 type=1）", nullable = true, example = "0")
	public Integer taxable_fee;

	@Schema(
			description = "供应商信息：{operator_id, supplier_name} 对象（查无时 supplier_name 为空串）；供应商≤0 时为空串",
			example = "{\"operator_id\":2,\"supplier_name\":\"示例供应商\"}")
	public Object supplier_name;
}