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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；平台分账交易统计店铺行（{@code HfpayDistributorTransactionListService.transactionList} 12 键）。
 * 证据：行源 hfpay_enterapply（company_id + apply_type IN ('1','2') + status='3'，可选 distributor_id）LEFT JOIN 店铺名；
 * 订单指标按 start/end Unix 窗口（业务时区 ecshopx.hfpay.business-zone-id，缺省系统时区）统计；
 * **order_*_fee/charge 为分字符串**（元 ×100 movePointRight(2)，null/非法 → "0"）；
 * **withdrawal_balance 为分数值（long）**：入驻行 user_cust_id+acct_id 非空时调汇付 qry001 余额，否则 0；
 * distributor_name null/空白 → ""。
 */
@Schema(name = "HfpayStatisticsCompanyRow", description = "店铺统计行（12 键；费用分字符串；withdrawal_balance 分数值）")
public class HfpayStatisticsCompanyRowDoc {

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID", example = "1")
	public Long distributor_id;

	@Schema(description = "店铺名（LEFT JOIN；null/空白 → \"\"）", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "订单数（窗口内）", example = "10")
	public Integer order_count;

	@Schema(description = "订单总额（**分字符串**；null/非法 → \"0\"）", example = "10000")
	public String order_total_fee;

	@Schema(description = "退款订单数", example = "1")
	public Integer order_refund_count;

	@Schema(description = "退款总额（分字符串）", example = "1000")
	public String order_refund_total_fee;

	@Schema(description = "退款中订单数", example = "0")
	public Integer order_refunding_count;

	@Schema(description = "退款中总额（分字符串）", example = "0")
	public String order_refunding_total_fee;

	@Schema(description = "已分账手续费（分字符串）", example = "100")
	public String order_profit_sharing_charge;

	@Schema(description = "未分账手续费（分字符串）", example = "0")
	public String order_un_profit_sharing_charge;

	@Schema(description = "可提现余额（**分数值 long**；汇付 qry001 查询，无有效入驻账户 → 0）", example = "50000")
	public Long withdrawal_balance;
}