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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现支付信息行（**恒 32 键 snake_case**，
 * MerchantPaymentTradeQueryService.toSnakeCaseMap；类型证据 MerchantPaymentTrade 域）。
 * 过滤 company_id + rel_scene_id（=path id trim 原样字符串）+ rel_scene_name=popularize_rebate_cash_withdrawal；
 * create_time DESC，**固定第 1 页 100 条**（total_count 可大于 list 长度，int 截断）。
 */
@Schema(name = "PopularizeCashWithdrawalPayInfoRow", description = "商家转账行（恒 32 键）")
public class PopularizeCashWithdrawalPayInfoRowDoc {

	@Schema(description = "商家转账单号", example = "MT20231101001")
	public String merchant_trade_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "关联场景 ID（=提现申请 ID 字符串）", example = "1")
	public String rel_scene_id;

	@Schema(description = "关联场景名（恒 popularize_rebate_cash_withdrawal）", example = "popularize_rebate_cash_withdrawal")
	public String rel_scene_name;

	@Schema(description = "商户 appid（可 null）", example = "wx1234567890")
	public String mch_appid;

	@Schema(description = "商户号（可 null）", example = "1900000001")
	public String mchid;

	@Schema(description = "付款动作（可 null）", example = "")
	public String payment_action;

	@Schema(description = "校验收款人姓名选项（可 null）", example = "")
	public String check_name;

	@Schema(description = "手机号（存储原样；**本端点无 DataPass 遮罩**）", example = "13800138000")
	public String mobile;

	@Schema(description = "收款人姓名（可 null）", example = "张三")
	public String re_user_name;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "收款 openid（可 null）", example = "")
	public String open_id;

	@Schema(description = "金额（分；Long）", example = "1000")
	public Long amount;

	@Schema(description = "付款描述（可 null）", example = "佣金提现")
	public String payment_desc;

	@Schema(description = "发起 IP（可 null）", example = "127.0.0.1")
	public String spbill_create_ip;

	@Schema(description = "转账状态（SUCCESS/PROCESS/FAIL 等）", example = "SUCCESS")
	public String status;

	@Schema(description = "渠道付款单号（可 null）", example = "")
	public String payment_no;

	@Schema(description = "付款时间（字符串原样，可 null）", example = "")
	public String payment_time;

	@Schema(description = "错误码（可 null）", example = "")
	public String error_code;

	@Schema(description = "错误描述（可 null）", example = "")
	public String error_desc;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "计价金额（字符串原样，可 null）", example = "")
	public String cur_pay_fee;

	@Schema(description = "币种符号（可 null）", example = "￥")
	public String cur_fee_symbol;

	@Schema(description = "汇率（缺省 1.0）", example = "1.0")
	public Float cur_fee_rate;

	@Schema(description = "计价币种（可 null）", example = "CNY")
	public String cur_fee_type;

	@Schema(description = "币种（可 null）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇付订单号（可 null）", example = "")
	public String hf_order_id;

	@Schema(description = "汇付订单日期（可 null）", example = "")
	public String hf_order_date;

	@Schema(description = "汇付提现类型（可 null）", example = "")
	public String hf_cash_type;

	@Schema(description = "汇付用户号（可 null）", example = "")
	public String user_cust_id;

	@Schema(description = "绑定银行卡 ID（可 null）", example = "")
	public String bind_card_id;

}
