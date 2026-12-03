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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；订单详情商品行（**PHP parity 终态 78 键上限**）。
 * 证据：itemToMap:38-125（70 键含 5 跨境条件键）+ buildOrderBundle:163-189 追加
 * （item_holder/supplier_name/after_sales_fee/remain_fee/remain_point/refundable_amount/delivery_item_num 归一/delivery_corp_name 条件）
 * + SKU applier（item_spec 条件/item_spec_desc 覆写）+ catalog applier（sale_price 条件/item_holder/supplier_name 覆写）
 * = 79 键（与 OrdersFapiaolistItem 同源已验证）；
 * **checkaftersales=true** → AdminOrderDetailAftersalesApplier.apply:34-87 追加 3 键
 * （left_aftersales_num/left_refund_only_num/show_aftersales）并覆写 after_sales_fee（无退款 0 / 有退款 {refund_fee,refund_point}）、
 * remain_fee（total_fee−已退）、remain_point（point_fee−已退积分）；
 * **parity normalizeItems:398-433** 移除 5 键（add_service_info/coupon_discount_desc/member_discount_desc/type/up_share_points）、
 * 9 个 ID 键字符串化（null→"0"）、fee_rate/weight 整数值归一 int、追加 medicine_symptom []（缺省时）、
 * delivery_item_num=0 且非 DONE → null。79 − 5 + 3 + 1 = 78。
 * supplier 会话（operator_type=supplier）：items 仅保留 supplier_id 匹配行（AdminSupplierOrderDetailItemsOverlayService:64-77）。
 */
@Schema(name = "OrdersOrderDetailItem", description = "订单商品行（parity 终态 78 键上限；跨境/规格/目录键条件出现）")
public class OrdersOrderDetailItemDoc {

	@Schema(description = "订单商品行 ID（**parity 字符串化**）", example = "1")
	public String id;

	@Schema(description = "订单号（**字符串化**）", example = "202311010001")
	public String order_id;

	@Schema(description = "公司 ID（**字符串化**）", example = "1")
	public String company_id;

	@Schema(description = "用户 ID（**字符串化**）", example = "1")
	public String user_id;

	@Schema(description = "产品 ID（**字符串化**）", example = "1")
	public String goods_id;

	@Schema(description = "商品 ID（**字符串化**）", example = "1")
	public String item_id;

	@Schema(description = "商品编码（可 null）", example = "BN001")
	public String item_bn;

	@Schema(description = "商品 SPU 编码（可 null）", example = "SPU001")
	public String goods_bn;

	@Schema(description = "商品成本价（分）", example = "0")
	public Integer cost_fee;

