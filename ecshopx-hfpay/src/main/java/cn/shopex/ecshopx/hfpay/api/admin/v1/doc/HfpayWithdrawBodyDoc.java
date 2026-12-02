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
 * 仅 OpenAPI 文档；汇付提现请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayCashRecordController.withdraw}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）；operator_id 宽松回落 0。
 * {@code HfpayCashRecordWithdrawService.withdraw}：distributor_id 必填正整数（null/空白/非数字/≤0 → 包装 422「请选择店铺」）；
 * withdrawal_amount 必填（空白 → 包装 422「请输入提现金额」；非数字/负数/低于 0.01 元/超两位小数 → 包装 422「提现金额不低于0.01元的数字」；元转分存储）。
 * 前置链：业务时区 10:00 后（否则「提现操作请在10:00:00-23:59:59进行」）→ 已开户入驻行（status=3、apply_type 1/2，否则「未查询到汇付账户」）
 * → 手动提现配置 withdraw_method=2（否则「未开启手动提现」）→ is_cash=1 银行卡（否则「未绑定银行卡」）→ 汇付配置（「汇付天下参数未配置」）
 * → qry001 余额（非 C00000 → resp_desc 透传；余额不足 →「可提现余额不足」；留存限额 →「可提现余额未满足提现限额」）。其余键不读取。
 */
@Schema(
		name = "HfpayWithdrawBody",
		description = "汇付提现入参（distributor_id/withdrawal_amount 必填；query/form 与 JSON body 合并，body 覆盖）")
public class HfpayWithdrawBodyDoc {

	@Schema(
			description = "店铺 ID（必填；正整数，数字/数字串；null/空白/非数字/≤0 → 包装 422「请选择店铺」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object distributor_id;

	@Schema(
			description =
					"提现金额（必填；**元**数值，≥0.01 且最多两位小数；空白 → 包装 422「请输入提现金额」；"
							+ "非数字/负数/低于 0.01/超两位小数 → 包装 422「提现金额不低于0.01元的数字」；须 ≤ 汇付可提现余额且满足留存限额）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100.00")
	public Object withdrawal_amount;
}