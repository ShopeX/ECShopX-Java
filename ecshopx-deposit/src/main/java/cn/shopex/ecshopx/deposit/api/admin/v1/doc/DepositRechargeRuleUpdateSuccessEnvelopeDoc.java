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
 * 仅 OpenAPI 文档；编辑充值面额规则成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * RechargeController:321）。data 恒 1 键 status=true。
 * 副作用（{@code RechargeRuleUpdateService.update}）：按 id+company_id 更新 money/rule_type/rule_data；
 * 规则不存在/0 行 → 嵌入 422 修改的充值规则不存在；面额冲突 → 嵌入 422 当前面额数已存在，不能重复添加；操作日志写库失败吞掉。
 */
@Schema(name = "DepositRechargeRuleUpdateSuccessEnvelope")
public class DepositRechargeRuleUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "编辑结果（恒 1 键）")
	public DepositRechargeRuleUpdateDataDoc data;

	@Schema(name = "DepositRechargeRuleUpdateData")
	public static class DepositRechargeRuleUpdateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}