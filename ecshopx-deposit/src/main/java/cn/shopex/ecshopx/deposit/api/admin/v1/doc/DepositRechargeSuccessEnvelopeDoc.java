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
 * 仅 OpenAPI 文档；后台充值成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * RechargeController:688）。data 恒 1 键 status=true。
 * 副作用（{@code DepositAdminRechargeService.recharge}，事务）：插入 DepositTrade（trade_type=recharge_admin、
 * trade_status=SUCCESS、多币种按汇率换算），校验回填 → 失败 422 添加失败；增加用户储值余额；
 * 其他异常 → 422（异常文案或 后台充值失败）；操作日志写库失败吞掉。
 */
@Schema(name = "DepositRechargeSuccessEnvelope")
public class DepositRechargeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "充值结果（恒 1 键）")
	public DepositRechargeDataDoc data;

	@Schema(name = "DepositRechargeData")
	public static class DepositRechargeDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}