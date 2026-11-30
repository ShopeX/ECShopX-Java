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
 * 仅 OpenAPI 文档；创建充值面额规则成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * RechargeController:180）。data 恒 1 键 status=true。
 * 副作用（{@code RechargeRuleCreateService.create}）：插入 RechargeRule（money 分字符串、rule_type、rule_data、create_time 当前秒）；
 * 面额重复/≥14 个/金额・类型・赠送数据校验失败 → 嵌入 400；操作日志写库失败吞掉。
 */
@Schema(name = "DepositRechargeRuleCreateSuccessEnvelope")
public class DepositRechargeRuleCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果（恒 1 键）")
	public DepositRechargeRuleCreateDataDoc data;

	@Schema(name = "DepositRechargeRuleCreateData")
	public static class DepositRechargeRuleCreateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}