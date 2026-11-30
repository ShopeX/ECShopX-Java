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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处理佣金提现申请请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CashWithdrawalController.processCashWithdrawal}：process_type/remarks 均 **query 优先、body 回退**。
 * process_type 必填（{@code CashWithdrawalProcessService.process}：枚举 argee/reject/success；空/非法 → 嵌入 422 参数错误）；
 * remarks 可选（reject/success 时 trim 存储）。路径 id 须整数（否则嵌入 422 处理的佣金提现申请不存在）。
 */
@Schema(
		name = "DistributionCashWithdrawalProcessBody",
		description = "处理佣金提现申请请求体（process_type/remarks query 优先、body 回退）")
public class DistributionCashWithdrawalProcessBodyDoc {

	@Schema(
			description = "处理类型（**必填**；枚举 argee（同意并付款）/reject（拒绝）/success（标记成功）；空/非法 → 嵌入 422 参数错误）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "argee",
			allowableValues = {"argee", "reject", "success"})
	public String process_type;

	@Schema(description = "备注（可选；reject/success 时 trim 存储）", example = "审核通过")
	public String remarks;
}