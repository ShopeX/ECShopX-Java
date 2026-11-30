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
 * 仅 OpenAPI 文档；售后详情 refund_info（{@code AftersalesAdminDetailService.refundToSnakeMap} 33 键 +
 * PhpParityApplier：10 个 id 键与 refund_type 转字符串（null→"0"）、cur_pay_fee 转字符串、
 * cur_fee_rate 整数值归一为整数）。无退款记录时为 {}。
 */
@Schema(name = "AftersalesDetailRefundInfo", description = "退款单信息（33 键；无退款为 {}）")
public class AftersalesDetailRefundInfoDoc {

	@Schema(description = "退款单号（字符串化）", example = "202311270000001")
	public String refund_bn;

	@Schema(description = "售后单号（字符串化）", example = "202311270000001")
	public String aftersales_bn;

	@Schema(description = "订单 id（字符串化）", example = "1001")
	public String order_id;

	@Schema(description = "支付交易号（字符串化）", nullable = true, example = "tx1")
	public String trade_id;

	@Schema(description = "公司 id（字符串化）", example = "1")
	public String company_id;

	@Schema(description = "供应商 id（字符串化）", example = "0")
	public String supplier_id;

	@Schema(description = "会员 id（字符串化）", example = "5")
	public String user_id;

	@Schema(description = "门店 id（字符串化）", example = "0")
	public String shop_id;

	@Schema(description = "店铺 id（字符串化）", example = "0")
	public String distributor_id;

	@Schema(description = "退款类型（字符串化）", nullable = true, example = "1")
	public String refund_type;

	@Schema(description = "退款渠道", nullable = true, example = "ALIPAY")
	public String refund_channel;

	@Schema(description = "退款状态", nullable = true, example = "SUCCESS")
	public String refund_status;

	@Schema(description = "应退金额（分）", nullable = true, example = "100")
	public Integer refund_fee;

	@Schema(description = "实退金额（分）", nullable = true, example = "100")
	public Integer refunded_fee;

	@Schema(description = "应退积分", nullable = true, example = "0")
	public Integer refund_point;

	@Schema(description = "实退积分", nullable = true, example = "0")
	public Integer refunded_point;

	@Schema(description = "返还积分", nullable = true, example = "0")
	public Integer return_point;

	@Schema(description = "退运费（分）", nullable = true, example = "0")
	public Integer return_freight;

	@Schema(description = "支付方式", nullable = true)
	public String pay_type;

	@Schema(description = "币种", nullable = true, example = "CNY")
	public String currency;

	@Schema(description = "退款备注", nullable = true)
	public String refunds_memo;

	@Schema(description = "退款成功时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long refund_success_time;

	@Schema(description = "第三方退款 id", nullable = true)
	public String refund_id;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;

	@Schema(description = "结算币种", nullable = true)
	public String cur_fee_type;

	@Schema(description = "汇率（整数值输出整数，否则小数）", nullable = true, example = "1")
	public Object cur_fee_rate;

	@Schema(description = "币种符号", nullable = true)
	public String cur_fee_symbol;

	@Schema(description = "结算支付金额（字符串化，null→\"0\"）", example = "100")
	public String cur_pay_fee;

	@Schema(description = "汇付订单 id", nullable = true)
	public String hf_order_id;

	@Schema(description = "商户 id（字符串化）", example = "0")
	public String merchant_id;

	@Schema(description = "运费（分）", nullable = true, example = "0")
	public Integer freight;

	@Schema(description = "运费类型", nullable = true, example = "cash")
	public String freight_type;
}