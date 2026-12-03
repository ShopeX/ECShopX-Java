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
 * 仅 OpenAPI 文档；自提核销信息 items 元素（**非 parity 原始行**，AdminOrderWriteoffService.getOrderWriteoffInfo:193-217 →
 * AdminNormalOrderDetailService.buildOrderBundle(checkaftersales=false):155-190）。
 * **不经 AdminOrderDetailPhpParityApplier**（区别于订单详情 OrdersOrderDetailItem 78 键）：
 * 保留 add_service_info/coupon_discount_desc/member_discount_desc/type/up_share_points 5 键；ID/fee_rate/weight 原样类型；
 * 无 aftersales 3 键（left_aftersales_num/left_refund_only_num/show_aftersales）、无 medicine_symptom；
 * after_sales_fee 恒 0、remain_fee=total_fee、remain_point=point_fee、refundable_amount=total_fee−refunded_fee。
 * itemToMap 65 基础键 + 5 跨境条件键（type=1）+ buildOrderBundle 追加 6 键（item_holder/supplier_name/after_sales_fee/
 * remain_fee/remain_point/refundable_amount）+ delivery_corp_name/item_spec/sale_price 3 条件键 = **79 键上限**。
 * delivery_item_num 归一：DONE 且原值 null/0 → num；min(原值>0?原值:0, num)。
 * SKU applier（item_spec 命中覆写 item_spec_desc）；catalog applier（sale_price 条件 + item_holder/supplier_name 覆写）。
 * 类型证据 NormalOrdersItems 域。
 */
@Schema(name = "OrdersWriteoffInfoItem", description = "自提核销商品行（非 parity 原始行，79 键上限）")
public class OrdersWriteoffInfoItemDoc {

	@Schema(description = "订单商品行 ID（Long 原样，无 parity 字符串化）", example = "1")
	public Long id;

	@Schema(description = "订单号（Long 原样）", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "产品 ID", example = "1")
	public Long goods_id;

	@Schema(description = "商品 ID", example = "1")
	public Long item_id;

	@Schema(description = "商品货号（可 null）", example = "BN001")
	public String item_bn;

	@Schema(description = "产品货号（可 null）", example = "")
	public String goods_bn;

	@Schema(description = "成本金额（分；缺省 0）", example = "0")
	public Integer cost_fee;

	@Schema(description = "佣金（分；缺省 0）", example = "0")
	public Integer commission_fee;

	@Schema(description = "门店 ID（可 null）", example = "0")
	public Long shop_id;

	@Schema(description = "活动 ID（可 null；无 parity 0→null 处理）", example = "null")
	public Long act_id;

