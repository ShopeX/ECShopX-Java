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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；佣金提现支付信息成功信封（**标准 ApiResult**，{@code ApiResult.ok({list,total_count})}，
 * CashWithdrawalController:528-531），对应跨 bundle 端口
 * {@code MerchantPaymentTradeQueryPort.listByRebateCashWithdrawal} → orders
 * {@code MerchantPaymentTradeQueryService.toSnakeCaseMap}（行恒 32 键）。
 * 按 company_id + rel_scene_id=提现申请 id 字符串 + rel_scene_name=rebate_cash_withdrawal 过滤；
 * create_time 倒序；**固定取第 1 页 100 条**（无分页入参）；total_count 为全量计数（封顶 Integer.MAX_VALUE）。
 * 字段类型/可空性证据：orders {@code MerchantPaymentTrade} 域 @MpField。
 */
@Schema(name = "DistributionCashWithdrawalPayinfoSuccessEnvelope")
public class DistributionCashWithdrawalPayinfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付交易结果（list + total_count 两键）")
	public DistributionCashWithdrawalPayinfoDataDoc data;

	@Schema(name = "DistributionCashWithdrawalPayinfoData")
	public static class DistributionCashWithdrawalPayinfoDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionCashWithdrawalPayinfoRowDoc.class),
				arraySchema = @Schema(description = "商户支付交易行（32 键；create_time 倒序；最多 100 条；无匹配为 []）"))
		public List<DistributionCashWithdrawalPayinfoRowDoc> list;

		@Schema(description = "匹配总数（全量计数；list 固定第 1 页 100 条）", example = "1")
		public Integer total_count;
	}

	@Schema(name = "DistributionCashWithdrawalPayinfoRow", description = "商户支付交易行（orders_merchant_trade 32 键）")
	public static class DistributionCashWithdrawalPayinfoRowDoc {

		@Schema(description = "商家支付交易单号", example = "mt1")
		public String merchant_trade_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "关联支付场景 id（=提现申请 id 字符串）", nullable = true, example = "1")
		public String rel_scene_id;

		@Schema(description = "关联支付场景名称（固定 rebate_cash_withdrawal）", nullable = true, example = "rebate_cash_withdrawal")
		public String rel_scene_name;

		@Schema(description = "商户 APPId", nullable = true)
		public String mch_appid;

		@Schema(description = "商户号", nullable = true)
		public String mchid;

		@Schema(description = "商户支付方式", example = "WECHAT")
		public String payment_action;

		@Schema(description = "是否强验姓名：NO_CHECK 不校验 / FORCE_CHECK 强校验", example = "NO_CHECK")
		public String check_name;

		@Schema(description = "支付手机号（申请时快照）", nullable = true)
		public String mobile;

		@Schema(description = "收款用户姓名", nullable = true, example = "张三")
		public String re_user_name;

		@Schema(description = "用户 id（分销员/推客 id）", example = "5")
		public Long user_id;

		@Schema(description = "用户 openId", nullable = true, example = "oX1234567890")
		public String open_id;

		@Schema(description = "付款金额（分）", example = "100")
		public Long amount;

		@Schema(description = "付款备注（固定「佣金提现」）", example = "佣金提现")
		public String payment_desc;

		@Schema(description = "发起 ip（X-Forwarded-For 首段或 127.0.0.1）", example = "127.0.0.1")
		public String spbill_create_ip;

		@Schema(description = "支付状态：NOT_PAY 未付款 / PAYING 付款中 / SUCCESS 付款成功 / FAIL 付款失败", example = "SUCCESS")
		public String status;

		@Schema(description = "微信支付订单号", nullable = true)
		public String payment_no;

		@Schema(description = "微信支付成功时间（字符串）", nullable = true)
		public String payment_time;

		@Schema(description = "支付错误 code", nullable = true)
		public String error_code;

		@Schema(description = "支付错误描述", nullable = true)
		public String error_desc;

		@Schema(description = "订单创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "订单更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "系统货币支付金额（字符串列原样）", example = "100")
		public String cur_pay_fee;

		@Schema(description = "系统配置货币符号（缺省 ￥）", example = "￥")
		public String cur_fee_symbol;

		@Schema(description = "系统配置货币汇率（缺省 1.0）", example = "1.0")
		public Float cur_fee_rate;

		@Schema(description = "系统配置货币类型（缺省 CNY）", example = "CNY")
		public String cur_fee_type;

		@Schema(description = "货币类型（缺省 CNY）", example = "CNY")
		public String fee_type;

		@Schema(description = "汇付请求订单号", nullable = true)
		public String hf_order_id;

		@Schema(description = "汇付请求日期", nullable = true)
		public String hf_order_date;

		@Schema(description = "汇付取现方式：T0 / T1 / D1", nullable = true)
		public String hf_cash_type;

		@Schema(description = "汇付商户客户号", nullable = true)
		public String user_cust_id;

		@Schema(description = "汇付取现银行卡 id", nullable = true)
		public String bind_card_id;
	}
}