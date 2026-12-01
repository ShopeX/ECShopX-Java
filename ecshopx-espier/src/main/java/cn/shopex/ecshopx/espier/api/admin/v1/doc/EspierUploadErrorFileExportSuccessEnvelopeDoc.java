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
 * 仅 OpenAPI 文档；上传文件执行后错误信息成功响应（**非标准 ApiResult**：controller 直接
 * {@code ResponseEntity.ok().body(Map.of("data", payload))}，**无 code/msg 键**，UploadFileController.exportUploadErrorFile）。
 * data 恒 2 键，证据：{@code UploadFileService.buildErrorExportSuccessShapedResponse}：
 * name 固定 "error.xlsx"；file 为 data URL（前缀 data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,）。
 * 内容来源（{@code exportUploadErrorFile}）：按 routeId+companyId 查上传记录，handle_message.errorlog 非空时重建 xlsx
 * 并 best-effort PUT 到 uploadFileError/{routeId}/error.xlsx，再 GET 该对象；
 * **存储读取失败/内容为空 → file 为固定 HTML 占位 "&lt;!DOCTYPE html&gt;&lt;html&gt;&lt;body&gt;404 Not Found&lt;/body&gt;&lt;/html&gt;"
 * 的 base64（仍用 xlsx MIME 前缀，HTTP 200 形态不变）**。
 * @Activated(routeAlias="espier.upload.error.export")。
 */
@Schema(name = "EspierUploadErrorFileExportSuccessEnvelope")
public class EspierUploadErrorFileExportSuccessEnvelopeDoc {

	@Schema(description = "错误文件下载载荷（恒 2 键 name/file；本端点无 code/msg 外层）")
	public EspierUploadErrorFileExportDataDoc data;

	@Schema(name = "EspierUploadErrorFileExportData")
	public static class EspierUploadErrorFileExportDataDoc {

		@Schema(description = "文件名（固定 error.xlsx）", example = "error.xlsx")
		public String name;

		@Schema(
				description = "文件 data URL（xlsx MIME 前缀 + base64）；正常为错误信息 xlsx 字节；"
						+ "存储读取失败/内容为空时为固定 HTML 404 占位内容的 base64（前缀不变）",
				example = "data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQ...")
		public String file;
	}
}