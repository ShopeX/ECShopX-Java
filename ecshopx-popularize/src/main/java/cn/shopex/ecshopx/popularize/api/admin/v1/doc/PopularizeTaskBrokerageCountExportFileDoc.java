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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；任务佣金统计导出成功——文件结果（**裸 JSON {filedir,filename,url}，非 ApiResult**，
 * BrokerageController.exportTaskBrokerageCount:1019-1020）。
 * total&gt;0 时同步分批（500/批）生成 CSV 并上传，返回文件三元组；
 * 文件名 yyyyMMddHHmmss任务佣金统计（Asia/Shanghai）。DataPass 属性真值 → CSV 手机号脱敏。
 * 导出结果缺 filedir/filename/url → Resource「导出失败」嵌入 422。
 */
@Schema(name = "PopularizeTaskBrokerageCountExportFile")
public class PopularizeTaskBrokerageCountExportFileDoc {

	@Schema(description = "文件目录", example = "export/csv")
	public String filedir;

	@Schema(description = "文件名（yyyyMMddHHmmss任务佣金统计.csv）", example = "20231115061320任务佣金统计.csv")
	public String filename;

	@Schema(description = "文件下载 URL", example = "https://example.com/export/20231115061320任务佣金统计.csv")
	public String url;
}