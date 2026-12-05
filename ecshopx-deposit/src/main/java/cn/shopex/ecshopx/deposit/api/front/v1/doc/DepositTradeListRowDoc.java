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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；预存款流水行（DepositTradeListService.toRow，恒 25 键 **camelCase 原样**）。money/curPayFee 为字符串（分）；curFeeRate 为 Double（float 列）；其余字符串；mobile 解密后明文（null 原样）。证据：DepositTradeListService.toRow:127-156 + DepositTrade 域字段类型。
 */
@Schema(name = "DepositTradeListRow")
public class DepositTradeListRowDoc {

	@Schema(description = "储值流水号", example = "DT202601010001")
	public String depositTradeId;

	@Schema(description = "企业 id", example = "11")
	public String companyId;

	@Schema(description = "充值会员卡号", example = "M17356896000001234")
	public String memberCardCode;

	@Schema(description = "门店 id（可空）", example = "10")
	public String shopId;

	@Schema(description = "门店名称（可空）", example = "示例门店")
	public String shopName;

	@Schema(description = "购买用户 id", example = "101")
	public String userId;

	@Schema(description = "手机号（DB 密文解密后明文透出；null 原样）", example = "13800138000")
	public String mobile;

	@Schema(description = "用户 open_id（可空）", example = "open-1")
	public String openId;

	@Schema(description = "充值/消费金额（分，字符串）", example = "5000")
	public String money;

	@Schema(description = "交易类型（consume 消费 / recharge 充值）", example = "recharge")
	public String tradeType;

	@Schema(description = "公众号 appid（可空）", example = "wx1234567890abcdef")
	public String authorizerAppid;

	@Schema(description = "支付小程序 appid（可空）", example = "wxabcdef1234567890")
	public String wxaAppid;

	@Schema(description = "交易详情", example = "预存款充值")
	public String detail;

	@Schema(description = "交易起始时间（字符串原样，排序键 DESC）", example = "2026-01-01 12:00:00")
	public String timeStart;

	@Schema(description = "交易结束时间（可空）", example = "2026-01-01 12:05:00")
	public String timeExpire;

	@Schema(description = "交易状态（本端点恒 SUCCESS，查询固定过滤）", example = "SUCCESS")
	public String tradeStatus;

	@Schema(description = "充值支付订单号（可空）", example = "4200001234202601010001")
	public String transactionId;

	@Schema(description = "付款银行（可空）", example = "CMB_CREDIT")
	public String bankType;

	@Schema(description = "充值满足活动规则 id（可空）", example = "3")
	public String rechargeRuleId;

	@Schema(description = "充值支付方式（可空）", example = "wxpay")
	public String payType;

	@Schema(description = "货币类型（缺省 CNY）", example = "CNY")
	public String feeType;

	@Schema(description = "系统配置货币类型（缺省 CNY）", example = "CNY")
	public String curFeeType;

	@Schema(description = "系统配置货币汇率（float 列，缺省 1）", example = "1")
	public Double curFeeRate;

	@Schema(description = "系统配置货币符号（缺省 ￥）", example = "￥")
	public String curFeeSymbol;

	@Schema(description = "系统货币支付金额（字符串）", example = "5000")
	public String curPayFee;
}
