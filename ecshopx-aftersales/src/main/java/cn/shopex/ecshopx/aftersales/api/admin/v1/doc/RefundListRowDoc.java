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
 * 仅 OpenAPI 文档；退款单列表行（{@code AftersalesRefundListService.refundToMap} 33 键 +
 * enrichDistributorInfo 追加 distributor_info）。refund_bn 转字符串，其余库值原样（金额分、时间 Unix 秒）。
 */
@Schema(name = "RefundListRow", description = "退款单列表行（33 键 + distributor_info）")
public class RefundListRowDoc {

	@Schema(description = "退款单号（字符串化）", example = "202311270000001")
	public String refund_bn;

	@Schema(description = "售后单号", nullable = true, example = "202311270000001")
	public Long aftersales_bn;

	@Schema(description = "订单 id", nullable = true, example = "1001")
	public Long order_id;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "会员 id", nullable = true, example = "5")
	public Long user_id;

	@Schema(description = "门店 id", nullable = true, example = "0")
	public Long shop_id;

	@Schema(description = "店铺 id（0=平台自营）", nullable = true, example = "0")
	public Long distributor_id;

	@Schema(description = "退款类型（字符串：0 售后退款 / 1 无售后单直接退款，如部分取消）", nullable = true, example = "0")
	public String refund_type;

	@Schema(description = "退款渠道：original 原路退回 / offline 线下", nullable = true, example = "original")
	public String refund_channel;

	@Schema(
			description = "退款状态：READY 待审核 / AUDIT_SUCCESS 审核成功待退款 / SUCCESS 退款成功 / REFUSE 退款驳回",
			nullable = true,
			example = "SUCCESS")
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

	@Schema(description = "退运费标记", nullable = true, example = "0")
	public Integer return_freight;

	@Schema(description = "支付方式（offline_pay 为线下支付）", nullable = true, example = "offline_pay")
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

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "结算支付金额（字符串原样）", nullable = true)
	public String cur_pay_fee;

	@Schema(description = "币种符号", nullable = true)
	public String cur_fee_symbol;

	@Schema(description = "汇率", nullable = true, example = "1.0")
	public Double cur_fee_rate;

	@Schema(description = "结算币种", nullable = true)
	public String cur_fee_type;

	@Schema(description = "汇付订单 id", nullable = true)
	public String hf_order_id;

	@Schema(description = "商户 id", nullable = true, example = "0")
	public Long merchant_id;

	@Schema(description = "退运费（分）", nullable = true, example = "0")
	public Integer freight;

	@Schema(description = "运费类型", nullable = true, example = "cash")
	public String freight_type;

	@Schema(description = "供应商 id（operator_id）", nullable = true, example = "0")
	public Long supplier_id;

	@Schema(description = "支付交易号", nullable = true, example = "tx1")
	public String trade_id;

	@Schema(
			description =
					"店铺信息：distributor_id≤0 或查无店铺时为 {name:平台自营}；否则原始 73 键（见 AftersalesListDistributorInfo）")
	public AftersalesListDistributorInfoDoc distributor_info;
}