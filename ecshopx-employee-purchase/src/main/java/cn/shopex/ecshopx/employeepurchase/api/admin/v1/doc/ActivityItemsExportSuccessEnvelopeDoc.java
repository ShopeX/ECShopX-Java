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
 * 仅 OpenAPI 文档；导出活动商品成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ActivityController:192 exportActivityItems）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code activityItemsExportFacadeService.submitExport(query)} 异步导出受理 → {@code Map.of("status", Boolean.TRUE)}。
 * 副作用：提交异步导出任务（非即时二进制下载；结果经导出中心异步产出）。
 * @Activated(routeAlias="employeepurchase.activity.items.export")。
 */
@Schema(name = "ActivityItemsExportSuccessEnvelope")
public class ActivityItemsExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（恒 1 键）")
	public ActivityItemsExportDataDoc data;

	@Schema(name = "ActivityItemsExportData")
	public static class ActivityItemsExportDataDoc {

		@Schema(description = "固定 true（异步导出已受理）", example = "true")
		public Boolean status;
	}
}