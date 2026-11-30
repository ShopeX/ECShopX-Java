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
 * 仅 OpenAPI 文档；获取员工内购活动亲友列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * ActivityController:1273-1275）。data 恒 2 键 total_count（亲友总数）+ list（亲友行数组，10 键）。
 * 证据：{@code EmployeePurchaseActivityUsersService.getActivityUsers}（:47-67）result.put("total_count"/"list")；total_count=0 → list=[]；
 * pageSize>0 时 LIMIT/OFFSET 分页，否则返回全部。只读查询，无写库。@Activated(routeAlias="employeepurchase.activity.users")。
 */
@Schema(name = "ActivityUsersSuccessEnvelope")
public class ActivityUsersSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public ActivityUsersDataDoc data;

	@Schema(name = "ActivityUsersData")
	public static class ActivityUsersDataDoc {

		@Schema(description = "亲友总数（countActivityUsers）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = ActivityUsersRowDoc.class),
				arraySchema = @Schema(description = "亲友行数组（按 created DESC；空则 []）"))
		public List<ActivityUsersRowDoc> list;
	}
}