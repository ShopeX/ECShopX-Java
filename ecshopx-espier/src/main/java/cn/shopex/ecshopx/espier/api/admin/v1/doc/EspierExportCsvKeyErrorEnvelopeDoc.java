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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出会话 key 不存在信封（HTTP 仍 200，**非标准 ApiResult**，无外层 code/msg 键）。
 * 证据：{@code ExportDataController.exportCsvData}（:57-61）r.isKeyError() →
 * {@code Map.of("data", Map.of("message","key error","status_code",500))}；
 * {@code ExportCsvDataService.exportCsvData}（:54-59）Redis export_key:{key} 缺失/空白 → keyError。
 */
@Schema(
		name = "EspierExportCsvKeyErrorEnvelope",
		description = "导出会话 key 不存在（HTTP 200，data.message=key error、data.status_code=500；无外层 code/msg）")
public class EspierExportCsvKeyErrorEnvelopeDoc {

	@Schema(description = "错误详情")
	public EspierExportCsvKeyErrorDataDoc data;

	@Schema(name = "EspierExportCsvKeyErrorData")
	public static class EspierExportCsvKeyErrorDataDoc {

		@Schema(description = "错误文案，固定 key error（Redis export_key:{key} 缺失/空白/已过期）", example = "key error")
		public String message;

		@Schema(description = "嵌入状态码，固定 500（HTTP 仍为 200）", example = "500")
		public Integer status_code;
	}
}