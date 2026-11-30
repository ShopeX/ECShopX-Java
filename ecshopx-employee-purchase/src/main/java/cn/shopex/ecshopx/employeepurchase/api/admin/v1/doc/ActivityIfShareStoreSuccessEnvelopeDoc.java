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
 * 仅 OpenAPI 文档；设置活动是否共享库存成功信封（**标准 ApiResult**，{@code ApiResult.ok({status})}，
 * ActivityController:1382-1383）。data 恒 1 键 status=受影响行数（int；1 翻转成功，0 非数字活动ID/已是目标值/无匹配，幂等）。
 * 证据：{@code ActivityCreateService.seIfShareStore}（:835-853）非数字 activity_id → out.put("status",0)；
 * 否则 affected=activitiesMapper.update(...条件翻转 if_share_store)、out.put("status", affected)。
 * 副作用：UPDATE employee_purchase_activities.if_share_store（仅当前为 null 或相反值时命中；lambdaUpdate.set）。
 * @Activated(routeAlias="employeepurchase.activity.if_share_store.set")。
 */
@Schema(name = "ActivityIfShareStoreSuccessEnvelope")
public class ActivityIfShareStoreSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public ActivityIfShareStoreDataDoc data;

	@Schema(name = "ActivityIfShareStoreData")
	public static class ActivityIfShareStoreDataDoc {

		@Schema(description = "受影响行数（1 翻转成功；0 非数字活动ID/已是目标值/无匹配，幂等仍成功；非 boolean）", example = "1")
		public Integer status;
	}
}