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
 * 仅 OpenAPI 文档；更新活动商品价格库存等成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ActivityController:550-551）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ActivityCreateService.updateActivityItems}（:747-749）out.put("status", true)。
 * 副作用：UPDATE employee_purchase_activity_items（命中补丁字段；all+shelf_status 时按 goods_id 整 SPU，否则按 item_id）；shelf_status 补丁时刷新分类 Redis。
 * @Activated(routeAlias="employeepurchase.activity.items.update")。
 */
@Schema(name = "ActivityItemUpdateSuccessEnvelope")
public class ActivityItemUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public ActivityItemUpdateDataDoc data;

	@Schema(name = "ActivityItemUpdateData")
	public static class ActivityItemUpdateDataDoc {

		@Schema(description = "固定 true（UPDATE 命中 0 行也 true）", example = "true")
		public Boolean status;
	}
}