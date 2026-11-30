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
 * 仅 OpenAPI 文档；获取充值送积分配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * RechargeController:508）。data 恒 4 键 start_time/end_time/is_open/multiple
 * （{@code RechargeMultipleWriteService.getRechargeMultipleByCompanyId}:52-72）：
 * Redis 缺失/空 → 缺省 {start_time:0, end_time:0, is_open:false, multiple:1}；
 * 有效 JSON → 解析存储值（start_time/end_time 为 epoch 秒或 null）；**无效 JSON → data 整体 null**。
 */
@Schema(name = "DepositRechargeMultipleGetSuccessEnvelope")
public class DepositRechargeMultipleGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "充值送积分配置（恒 4 键；Redis 值无效 JSON 时整体 null）")
	public DepositRechargeMultipleGetDataDoc data;

	@Schema(name = "DepositRechargeMultipleGetData")
	public static class DepositRechargeMultipleGetDataDoc {

		@Schema(description = "开始时间（缺省 0；设置后 epoch 秒；可 null）", example = "0")
		public Long start_time;

		@Schema(description = "结束时间（缺省 0；设置后 epoch 秒；可 null）", example = "0")
		public Long end_time;

		@Schema(description = "是否开启（缺省 false）", example = "false")
		public Boolean is_open;

		@Schema(description = "充值倍数（缺省 1）", example = "1")
		public Integer multiple;
	}
}