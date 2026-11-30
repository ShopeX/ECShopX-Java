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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单交易行（AdminOrderDetailPayloadMaps.tradeToMap 50 键，trade 表直映射，
 * 含 inital_request/inital_response 原样）。tradeInfo=最新一条或 {}；tradeList=SUCCESS 子集。
 */
@Schema(name = "CommunityOrderTradeRow", description = "交易行（50 键）")
public class CommunityOrderTradeRowDoc {

	@Schema(description = "交易单号", nullable = true, example = "tx1")
	public String trade_id;

	@Schema(description = "订单 id（字符串）", nullable = true, example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串）", nullable = true, example = "1")
	public String company_id;

	@Schema(description = "shop_id", nullable = true)
	public String shop_id;

	@Schema(description = "distributor_id", nullable = true)
	public String distributor_id;

	@Schema(description = "dealer_id", nullable = true)
	public String dealer_id;

	@Schema(description = "trade_source_type", nullable = true)
	public String trade_source_type;

	@Schema(description = "user_id", nullable = true)
	public String user_id;

	@Schema(description = "mobile", nullable = true)
	public String mobile;

	@Schema(description = "open_id", nullable = true)
	public String open_id;

	@Schema(description = "discount_info", nullable = true)
	public String discount_info;

	@Schema(description = "mch_id", nullable = true)
	public String mch_id;

	@Schema(description = "总金额（分）", nullable = true, example = "200")
	public Integer total_fee;

	@Schema(description = "discount_fee", nullable = true)
	public Integer discount_fee;

	@Schema(description = "fee_type", nullable = true)
	public String fee_type;

	@Schema(description = "实付金额（分）", nullable = true, example = "200")
	public Integer pay_fee;

	@Schema(description = "trade_no", nullable = true)
	public String trade_no;

	@Schema(description = "支付方式", nullable = true, example = "bspay")
	public String pay_type;

	@Schema(description = "交易状态（NOTPAY/SUCCESS/PAYERROR 等）", nullable = true, example = "SUCCESS")
	public String trade_state;

	@Schema(description = "支付渠道", nullable = true, example = "wx_lite")
	public String pay_channel;

	@Schema(description = "transaction_id", nullable = true)
	public String transaction_id;

	@Schema(description = "authorizer_appid", nullable = true)
	public String authorizer_appid;

	@Schema(description = "wxa_appid", nullable = true)
	public String wxa_appid;

	@Schema(description = "bank_type", nullable = true)
	public String bank_type;

	@Schema(description = "body", nullable = true)
	public String body;

	@Schema(description = "detail", nullable = true)
	public String detail;

	@Schema(description = "交易开始时间（字符串）", nullable = true)
	public String time_start;

	@Schema(description = "交易完成/过期时间（字符串）", nullable = true)
	public String time_expire;

	@Schema(description = "div_members", nullable = true)
	public String div_members;

	@Schema(description = "已退金额（分）", nullable = true, example = "0")
	public Integer refunded_fee;

	@Schema(description = "adapay_fee_mode", nullable = true)
	public String adapay_fee_mode;

	@Schema(description = "adapay_fee", nullable = true)
	public Integer adapay_fee;

	@Schema(description = "adapay_div_status", nullable = true)
	public String adapay_div_status;

	@Schema(description = "cur_fee_type", nullable = true)
	public String cur_fee_type;

	@Schema(description = "汇率", nullable = true)
	public Float cur_fee_rate;

	@Schema(description = "cur_fee_symbol", nullable = true)
	public String cur_fee_symbol;

	@Schema(description = "当前币种实付（分）", nullable = true)
	public Integer cur_pay_fee;

	@Schema(description = "coupon_fee", nullable = true)
	public Integer coupon_fee;

	@Schema(description = "coupon_info", nullable = true)
	public String coupon_info;

	@Schema(description = "渠道原始请求（原样）", nullable = true)
	public String inital_request;

	@Schema(description = "渠道原始响应（原样）", nullable = true)
	public String inital_response;

	@Schema(description = "merchant_id", nullable = true)
	public Long merchant_id;

	@Schema(description = "是否已结算", nullable = true)
	public Boolean is_settled;

	@Schema(description = "payment_params", nullable = true)
	public String payment_params;

	@Schema(description = "supplier_id", nullable = true)
	public Integer supplier_id;

	@Schema(description = "bspay_req_date", nullable = true)
	public String bspay_req_date;

	@Schema(description = "bspay_div_members", nullable = true)
	public String bspay_div_members;

	@Schema(description = "bspay_div_status", nullable = true)
	public String bspay_div_status;

	@Schema(description = "bspay_fee_mode", nullable = true)
	public String bspay_fee_mode;

	@Schema(description = "bspay_fee", nullable = true)
	public Integer bspay_fee;

}
