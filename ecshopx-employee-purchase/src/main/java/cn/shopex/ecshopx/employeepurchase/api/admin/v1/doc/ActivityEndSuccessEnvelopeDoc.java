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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；结束内购活动成功信封（**标准 ApiResult**，{@code ApiResult.ok({status})}，
 * ActivityController:1665-1666）。data 恒 1 键 status=受影响行数（int；1 本次结束，0 已是 over 幂等）。
 * 证据：{@code ActivityCreateService.endActivity}（:932-942）affected=activitiesMapper.update(...ne(status,'over').set status='over')、out.put("status", affected)。
 * 前置：display_time 为空或 ≤ now（display_time>now → 422「只能结束已开始的活动」）。
 * 副作用：UPDATE employee_purchase_activities.status='over'（仅 status≠over 命中；lambdaUpdate.set）。
 * @Activated(routeAlias="employeepurchase.activity.end")。
 */
@Schema(name = "ActivityEndSuccessEnvelope")
public class ActivityEndSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结束结果（恒 1 键）")
	public ActivityEndDataDoc data;

	@Schema(name = "ActivityEndData")
	public static class ActivityEndDataDoc {

		@Schema(description = "受影响行数（1 本次结束；0 已是 over，幂等仍成功；非 boolean）", example = "1")
		public Integer status;
	}
}