	@Schema(description = "佣金（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "门店 ID（**字符串化**）", example = "0")
	public String shop_id;

	@Schema(description = "营销活动 ID（**字符串化**）", example = "0")
	public String act_id;

	@Schema(description = "是否总部库存（可 null）", example = "true")
	public Boolean is_total_store;

	@Schema(description = "分销商 ID（**字符串化**）", example = "0")
	public String distributor_id;

	@Schema(description = "商品名称（可 null）", example = "示例商品")
	public String item_name;

	@Schema(description = "计量单位（可 null）", example = "个")
	public String item_unit;

	@Schema(description = "商品图片（可 null）", example = "")
	public String pic;

	@Schema(description = "购买数量", example = "2")
	public Integer num;

	@Schema(description = "单价（分）", example = "50")
	public Integer price;

	@Schema(description = "成本价（分）", example = "0")
	public Integer cost_price;

	@Schema(description = "原价（分）", example = "0")
	public Integer market_price;

	@Schema(description = "行总金额（分）", example = "100")
	public Integer total_fee;

	@Schema(description = "单个分销金额（分）", example = "0")
	public Integer rebate;

	@Schema(description = "总分销金额（分）", example = "0")
	public Integer total_rebate;

	@Schema(description = "运费模板 ID", example = "0")
	public Integer templates_id;

	@Schema(description = "商品总金额（分）", example = "100")
	public Integer item_fee;

	@Schema(description = "会员折扣金额（分）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券抵扣金额（分）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "行优惠金额（分；0 归一 member+coupon）", example = "0")
	public Integer discount_fee;

	@Schema(description = "行优惠详情数组（存储 JSON 透传；证实键 type/info/rule/discount_fee；无 → []）", example = "[]")
	public List<Map<String, Object>> discount_info;

	@Schema(description = "商品类型：normal 正常 / gift 赠品 / plus_buy 加价购", example = "normal")
	public String order_item_type;

	@Schema(description = "是否评价（可 null）", example = "false")
	public Boolean is_rate;

	@Schema(description = "自动关闭售后时间（Unix 秒；可 null）", example = "0")
	public Integer auto_close_aftersales_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "快递公司编码（可 null）", example = "SF")
	public String delivery_corp;

	@Schema(description = "快递单号（可 null）", example = "SF1234567890")
	public String delivery_code;

	@Schema(description = "发货凭证（可 null）", example = "")
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒；可 null）", example = "1700000000")
	public Integer delivery_time;

	@Schema(description = "发货状态：DONE/PENDING", example = "PENDING")
	public String delivery_status;

	@Schema(description = "售后状态：WAIT_SELLER_AGREE/WAIT_BUYER_RETURN_GOODS/WAIT_SELLER_CONFIRM_GOODS/SELLER_REFUSE_BUYER/SELLER_SEND_GOODS/REFUND_SUCCESS/REFUND_CLOSED/CLOSED（可 null）", example = "")
	public String aftersales_status;

	@Schema(description = "退款金额（分）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "货币类型", example = "CNY")
	public String fee_type;

	@Schema(description = "货币汇率（parity 整数值归一 int）", example = "1")
	public Float fee_rate;

	@Schema(description = "货币符号", example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（分；round(fee_rate×total_fee)）", example = "100")
	public Integer cny_fee;

	@Schema(description = "商品积分", example = "0")
	public Integer item_point;

	@Schema(description = "商品总积分", example = "0")
	public Integer point;

	@Schema(description = "规格描述（存储值；有真实 SKU 规格时覆写为 spec_name:spec_value_name 逗号拼接）", example = "颜色:红")
	public String item_spec_desc;

	@Schema(description = "体积", example = "0")
	public Integer volume;

	@Schema(description = "重量（parity 整数值归一 int）", example = "0")
	public Float weight;

	@Schema(description = "商品税率（条件键：跨境商品〔原 type=1；type 键已被 parity 移除〕；可 null）", example = "0.13")
	public String tax_rate;

	@Schema(description = "跨境税费（条件键：跨境商品）", example = "0")
	public Integer cross_border_tax;

	@Schema(description = "产地国名称（条件键：跨境商品；可 null）", example = "")
	public String origincountry_name;

	@Schema(description = "产地国国旗（条件键：跨境商品；可 null）", example = "")
	public String origincountry_img_url;

	@Schema(description = "计税总价（分；条件键：跨境商品）", example = "0")
	public Integer taxable_fee;

	@Schema(description = "积分抵扣分摊金额（分）", example = "0")
	public Integer point_fee;

	@Schema(description = "门店缺货总部快递发货", example = "false")
	public Boolean is_logistics;

	@Schema(description = "积分抵扣分摊积分值", example = "0")
	public Integer share_points;

	@Schema(description = "已发货数量（bundle 归一 min(值,num)；**parity：0 且非 DONE → null**）", example = "0")
	public Integer delivery_item_num;

	@Schema(description = "取消数量（可 null）", example = "0")
	public Integer cancel_item_num;

	@Schema(description = "商品获取积分", example = "0")
	public Integer get_points;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;

	@Schema(description = "是否处方药：0 否 / 1 是", example = "0")
	public Integer is_prescription;

	@Schema(description = "开票状态：0 否 / 1 已开票 / 2 开票中 / 3 红冲", example = "0")
	public Integer is_invoice;

	@Schema(description = "商品归属：self 自营 / supplier 供应商 / distributor 分销（catalog applier 按商品目录覆写）", example = "self")
	public String item_holder;

	@Schema(description = "供应商名称（item_holder=supplier 且查得名称时非空，否则空串）", example = "")
	public String supplier_name;

	@Schema(
			description = "售后金额（**双形态**：无已申请退款 → 0；有 → {refund_fee:已退金额分, refund_point:已退积分}，"
					+ "AftersalesApplier.applyRefundAmount:69-87）",
			example = "0")
	public Object after_sales_fee;

	@Schema(description = "剩余金额（分；无退款 = total_fee；有 = total_fee − 已退 refund_fee）", example = "100")
	public Integer remain_fee;

	@Schema(description = "剩余积分（无退款 = point_fee；有 = point_fee − 已退 refund_point）", example = "0")
	public Integer remain_point;

	@Schema(description = "可退金额（分；total_fee − refunded_fee）", example = "100")
	public Integer refundable_amount;

	@Schema(description = "快递公司名称（条件键：行 delivery_corp 非空时 = 编码值）", example = "SF")
	public String delivery_corp_name;

	@Schema(description = "真实 SKU 规格数组（条件键：商品有 item_spec 关联；元素 8 键，见 OrdersFapiaolistItemSpec）")
	public List<OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistItemSpecDoc> item_spec;

	@Schema(description = "目录销售价（条件键：商品目录存在且 price 非 null；**字符串**）", example = "50")
	public String sale_price;

	@Schema(description = "剩余可申请售后数量（checkaftersales=true 追加；quota.leftAftersalesNum）", example = "2")
	public Integer left_aftersales_num;

	@Schema(description = "剩余仅退款数量（checkaftersales=true 追加；quota.leftRefundOnlyNum）", example = "0")
	public Integer left_refund_only_num;

	@Schema(description = "是否展示售后入口（checkaftersales=true 追加；已申请数 > 取消数 → 1，否则 0）", example = "0")
	public Integer show_aftersales;

	@Schema(description = "药品症状（parity 缺省追加 []；存储有值时透传）", example = "[]")
	public List<Object> medicine_symptom;
}
