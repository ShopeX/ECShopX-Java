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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改导购任务成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用（@Transactional）：UPDATE salesperson_task（**disabled 重置 ACTIVE**、updated=now；updateById；0 行 → 422）
 * + 关联全删重建（use_all=true 不建）。**selectById 不带 company 条件（跨公司可改，实现怪癖）**。PUT 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.task.update")。
 */
@Schema(name = "SalespersonTaskUpdateSuccessEnvelope")
public class SalespersonTaskUpdateSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonTaskUpdateDataDoc data;

	@Schema(name = "SalespersonTaskUpdateData")
	public static class SalespersonTaskUpdateDataDoc {

		@Schema(description = "修改成功，恒 true", example = "true")
		public Boolean status;
	}
}
