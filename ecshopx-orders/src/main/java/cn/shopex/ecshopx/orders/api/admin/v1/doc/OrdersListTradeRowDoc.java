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

/**
 * 仅 OpenAPI 文档；订单列表行 trade（**snake_case 50 键**，AdminOrderDetailPayloadMaps.tradeToMap:127-178；
 * time_start 升序首条；无交易 {}。与订单详情 camelCase 51 键不同）。类型证据 Trade 域（ID/时间列字符串存储）。
 */
@Schema(name = "OrdersListTradeRow", description = "交易行（snake_case 50 键；无交易 {}）")
public class OrdersListTradeRowDoc {

	@Schema(description = "交易单号", example = "1001")
	public String trade_id;

	@Schema(description = "订单号（字符串）", example = "202311010001")
	public String order_id;

	@Schema(description = "公司 ID（字符串）", example = "1")
	public String company_id;

	@Schema(description = "门店 ID（字符串）", example = "0")
	public String shop_id;

	@Schema(description = "分销商 ID（字符串）", example = "0")
	public String distributor_id;

	@Schema(description = "经销商 ID（字符串）", example = "0")
	public String dealer_id;

	@Schema(description = "交易来源类型", example = "normal")
	public String trade_source_type;

	@Schema(description = "用户 ID（字符串）", example = "1")
	public String user_id;

	@Schema(description = "手机号（加密存储原样）", example = "")
	public String mobile;

	@Schema(description = "openid（可 null）", example = "")
	public String open_id;

	@Schema(description = "优惠信息 JSON 字符串（可 null）", example = "")
	public String discount_info;

	@Schema(description = "商户号（可 null）", example = "")
	public String mch_id;

	@Schema(description = "总金额（分）", example = "90")
	public Integer total_fee;

	@Schema(description = "优惠金额（分）", example = "0")
	public Integer discount_fee;

	@Schema(description = "货币类型", example = "CNY")
	public String fee_type;

	@Schema(description = "实付金额（分）", example = "90")
	public Integer pay_fee;

	@Schema(description = "渠道交易号（MMdd-序号；可 null）", example = "1101-1")
	public String trade_no;

	@Schema(description = "交易状态：NOTPAY/SUCCESS/PAYERROR/REFUND 等", example = "SUCCESS")
	public String trade_state;

	@Schema(description = "支付方式", example = "wxpayjs")
	public String pay_type;

	@Schema(description = "支付渠道（可空串）", example = "")
	public String pay_channel;

	@Schema(description = "渠道 transaction_id（可 null）", example = "")
	public String transaction_id;

	@Schema(description = "公众号 appid（可 null）", example = "")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（可 null）", example = "wx1234567890")
	public String wxa_appid;

	@Schema(description = "付款银行（可 null）", example = "CFT")
	public String bank_type;

	@Schema(description = "商品描述（可 null）", example = "示例商品")
	public String body;

	@Schema(description = "商品详情（可 null）", example = "示例商品")
	public String detail;

	@Schema(description = "交易开始时间（字符串秒）", example = "1700000000")
	public String time_start;

	@Schema(description = "交易结束时间（字符串秒；可 null）", example = "1700000000")
	public String time_expire;

	@Schema(description = "分账成员 JSON（可 null）", example = "")
	public String div_members;

	@Schema(description = "已退款金额（分）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "adapay 手续费模式（可 null）", example = "")
	public String adapay_fee_mode;

	@Schema(description = "adapay 手续费（可 null）", example = "0")
	public Object adapay_fee;

	@Schema(description = "adapay 分账状态（可 null）", example = "")
	public String adapay_div_status;

	@Schema(description = "结算货币类型", example = "CNY")
	public String cur_fee_type;

	@Schema(description = "结算汇率", example = "1.0")
	public Float cur_fee_rate;

	@Schema(description = "结算货币符号", example = "￥")
	public String cur_fee_symbol;

	@Schema(description = "结算实付金额（分）", example = "90")
	public Integer cur_pay_fee;

	@Schema(description = "优惠券金额（可 null）", example = "0")
	public Object coupon_fee;

	@Schema(description = "优惠券信息 JSON（可 null）", example = "")
	public String coupon_info;

	@Schema(description = "初始请求 JSON（可 null）", example = "")
	public String inital_request;

	@Schema(description = "初始响应 JSON（可 null）", example = "")
	public String inital_response;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "是否已结算", example = "false")
	public Boolean is_settled;

	@Schema(description = "支付拉起参数缓存 JSON（可 null）", example = "")
	public String payment_params;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;

	@Schema(description = "斗拱原请求日期（可 null）", example = "20231101")
	public String bspay_req_date;

	@Schema(description = "斗拱分账成员 JSON（可 null）", example = "")
	public String bspay_div_members;

	@Schema(description = "斗拱分账状态（可 null）", example = "")
	public String bspay_div_status;

	@Schema(description = "斗拱手续费模式（可 null）", example = "")
	public String bspay_fee_mode;

	@Schema(description = "斗拱手续费（可 null）", example = "0")
	public Object bspay_fee;
}