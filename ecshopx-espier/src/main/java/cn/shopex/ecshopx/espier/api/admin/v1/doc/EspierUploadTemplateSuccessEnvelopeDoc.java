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
 * 仅 OpenAPI 文档；获取上传文件模版成功响应（**非标准 ApiResult**：controller 直接
 * {@code ResponseEntity.ok().body(Map.of("data", inner))}，**无 code/msg 键**，UploadFileController.exportUploadTemplate）。
 * data 恒 2 键，证据：{@code UploadFileService.exportUploadTemplate}：
 * name = 请求 file_name + ".xlsx"；file = data URL（前缀 data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,）。
 * 模板字节由 {@code EspierUploadTemplateXlsxBuilder.buildTemplateBytes} 按处理器 UploadHeaderTitle（表头/必填列）
 * + 可选示例行/文本列（EspierUploadTemplateExtension；distributor_info 缺省文本列「经营开始时间/经营结束时间」）内存生成；
 * 生成失败 → ResourceException「模板生成失败」（422）。
 * supplier 操作员请求 normal_goods 时归一为 supplier_goods；employee_purchase 两类型表头随活动 if_share_store 动态。
 * @Activated(routeAlias="espier.upload.template.export")。
 */
@Schema(name = "EspierUploadTemplateSuccessEnvelope")
public class EspierUploadTemplateSuccessEnvelopeDoc {

	@Schema(description = "模板下载载荷（恒 2 键 name/file；本端点无 code/msg 外层）")
	public EspierUploadTemplateDataDoc data;

	@Schema(name = "EspierUploadTemplateData")
	public static class EspierUploadTemplateDataDoc {

		@Schema(description = "文件名（请求 file_name + \".xlsx\"）", example = "goods_template.xlsx")
		public String name;

		@Schema(
				description = "模板文件 data URL（xlsx MIME 前缀 + base64；表头按 file_type 处理器模板生成）",
				example = "data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQ...")
		public String file;
	}
}