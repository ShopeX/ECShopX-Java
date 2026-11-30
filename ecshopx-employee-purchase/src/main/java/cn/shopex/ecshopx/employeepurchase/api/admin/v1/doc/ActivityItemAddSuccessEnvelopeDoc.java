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
 * 仅 OpenAPI 文档；添加活动商品成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ActivityController:391-392）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ActivityCreateService.addActivityItems}（:617-619）out.put("status", true)。
 * 副作用（writeOneBatch @Transactional）：INSERT IGNORE employee_purchase_activity_items（activity_price=items.price、activity_store=items.store、limit_fee/limit_num/sort=0）
 * + INSERT IGNORE employee_purchase_activity_goods + 刷新分类 Redis；幂等（已存在跳过）。
 * @Activated(routeAlias="employeepurchase.activity.items.add")。
 */
@Schema(name = "ActivityItemAddSuccessEnvelope")
public class ActivityItemAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "添加结果（恒 1 键）")
	public ActivityItemAddDataDoc data;

	@Schema(name = "ActivityItemAddData")
	public static class ActivityItemAddDataDoc {

		@Schema(description = "固定 true（分支无命中也 true；INSERT IGNORE 幂等）", example = "true")
		public Boolean status;
	}
}