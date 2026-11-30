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
import java.util.List;

/**
 * 仅 OpenAPI 文档；充值面额规则列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * RechargeController:212）。data 恒 2 键 total_count（**Long**）+ list
 * （{@code RechargeRuleListService.getRechargeRuleListPage}:40-50，createTime 倒序）。
 * list 元素为 RechargeRule 实体直接序列化，恒 6 键（**驼峰命名**）：id/companyId/money（分字符串）/ruleType/ruleData/createTime。
 */
@Schema(name = "DepositRechargeRuleListSuccessEnvelope")
public class DepositRechargeRuleListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DepositRechargeRuleListDataDoc data;

	@Schema(name = "DepositRechargeRuleListData")
	public static class DepositRechargeRuleListDataDoc {

		@Schema(description = "总条数（**Long**）", example = "1")
		public Long total_count;

		@Schema(description = "面额规则行（createTime 倒序；实体直接序列化，恒 6 键驼峰）")
		public List<DepositRechargeRuleListRowDoc> list;
	}

	@Schema(name = "DepositRechargeRuleListRow", description = "面额规则行（恒 6 键，驼峰命名）")
	public static class DepositRechargeRuleListRowDoc {

		@Schema(description = "规则 id", example = "1")
		public Integer id;

		@Schema(description = "公司 id（String）", example = "1")
		public String companyId;

		@Schema(description = "充值面额（分字符串）", example = "10000")
		public String money;

		@Schema(description = "充值赠送类型（gift/money/point）", example = "money")
		public String ruleType;

		@Schema(description = "赠送数据（字符串）", example = "10")
		public String ruleData;

		@Schema(description = "创建时间（epoch 秒字符串）", example = "1700000000")
		public String createTime;
	}
}