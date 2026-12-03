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
 * 仅 OpenAPI 文档；支付结果查询 data（NormalOrderAdminPaymentQueryService.queryPayment:45-56 →
 * OrdersPaymentTradeQueryService.resolve:48-80 → OrdersPaymentChannelQueryService.query:64-161）。
 * 形态：① trade 已 SUCCESS → 恒 2 键 {status:SUCCESS,msg:支付成功}（**无 pay_type/trade_id**）；
 * ② wxpay* 通道 orderquery：SUCCESS → status/msg（trade_state_desc 优先，缺省「支付成功」）/pay_type/trade_id/transaction_id 条件；
 * USERPAYING → status/msg（缺省「支付处理中」）/pay_type/trade_id；其他 trade_state → 422「支付失败」；
 * ③ alipay* TRADE_SUCCESS/TRADE_FINISHED → SUCCESS 4+1 键；否则 422「支付失败」；
 * ④ doumen_intl → status（SUCCEED→SUCCESS / FAILED→FAIL / 其他→NOTPAY+msg=处理中）/transaction_id/pay_type=doumen_intl；
 * ⑤ offline_pay/paypal → 恒 {status:FAIL,msg:支付失败,pay_type,trade_id}（转账/审核另走 offline_payment 端点）。
 * 通道结果 trade_id/pay_type 空白时回填 trade 行值（mergeTradeKeys）。
 * 副作用：通道 SUCCESS 时 CAS trade NOTPAY→SUCCESS（trade_no MMdd-序号）+ trade-finish 发布 +
 * 延迟单补落库（supplementAfterPaymentQuery：快照落单/拆单/发布；无快照自动退款）。
 */
@Schema(name = "OrdersPaymentQueryData", description = "支付结果（status 驱动多形态；恒 status，其余键按通道/形态）")
public class OrdersPaymentQueryDataDoc {

	@Schema(
			description = "支付状态：SUCCESS 已支付 / USERPAYING 用户支付中（微信条码）/ FAIL 失败（offline_pay/paypal 恒 FAIL、doumen FAILED）/ NOTPAY 处理中（doumen）",
			example = "SUCCESS")
	public String status;

	@Schema(description = "状态文案（trade 已成功恒「支付成功」；微信 trade_state_desc 优先；doumen NOTPAY「处理中」；offline_pay/paypal「支付失败」；doumen SUCCESS/FAIL 无此键）", example = "支付成功")
	public String msg;

	@Schema(description = "支付通道（trade 行 pay_type；trade 已 SUCCESS 的 2 键形态无此键）", example = "wxpaypos")
	public String pay_type;

	@Schema(description = "交易单号（trade 行 trade_id；trade 已 SUCCESS 的 2 键形态无此键）", example = "1001")
	public String trade_id;

	@Schema(description = "渠道交易号（条件键：微信 SUCCESS 且返回非空 / 支付宝 tradeNo 非空 / doumen 恒有）", example = "4200001234202311010001")
	public String transaction_id;
}