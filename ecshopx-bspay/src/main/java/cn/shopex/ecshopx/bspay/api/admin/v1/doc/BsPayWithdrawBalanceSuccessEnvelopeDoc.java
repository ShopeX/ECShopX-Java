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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取提现余额成功信封，对应
 * {@code WithdrawApplyService.getUserBalance}：available=max(0, SUM(div_fee)−SUM(成功提现 amount))，
 * pending=SUM(处理中 0/1/3 提现 amount)，均按 company_id+operator_type（merchant/distributor 另按各自 id）聚合。
 */
@Schema(name = "BsPayWithdrawBalanceSuccessEnvelope")
public class BsPayWithdrawBalanceSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "余额（2 键，单位分）")
	public BsPayWithdrawBalanceDataDoc data;

	@Schema(name = "BsPayWithdrawBalanceData")
	public static class BsPayWithdrawBalanceDataDoc {

		@Schema(
				description =
						"可提现余额（分）=max(0, 分账手续费合计 − 已成功提现(status=4)合计)；"
								+ "**不扣处理中金额**（与申请提现的有效余额校验不同，申请时另扣 0/1/3）",
				example = "90000")
		public Long available_balance;

		@Schema(description = "处理中余额（分）=待审核/处理中提现（status 0/1/3）金额合计", example = "10000")
		public Long pending_balance;
	}
}