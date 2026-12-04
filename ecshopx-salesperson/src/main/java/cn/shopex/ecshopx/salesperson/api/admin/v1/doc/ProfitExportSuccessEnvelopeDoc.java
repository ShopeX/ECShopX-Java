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
 * 仅 OpenAPI 文档；导出分润信息成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * data 恒 1 键 status=true（任务已受理）。副作用：**job:10 ExportFileJob**（非 local profile → ASYNC Redis slow 队列；
 * local profile → SYNC 当前请求内同步导出）；payload：type（trim 小写或 null）/company_id/**operator_id=distributor_id 参数值（实现如此）**；
 * filter{date（缺省当月 yyyyMM **固定 Asia/Shanghai**）,profit_user_type 原样}。结果见导出记录。GET 不触发 @ShopLog。
 * @Activated(routeAlias="profit.export")。
 */
@Schema(name = "ProfitExportSuccessEnvelope")
public class ProfitExportSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public ProfitExportDataDoc data;

	@Schema(name = "ProfitExportData")
	public static class ProfitExportDataDoc {

		@Schema(description = "任务已受理，恒 true", example = "true")
		public Boolean status;
	}
}
