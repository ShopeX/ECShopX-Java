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
 * 仅 OpenAPI 文档；取消导购任务成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用（@Transactional）：UPDATE salesperson_task SET disabled=DISABLED、updated=now（task_id+company；
 * 0 行 → 422「未查询到更新数据」；>1 行 → 422「数据异常」回滚）。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.task.cancel")。
 */
@Schema(name = "SalespersonTaskCancelSuccessEnvelope")
public class SalespersonTaskCancelSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonTaskCancelDataDoc data;

	@Schema(name = "SalespersonTaskCancelData")
	public static class SalespersonTaskCancelDataDoc {

		@Schema(description = "取消成功，恒 true", example = "true")
		public Boolean status;
	}
}
