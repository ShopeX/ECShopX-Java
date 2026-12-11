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
 * 仅 OpenAPI 文档；文件导出下载成功信封（**标准 ApiResult**，{@code ApiResult.ok({csv_data,file_name})}，
 * ExportLogController.fileDown:135-138）。data 恒 2 键 csv_data + file_name。
 * 证据：{@code ExportLogFileDownService.fileDown}（:55-133）：export_log 行按 log_id+company_id+operator_id+supplier_id
 * （operator_type=supplier 时 supplier_id=operator_id，否则 0）匹配；file_url 为 HTTPS 且 host 属于当前
 * storage.driver 域名白名单 → RestTemplate 下载（默认 TLS，连接 10s/读取 120s），否则本地 root 相对路径读文件；
 * 均按 UTF-8 解码为完整文件文本。file_name = yyyyMMddHHmmss（系统时区当前时间）+ export_type + ".csv"。
 * 副作用：只读 DB + 远程 HTTPS 下载或本地文件读取；无写库。
 * @Activated(routeAlias="espier.export.file.down")。
 */
@Schema(name = "EspierExportLogFileDownSuccessEnvelope")
public class EspierExportLogFileDownSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "下载数据（恒 2 键 csv_data + file_name）")
	public EspierExportLogFileDownDataDoc data;

	@Schema(name = "EspierExportLogFileDownData")
	public static class EspierExportLogFileDownDataDoc {

		@Schema(
				description = "导出文件完整文本内容（UTF-8 解码；CSV 含 BOM 头；大文件整体读入内存返回）",
				example = "管理分类,商品名称,SPU编码\n默认分类,测试商品,SPU001\n")
		public String csv_data;

		@Schema(
				description = "下载文件名（yyyyMMddHHmmss + export_type + .csv；export_type 取自导出记录，如 items）",
				example = "20261201085500items.csv")
		public String file_name;
	}
}