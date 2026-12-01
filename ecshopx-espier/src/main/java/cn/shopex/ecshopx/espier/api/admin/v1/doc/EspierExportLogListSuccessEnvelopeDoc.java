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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取文件导出列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * ExportLogController.getExportLogList:89-91）。data 恒 2 键 total_count + list（记录行 15 键）。
 * 证据：{@code ExportLogListService.getExportLogList}（:44-77）selectCount/selectPage → toListRow；按 created DESC；
 * 过滤 company_id+operator_id+supplier_id（operator_type=supplier 时 supplier_id=operator_id，否则 0）+
 * export_type（query 缺失 → IS NULL； present → 精确匹配）。total=0 → list=[]。
 * 副作用：只读分页查询。@Activated(routeAlias="espier.export.loglist")。
 */
@Schema(name = "EspierExportLogListSuccessEnvelope")
public class EspierExportLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public EspierExportLogListDataDoc data;

	@Schema(name = "EspierExportLogListData")
	public static class EspierExportLogListDataDoc {

		@Schema(description = "记录总数（selectCount）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierExportLogListRowDoc.class),
				arraySchema = @Schema(description = "导出记录行数组（按 created DESC；空则 []）"))
		public List<EspierExportLogListRowDoc> list;
	}
}