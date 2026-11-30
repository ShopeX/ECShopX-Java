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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分账单明细导出成功信封。**无 ApiResult code/msg 包装**：
 * 控制器直接返回 {@code Map.of("data", Map.of("status", true))}，顶层仅 data 一键。
 */
@Schema(name = "ChinaumsDivisionDetailExportSuccessEnvelope")
public class ChinaumsDivisionDetailExportSuccessEnvelopeDoc {

	@Schema(description = "导出受理结果（单键 status）")
	public ChinaumsDivisionDetailExportDataDoc data;

	@Schema(name = "ChinaumsDivisionDetailExportData")
	public static class ChinaumsDivisionDetailExportDataDoc {

		@Schema(description = "受理成功恒为 true（文件异步生成，不在本响应返回）", example = "true")
		public Boolean status;
	}
}