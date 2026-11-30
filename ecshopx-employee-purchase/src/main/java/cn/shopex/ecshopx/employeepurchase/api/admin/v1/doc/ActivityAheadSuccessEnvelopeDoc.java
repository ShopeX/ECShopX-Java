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
 * 仅 OpenAPI 文档；提前开始内购活动成功信封（**标准 ApiResult**，{@code ApiResult.ok({status})}，
 * ActivityController:1560-1561）。data 恒 1 键 status=受影响行数（int，通常 1）。
 * 证据：{@code ActivityCreateService.aheadActivity}（:800-809）affected=activitiesMapper.update(...set employee_begin_time=now)、out.put("status", affected)。
 * 前置：活动 status='active' 且处于预热窗口（display_time ≤ now &lt; employee_begin_time，两者非空）。
 * 副作用：UPDATE employee_purchase_activities.employee_begin_time=now（lambdaUpdate.set，提前员工购买开始时间）。
 * @Activated(routeAlias="employeepurchase.activity.ahead")。
 */
@Schema(name = "ActivityAheadSuccessEnvelope")
public class ActivityAheadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提前开始结果（恒 1 键）")
	public ActivityAheadDataDoc data;

	@Schema(name = "ActivityAheadData")
	public static class ActivityAheadDataDoc {

		@Schema(description = "受影响行数（UPDATE 命中数，成功通常 1；非 boolean）", example = "1")
		public Integer status;
	}
}