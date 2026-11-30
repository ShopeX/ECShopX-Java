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
 * 仅 OpenAPI 文档；获取分销统计成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributeLogsController:109）。data 恒 7 键（{@code DistributeCompanyCountService.getCount}:34-53，**驼峰命名**，
 * 均 Long，null 归 0；无统计行时全 0）：itemTotalPrice/rebateTotal/noCloseRebate/cashWithdrawalRebate/
 * freezeCashWithdrawalRebate/rechargeRebate/payedRebate。
 */
@Schema(name = "DistributionCountSuccessEnvelope")
public class DistributionCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分销统计（恒 7 键，驼峰，Long）")
	public DistributionCountDataDoc data;

	@Schema(name = "DistributionCountData")
	public static class DistributionCountDataDoc {

		@Schema(description = "商品总价（null 归 0）", example = "0")
		public Long itemTotalPrice;

		@Schema(description = "佣金总额（null 归 0）", example = "0")
		public Long rebateTotal;

		@Schema(description = "未结算佣金（null 归 0）", example = "0")
		public Long noCloseRebate;

		@Schema(description = "已提现佣金（null 归 0）", example = "0")
		public Long cashWithdrawalRebate;

		@Schema(description = "冻结提现佣金（null 归 0）", example = "0")
		public Long freezeCashWithdrawalRebate;

		@Schema(description = "充值佣金（null 归 0）", example = "0")
		public Long rechargeRebate;

		@Schema(description = "已支付佣金（null 归 0）", example = "0")
		public Long payedRebate;
	}
}