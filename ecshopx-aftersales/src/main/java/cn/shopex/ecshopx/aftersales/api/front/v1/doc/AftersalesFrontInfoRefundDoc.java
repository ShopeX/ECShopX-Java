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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；refund_info（退款单存在时恒 33 键；11 键 parity 字符串化；cur_pay_fee 数字串；cur_fee_rate 整数化）。
 */
@Schema(name = "AftersalesFrontInfoRefund")
public class AftersalesFrontInfoRefundDoc {

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String refund_bn;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String aftersales_bn;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String order_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String trade_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String company_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String supplier_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String user_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String shop_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String distributor_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String refund_type;

	@Schema(description = "DB 原值（可 null）")
	public String refund_channel;

	@Schema(description = "DB 原值（实体缺省 \"READY\"）")
	public String refund_status;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer refund_fee;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer refunded_fee;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer refund_point;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer refunded_point;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer return_point;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer return_freight;

	@Schema(description = "DB 原值（实体缺省 \"\"）")
	public String pay_type;

	@Schema(description = "DB 原值（可 null）")
	public String currency;

	@Schema(description = "DB 原值（可 null）")
	public String refunds_memo;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long refund_success_time;

	@Schema(description = "DB 原值（可 null）")
	public String refund_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer create_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer update_time;

	@Schema(description = "DB 原值（实体缺省 \"CNY\"）")
	public String cur_fee_type;

	@Schema(description = "汇率（整数值 → int；否则原值）", nullable = true)
	public Object cur_fee_rate;

	@Schema(description = "DB 原值（实体缺省 \"￥\"）")
	public String cur_fee_symbol;

	@Schema(description = "外币支付额（parity 数字字符串化；null → \"0\"）")
	public String cur_pay_fee;

	@Schema(description = "DB 原值（可 null）")
	public String hf_order_id;

	@Schema(description = "ID/类型（parity 字符串化；null → \"0\"）")
	public String merchant_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer freight;

	@Schema(description = "DB 原值（实体缺省 \"cash\"）")
	public String freight_type;
}
