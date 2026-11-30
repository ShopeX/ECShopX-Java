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

package cn.shopex.ecshopx.deposit.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；储值交易流水列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * RechargeController:605）。data 恒 2 键 total_count（**Long**）+ list
 * （{@code DepositTradeListService.getDepositTradeListPage}:44-92，timeStart 倒序，trade_status=SUCCESS）。
 * 行恒 25 键（toRow:127-156，**驼峰命名**）；mobile 解密透出，**datapass 拦截时脱敏**（DataMasking.maskMobile）。
 * date_begin 设置但 date_end 空 → 直接返回 {total_count:0, list:[]}。
 */
@Schema(name = "DepositTradeListSuccessEnvelope")
public class DepositTradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DepositTradeListDataDoc data;

	@Schema(name = "DepositTradeListData")
	public static class DepositTradeListDataDoc {

		@Schema(description = "总条数（**Long**）", example = "1")
		public Long total_count;

		@Schema(description = "交易流水行（timeStart 倒序；行恒 25 键驼峰）")
		public List<DepositTradeListRowDoc> list;
	}

	@Schema(name = "DepositTradeListRow", description = "交易流水行（恒 25 键，驼峰命名）")
	public static class DepositTradeListRowDoc {

		@Schema(description = "储值交易 id", example = "D123")
		public String depositTradeId;

		@Schema(description = "公司 id（String）", example = "1")
		public String companyId;

		@Schema(description = "会员卡号（可 null）")
		public String memberCardCode;

		@Schema(description = "门店 id（可 null）")
		public String shopId;

		@Schema(description = "门店名（可 null）")
		public String shopName;

		@Schema(description = "用户 id（可 null）", example = "1")
		public String userId;

		@Schema(description = "手机号（解密透出；datapass 拦截时脱敏；可 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "openId（可 null）")
		public String openId;

		@Schema(description = "金额（分字符串，可 null）", example = "10000")
		public String money;

		@Schema(description = "交易类型（可 null）", example = "recharge_admin")
		public String tradeType;

		@Schema(description = "授权方 appid（可 null）")
		public String authorizerAppid;

		@Schema(description = "小程序 appid（可 null）")
		public String wxaAppid;

		@Schema(description = "详情（可 null）", example = "后台充值100.00元")
		public String detail;

		@Schema(description = "开始时间（epoch 秒字符串，可 null）", example = "1700000000")
		public String timeStart;

		@Schema(description = "过期时间（epoch 秒字符串，可 null）", example = "1700000000")
		public String timeExpire;

		@Schema(description = "交易状态（恒 SUCCESS）", example = "SUCCESS")
		public String tradeStatus;

		@Schema(description = "交易流水号（可 null）")
		public String transactionId;

		@Schema(description = "银行类型（可 null）")
		public String bankType;

		@Schema(description = "充值规则 id（可 null）")
		public String rechargeRuleId;

		@Schema(description = "支付类型（可 null）")
		public String payType;

		@Schema(description = "币种类型（可 null）")
		public String feeType;

		@Schema(description = "当前币种类型（可 null）")
		public String curFeeType;

		@Schema(description = "当前汇率（Double，可 null）", example = "1.0")
		public Double curFeeRate;

		@Schema(description = "当前币种符号（可 null）")
		public String curFeeSymbol;

		@Schema(description = "当前支付金额（可 null）")
		public String curPayFee;
	}
}