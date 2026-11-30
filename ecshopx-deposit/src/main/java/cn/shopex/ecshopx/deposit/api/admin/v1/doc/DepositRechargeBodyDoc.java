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

/**
 * 仅 OpenAPI 文档；后台充值请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RechargeController.recharge} + {@code DepositAdminFlexibleInputMerge.merge}
 * （application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * user_id 必填（{@code DepositAdminRechargeService.parseUserId}：Long.parseLong，null/空白/非数值 → 422 用户ID必填）；
 * money 必填（parseMoneyFen：BigDecimal.longValue 取分，null/空白/非数值 → 422 充值金额必填；<1 → 422 至少充值1分钱）。
 * 会员不存在 → 422 会员不存在。
 */
@Schema(
		name = "DepositRechargeBody",
		description = "后台充值请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DepositRechargeBodyDoc {

	@Schema(
			description = "会员用户 id（**必填**；Long.parseLong，null/空白/非数值 → 422 用户ID必填；会员不存在 → 422 会员不存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object user_id;

	@Schema(
			description = "充值金额（**必填，单位分**；BigDecimal.longValue，null/空白/非数值 → 422 充值金额必填；<1 → 422 至少充值1分钱）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100")
	public Object money;
}