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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现成功信封（标准 ApiResult，popularize front BrokerageController.applyCashWithdrawal →
 * PopularizePromoterCashWithdrawalApplyService.applyCashWithdrawal → toSnakeCaseRow）。
 *
 * <p>证据：data **直接是新建提现行的 13 键**（无包裹、**无 created_date**，与提现列表的 14 键行不同）。
 * **mobile 返回的是加密密文**（{@code row.put("mobile", e.getMobile())}，未解密），
 * 而提现列表端会解密——两端差异属实。remarks 申请时写 null；status 恒 "apply"。
 *
 * <p>副作用（TransactionTemplate 事务内）：INSERT popularize_cash_withdrawal →
 * PopularizePromoterCountWriteService.applyCashWithdrawal：Redis 计数器
 * （promoterPopularizeCount:{userId/20} 与 companyPopularizeCount:{companyId/20} 哈希）
 * cash_withdrawal_rebate 减、freeze_cash_withdrawal_rebate 增，
 * 并 UPDATE popularize_brokerage_statistics 同额调整；可提现额度为 0 或不足 → 嵌入 422
 * 「申请提现金额额度超出限制」（事务回滚，Redis 计数在不足分支已回补）。
 */
@Schema(
		name = "PopularizeFrontCashWithdrawalApplySuccessEnvelope",
		description = "佣金提现成功信封（data 直接为 13 键提现行；mobile 为密文）")
public class PopularizeFrontCashWithdrawalApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建提现记录（13 键，无 created_date）")
	public PopularizeFrontCashWithdrawalApplyRowDoc data;

	@Schema(name = "PopularizeFrontCashWithdrawalApplyRow", description = "提现记录行（13 键）")
	public static class PopularizeFrontCashWithdrawalApplyRowDoc {

		@Schema(description = "新建提现记录主键（自增回填）", example = "501")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "推广员会员 ID（**字符串**，String.valueOf(claims.user_id)）", example = "102")
		public String user_id;

		@Schema(
				description = "提现账号姓名（alipay → 推广员表 alipay_name；其余 → claims.username，可空串）",
				example = "张三")
		public String account_name;

		@Schema(
				description = "提现账号（alipay → 推广员表 alipay_account；其余 → claims.open_id，可空串）",
				example = "oABC1234567890")
		public String pay_account;

		@Schema(
				description = "手机号（**加密密文原样返回，本端不解密**；来源 claims.mobile 加密后落库）",
				example = "enc:9f2c1a7b4e")
		public String mobile;

		@Schema(description = "提现金额（**分**；(int) Math.floor(money)）", example = "1000")
		public Integer money;

		@Schema(description = "提现状态，新建恒 apply", example = "apply")
		public String status;

		@Schema(description = "备注（申请时写 null）", example = "")
		public String remarks;

		@Schema(description = "提现支付类型（规范化后的入参；缺省 wechat）", example = "wechat")
		public String pay_type;

		@Schema(description = "提现小程序 appid（claims.wxapp_appid，可空串）", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "申请时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;
	}
}