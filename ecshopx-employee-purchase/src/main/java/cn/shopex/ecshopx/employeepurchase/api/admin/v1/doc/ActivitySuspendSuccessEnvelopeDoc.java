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
 * 仅 OpenAPI 文档；暂停内购活动成功信封（**标准 ApiResult**，{@code ApiResult.ok({status})}，
 * ActivityController:2314-2315）。data 恒 1 键 status=受影响行数（int，通常 1）。
 * 证据：{@code ActivityCreateService.suspendActivity}（:905-914）affected=activitiesMapper.update(...set status='pending')、out.put("status", affected)。
 * 前置：status='active' 且处于进行中窗口（非「员工与亲友开始时间均 >now」且非「员工与亲友结束时间均 <now」；空时间按 0 比较）。
 * 副作用：UPDATE employee_purchase_activities.status='pending'（lambdaUpdate.set）。
 * @Activated(routeAlias="employeepurchase.activity.suspend")。
 */
@Schema(name = "ActivitySuspendSuccessEnvelope")
public class ActivitySuspendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "暂停结果（恒 1 键）")
	public ActivitySuspendDataDoc data;

	@Schema(name = "ActivitySuspendData")
	public static class ActivitySuspendDataDoc {

		@Schema(description = "受影响行数（UPDATE 命中数，成功通常 1；非 boolean）", example = "1")
		public Integer status;
	}
}