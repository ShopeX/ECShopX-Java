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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出POS账号成功响应。
 * 证据：{@code PosStoreAccountController.export}（:104-112）直接返回
 * {@code Map.of("data", Map.of("status", true))}——**原始 {data:{status:true}}，
 * 无 ApiResult code/msg 外层**（produces=application/json）。
 * 前置：仅 operator_type=admin（否则 403 嵌入「仅超级管理员可导出账号」）。
 * 副作用：异步导出任务入队（EXPORT_FILE_JOB，Redis dispatch，slow 队列，平台默认重试）；
 * 任务 CSV 含解密明文密码列（csvRows:93，仅 admin 可触发）。
 */
@Schema(
		name = "CompanysPosAccountExportSuccessEnvelope",
		description = "导出受理成功（原始 {data:{status:true}}，无 code/msg 外层）")
public class CompanysPosAccountExportSuccessEnvelopeDoc {

	@Schema(description = "受理结果（恒 1 键 status；本响应无 code/msg 外层）")
	public CompanysPosAccountExportDataDoc data;

	@Schema(name = "CompanysPosAccountExportData")
	public static class CompanysPosAccountExportDataDoc {

		@Schema(description = "固定 true（异步任务已入队，不代表导出完成）", example = "true")
		public Boolean status;
	}
}