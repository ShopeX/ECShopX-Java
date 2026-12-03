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
 * 仅 OpenAPI 文档；订单列表 supplier_order 行（kind=SUPPLIER_ORDER，SupplierOrderListRowMaps.toRow:28-100 恒 71 键，
 * order_id 覆写 String）。postProcessor 追加通用/导购/店铺条件键（items 键不存在 → 不富化 item_holder/supplier_name）。
 * 类型证据 SupplierOrder 域。
 */
@Schema(name = "OrdersListSupplierRow", description = "供应商订单行（恒 71 键 + post 条件键）")
public class OrdersListSupplierRowDoc {

	@Schema(description = "供应商订单主键", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "订单号（**字符串**覆写）", example = "202311010001")
	public String order_id;

	@Schema(description = "订单标题", example = "示例商品")
	public String title;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "成本价（分）", example = "0")
	public Integer cost_fee;

	@Schema(description = "佣金（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "营销活动 ID", example = "0")
	public Long act_id;

	@Schema(description = "手机号（遮罩时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "订单种类", example = "normal")
	public String order_class;

	@Schema(description = "运费（分）", example = "0")
	public Integer freight_fee;

	@Schema(description = "运费类型：cash/point", example = "cash")
	public String freight_type;

	@Schema(description = "商品金额（分，字符串）", example = "100")
	public String item_fee;

	@Schema(description = "订单金额（分，字符串）", example = "90")
	public String total_fee;

	@Schema(description = "销售价总金额（分，字符串）", example = "100")
	public String market_fee;

	@Schema(description = "分阶段付款已支付金额（分）", example = "0")
	public Integer step_paid_fee;

	@Schema(description = "订单总分销金额（分）", example = "0")
	public Integer total_rebate;

	@Schema(description = "分销商 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "收货方式", example = "logistics")
	public String receipt_type;

	@Schema(description = "自提码", example = "0")
	public Long ziti_code;

	@Schema(description = "自提状态", example = "NOTZITI")
	public String ziti_status;

	@Schema(description = "订单状态", example = "PAYED")
	public String order_status;

	@Schema(description = "支付状态", example = "PAYED")
	public String pay_status;

	@Schema(description = "订单来源", example = "member")
	public String order_source;

	@Schema(description = "订单类型（supplier_order）", example = "supplier_order")
	public String order_type;

	@Schema(description = "是否分销订单", example = "false")
	public Boolean is_distribution;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "快递公司编码", example = "SF")
	public String delivery_corp;

	@Schema(description = "快递代码来源", example = "kuaidi100")
	public String delivery_corp_source;

	@Schema(description = "快递单号", example = "SF1234567890")
	public String delivery_code;

	@Schema(description = "发货凭证", example = "")
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒）", example = "1700000000")
	public Integer delivery_time;

	@Schema(description = "完成时间（Unix 秒）", example = "0")
	public Long end_time;

	@Schema(description = "发货状态", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "收货人姓名（遮罩时脱敏）", example = "张三")
	public String receiver_name;

	@Schema(description = "收货人手机号（遮罩时脱敏）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收货人邮编", example = "200000")
	public String receiver_zip;

	@Schema(description = "收货人省份", example = "上海市")
	public String receiver_state;

	@Schema(description = "收货人城市", example = "上海市")
	public String receiver_city;

	@Schema(description = "收货人地区", example = "浦东新区")
	public String receiver_district;

	@Schema(description = "收货人详细地址（遮罩时脱敏）", example = "示例路 1 号")
	public String receiver_address;

	@Schema(description = "会员折扣金额（分）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券抵扣金额（分）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠金额（分）", example = "0")
	public Integer discount_fee;

	@Schema(description = "优惠详情 JSON 字符串", example = "")
	public String discount_info;

	@Schema(description = "优惠券使用详情 JSON 字符串", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣使用详情 JSON 字符串", example = "")
	public String member_discount_desc;

	@Schema(description = "货币类型", example = "CNY")
	public String fee_type;

	@Schema(description = "货币汇率", example = "1.0")
	public Float fee_rate;

	@Schema(description = "货币符号", example = "￥")
	public String fee_symbol;

	@Schema(description = "商品消费总积分", example = "0")
	public Integer item_point;

	@Schema(description = "消费积分", example = "0")
	public Integer point;

	@Schema(description = "支付方式", example = "wechat")
	public String pay_type;

	@Schema(description = "支付渠道", example = "")
	public String pay_channel;

	@Schema(description = "订单备注", example = "")
	public String remark;

	@Schema(description = "发票信息 JSON 字符串", example = "")
	public String invoice;

	@Schema(description = "发票号", example = "")
	public String invoice_number;

	@Schema(description = "是否已开发票", example = "false")
	public Boolean is_invoiced;

	@Schema(description = "是否分发积分：0/1", example = "0")
	public Integer send_point;

	@Schema(description = "订单类型：0 普通 / 1 跨境", example = "0")
	public Integer type;

	@Schema(description = "积分抵扣金额（分）", example = "0")
	public Integer point_fee;

	@Schema(description = "积分抵扣使用的积分数", example = "0")
	public Integer point_use;

	@Schema(description = "包装", example = "")
	public String pack;

	@Schema(description = "操作者 ID", example = "0")
	public Integer operator_id;

	@Schema(description = "来源端", example = "wxapp")
	public String source_from;

	@Schema(description = "供应商 ID", example = "1")
	public Integer supplier_id;

	@Schema(description = "是否已结算", example = "false")
	public Boolean is_settled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "推广员用户 ID（条件键）", example = "1")
	public Long promoter_user_id;

	@Schema(description = "导购员信息数组（恒 1 元素或 []；33 键，见 OrdersListSalesmanInfoRow）")
	public List<OrdersListSalesmanInfoRowDoc> salesman_info;

	@Schema(description = "店铺信息（simple 73 键行或自营占位；无 → []）")
	public OrdersOrderDetailDistributorInfoDoc distributor_info;

	@Schema(description = "店铺名称（无信息 → 空串）", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "会员用户名（条件键；遮罩时脱敏）", example = "user1")
	public String username;

	@Schema(description = "来源名称（条件键）", example = "示例来源")
	public String source_name;

	@Schema(description = "DataPass 遮罩标记（条件键）", example = "true")
	public Boolean data_masking;
}