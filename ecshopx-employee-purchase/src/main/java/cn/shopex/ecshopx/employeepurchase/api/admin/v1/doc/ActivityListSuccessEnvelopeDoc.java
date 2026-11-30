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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取员工内购活动列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ActivityController:307）。data 恒 2 键（EmployeePurchaseAdminActivityListService.queryAndAssemble:272-275）：total_count（Long）、list（活动行数组）。
 * enterprise_id>0 无关联活动 → 空列表。只读查询。@Activated(routeAlias="employeepurchase.activity.list")。
 */
@Schema(name = "ActivityListSuccessEnvelope")
public class ActivityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public ActivityListDataDoc data;

	@Schema(name = "ActivityListData")
	public static class ActivityListDataDoc {

		@Schema(description = "总条数", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = ActivityListRowDoc.class),
				arraySchema = @Schema(description = "活动行数组（39 固定键 + 2 条件键；空则 []）"))
		public List<ActivityListRowDoc> list;
	}
}