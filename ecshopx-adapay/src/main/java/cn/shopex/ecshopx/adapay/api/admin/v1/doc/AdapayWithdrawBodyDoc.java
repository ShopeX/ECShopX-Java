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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付提现申请 body 通道字段（{@code @FlexibleBody(required=false) Map}，
 * 仅读取 cash_amt/cash_type 两键；同名 query 非空白优先）。
 * 证据：{@code AdapayDrawCashController.resolveWithdrawInput} +
 * {@code AdapayDrawCashWithdrawService.withdraw} 校验。
 */
@Schema(
		name = "AdapayWithdrawBody",
		description = "提现申请字段（body 通道；同名 query 非空白时优先于 body）")
public class AdapayWithdrawBodyDoc {

	@Schema(
			description =
					"提现金额（元）；必填（query 与 body 均空白报「请输入提现金额」）；数字，≥0.01"
							+ "（否则「提现金额不低于0.01元的数字」）；两位小数 HALF_UP；冻结额+金额>可用余额报「余额不足」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1.00")
	public String cash_amt;

	@Schema(
			description = "提现类型：D0 即时 / D1 D+1 / T1 T+1；必填（缺失/非法报「请选择提现类型」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"D0", "D1", "T1"},
			example = "D0")
	public String cash_type;
}