	@Schema(description = "是否总库存（缺省 true）", example = "true")
	public Boolean is_total_store;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "商品名（可 null）", example = "示例商品")
	public String item_name;

	@Schema(description = "计量单位（可 null）", example = "件")
	public String item_unit;

	@Schema(description = "商品图（可 null）", example = "")
	public String pic;

	@Schema(description = "数量（可 null）", example = "1")
	public Integer num;

	@Schema(description = "单价（分；可 null）", example = "9900")
	public Integer price;

	@Schema(description = "成本单价（分；缺省 0）", example = "0")
	public Integer cost_price;

	@Schema(description = "原价（分；缺省 0）", example = "9900")
	public Integer market_price;

	@Schema(description = "行总额（分；可 null）", example = "9900")
	public Integer total_fee;

	@Schema(description = "推广标记（缺省 0）", example = "0")
	public Integer rebate;

	@Schema(description = "佣金合计（分；缺省 0）", example = "0")
	public Integer total_rebate;

	@Schema(description = "运费模板 ID（缺省 0）", example = "0")
	public Integer templates_id;

	@Schema(description = "商品金额（分；缺省 0）", example = "9900")
	public Integer item_fee;

	@Schema(description = "会员优惠（分；缺省 0）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券优惠（分；缺省 0）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠合计（分；存储 0 时回退 member_discount+coupon_discount）", example = "0")
	public Integer discount_fee;

	@Schema(description = "优惠明细数组（discount_info JSON 解析；空则 coupon/member_discount_desc JSON 各补 type 键；均无 []）", example = "[]")
	public List<Map<String, Object>> discount_info;

	@Schema(description = "附加服务信息（存储原样可 null；**详情 parity 会移除，本端点保留**）", example = "null")
	public String add_service_info;

	@Schema(description = "订单商品类型（缺省 normal）", example = "normal")
	public String order_item_type;

	@Schema(description = "优惠券优惠描述 JSON 字符串（**详情 parity 移除，本端点保留**；缺省空串）", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员优惠描述 JSON 字符串（**详情 parity 移除，本端点保留**；缺省空串）", example = "")
	public String member_discount_desc;

	@Schema(description = "是否已评价（缺省 false）", example = "false")
	public Boolean is_rate;

	@Schema(description = "自动关闭售后时间（Unix 秒；可 null）", example = "null")
	public Integer auto_close_aftersales_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "物流公司编码（可 null）", example = "null")
	public String delivery_corp;

	@Schema(description = "物流单号（可 null）", example = "null")
	public String delivery_code;

	@Schema(description = "发货凭证图（可 null）", example = "null")
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒；可 null）", example = "null")
	public Integer delivery_time;

	@Schema(description = "发货状态（缺省 PENDING）", example = "PENDING")
	public String delivery_status;

	@Schema(description = "售后状态（可 null）", example = "null")
	public String aftersales_status;

	@Schema(description = "已退金额（分；缺省 0）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "币种（缺省 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（Float 原样，无 parity 整数归一；缺省 1.0）", example = "1.0")
	public Float fee_rate;

	@Schema(description = "币种符号（缺省 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（分；fee_rate×total_fee 四舍五入）", example = "9900")
	public Integer cny_fee;

	@Schema(description = "商品积分（缺省 0）", example = "0")
	public Integer item_point;

	@Schema(description = "积分（缺省 0）", example = "0")
	public Integer point;

	@Schema(description = "规格描述（存储值；**SKU applier 命中时覆写为 name:value 逗号串**；可 null）", example = "红色,L")
	public String item_spec_desc;

	@Schema(description = "体积（缺省 0）", example = "0")
	public Integer volume;

	@Schema(description = "重量（Float 原样，无 parity 整数归一；缺省 0.0）", example = "0.0")
	public Float weight;

	@Schema(description = "商品类型（0 普通 1 跨境；**详情 parity 移除，本端点保留**；缺省 0）", example = "0")
	public Integer type;

	@Schema(description = "【条件键：type=1 跨境】税率", example = "null")
	public String tax_rate;

	@Schema(description = "【条件键：type=1】跨境税（分；缺省 0）", example = "0")
	public Integer cross_border_tax;

	@Schema(description = "【条件键：type=1】产地国名", example = "null")
	public String origincountry_name;

	@Schema(description = "【条件键：type=1】产地国旗图", example = "null")
	public String origincountry_img_url;

	@Schema(description = "【条件键：type=1】计税金额（分；缺省 0）", example = "0")
	public Integer taxable_fee;

	@Schema(description = "积分抵扣金额（分；缺省 0）", example = "0")
	public Integer point_fee;

	@Schema(description = "是否物流发货（缺省 false）", example = "false")
	public Boolean is_logistics;

	@Schema(description = "分摊积分（缺省 0）", example = "0")
	public Integer share_points;

	@Schema(description = "上级分摊积分（**详情 parity 移除，本端点保留**；缺省 0）", example = "0")
	public Integer up_share_points;

	@Schema(description = "已发货数量（**归一**：DONE 且原值 null/0 → num；min(原值>0?原值:0, num)；无 parity null 化）", example = "0")
	public Integer delivery_item_num;

	@Schema(description = "取消数量（可 null）", example = "null")
	public Integer cancel_item_num;

	@Schema(description = "获得积分（缺省 0）", example = "0")
	public Integer get_points;

	@Schema(description = "供应商 ID（缺省 0）", example = "0")
	public Integer supplier_id;

	@Schema(description = "是否处方药（0/1；缺省 0）", example = "0")
	public Integer is_prescription;

	@Schema(description = "是否开票（0/1；缺省 0）", example = "0")
	public Integer is_invoice;

	@Schema(description = "持有方（self；catalog 命中覆写 self/supplier/distributor）", example = "self")
	public String item_holder;

	@Schema(description = "供应商名（缺省空串；catalog supplier_id>0 且查有 → 名称）", example = "")
	public String supplier_name;

	@Schema(description = "售后金额（**本端点 checkaftersales=false 恒 0**）", example = "0")
	public Integer after_sales_fee;

	@Schema(description = "剩余可退金额（分；=total_fee，无售后扣减）", example = "9900")
	public Integer remain_fee;

	@Schema(description = "剩余可退积分（=point_fee）", example = "0")
	public Integer remain_point;

	@Schema(description = "可退金额（分；=total_fee−refunded_fee）", example = "9900")
	public Integer refundable_amount;

	@Schema(description = "【条件键：delivery_corp 非空】物流公司名（=delivery_corp 原值）", example = "SF")
	public String delivery_corp_name;

	@Schema(description = "【条件键：SKU applier 命中】真实规格数组（元素 8 键：item_id/spec_id/spec_value_id/spec_name/spec_custom_value_name/spec_value_name/item_image_url〔数组〕/spec_image_url〔字符串〕）", example = "[]")
	public List<Map<String, Object>> item_spec;

	@Schema(description = "【条件键：catalog 命中且 price 非 null】目录售价（字符串化分）", example = "9900")
	public String sale_price;

}
