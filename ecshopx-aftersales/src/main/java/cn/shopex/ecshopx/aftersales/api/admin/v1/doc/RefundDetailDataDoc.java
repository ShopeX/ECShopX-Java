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
 * 仅 OpenAPI 文档；退款单详情 data（{@code AftersalesRefundListService.getRefundsDetail}：
 * refundToMap 33 键（不含列表的 distributor_info）+ 条件键 offline_refund（仅 refund_channel=offline；
 * 线下记录查无时该键值为 []，否则 13 键对象））。查无退款单时外层 data 为空数组 []。
 */
@Schema(name = "RefundDetailData", description = "退款单详情（33 键 + 条件 offline_refund；查无退款单时 data 为 []）")
public class RefundDetailDataDoc {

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

	@Schema(description = "退款类型（字符串：0 售后申请退款 / 1 取消订单退款 / 2 拒收订单退款）", nullable = true, example = "0")
	public String refund_type;

	@Schema(description = "退款渠道：original 原路退回 / offline 线下", nullable = true, example = "offline")
	public String refund_channel;

	@Schema(
			description =
					"退款状态：READY 未审核 / AUDIT_SUCCESS 审核成功待退款 / SUCCESS 退款成功 / REFUSE 退款驳回 / CANCEL 撤销退款 /"
							+ " REFUNDCLOSE 退款关闭 / PROCESSING 处理中或等待到账 / CHANGE 退款异常 / PAY_AFTER_CANCEL 逾期支付待人工审批 /"
							+ " DUP_PAY 重复支付待人工审批",
			nullable = true,
			example = "SUCCESS")
	public String refund_status;

	@Schema(description = "应退金额（分，非积分支付）", nullable = true, example = "100")
	public Integer refund_fee;

	@Schema(description = "实退金额（分）", nullable = true, example = "100")
	public Integer refunded_fee;

	@Schema(description = "应退积分", nullable = true, example = "0")
	public Integer refund_point;

	@Schema(description = "实退积分", nullable = true, example = "0")
	public Integer refunded_point;

	@Schema(description = "退还（下单获得的）积分", nullable = true, example = "0")
	public Integer return_point;

	@Schema(description = "是否退运费：0 不退 / 1 退", nullable = true, example = "0")
	public Integer return_freight;

	@Schema(description = "支付方式（同对应支付单；offline_pay 为线下支付）", nullable = true, example = "offline_pay")
	public String pay_type;

	@Schema(description = "货币类型", nullable = true, example = "CNY")
	public String currency;

	@Schema(description = "退款备注", nullable = true)
	public String refunds_memo;

	@Schema(description = "退款成功时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long refund_success_time;

	@Schema(description = "商户/渠道返回退款单号", nullable = true)
	public String refund_id;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "系统货币支付金额（字符串原样）", nullable = true)
	public String cur_pay_fee;

	@Schema(description = "系统配置货币符号", nullable = true)
	public String cur_fee_symbol;

	@Schema(description = "系统配置货币汇率", nullable = true, example = "1.0")
	public Double cur_fee_rate;

	@Schema(description = "系统配置货币类型", nullable = true)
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
					"线下退款银行信息（条件键：仅 refund_channel=offline 时出现；13 键对象见 RefundDetailOfflineRefund，"
							+ "线下记录查无时为空数组 []）",
			example = "{\"id\":1,\"refund_bn\":\"202311270000001\",\"order_id\":1001,\"company_id\":1,"
					+ "\"refund_fee\":100,\"bank_account_name\":\"张三\",\"bank_account_no\":\"6222000000000000\","
					+ "\"bank_name\":\"中国工商银行\",\"refund_account_name\":\"\",\"refund_account_bank\":\"\","
					+ "\"refund_account_no\":\"\",\"create_time\":1700000000,\"update_time\":null}")
	public Object offline_refund;
}