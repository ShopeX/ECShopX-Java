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
 * 仅 OpenAPI 文档；获取上传文件列表成功响应（**非标准 ApiResult**：controller 直接
 * {@code ResponseEntity.ok().body(Map.of("data", data))}，**无 code/msg 键**，UploadFileController.getUploadLists）。
 * data 恒 2 键 total_count/list，证据：{@code UploadeFileRepository.lists}：
 * WHERE company_id + file_type（缺省 member_info）+ supplier_id（supplier 操作员=operator_id，否则 0）
 * + merchant_id（merchant 操作员 JWT 注入）+ distributor_id/relation_id（非 0 时过滤）；ORDER BY created DESC；Page.of(page,pageSize)。
 * 行 = {@code getColumnNamesData}（20 键）经 {@code UploadFileService.getUploadLists} 变换：
 * stripErrorlogFromListItems（handle_message 为 Map 时移除 errorlog 键）；
 * coerceUploadListRowJsonTypes（id/company_id/operator_id/merchant_id 字符串转 Long）。
 * @Activated(routeAlias="espier.upload.list")。
 */
@Schema(name = "EspierUploadFilesListSuccessEnvelope")
public class EspierUploadFilesListSuccessEnvelopeDoc {

	@Schema(description = "分页结果（恒 2 键 total_count/list；本端点无 code/msg 外层）")
	public EspierUploadFilesListDataDoc data;

	@Schema(name = "EspierUploadFilesListData")
	public static class EspierUploadFilesListDataDoc {

		@Schema(description = "符合过滤条件的上传记录总数（不受分页影响）", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierUploadFilesListRowDoc.class),
				arraySchema = @Schema(description = "上传记录行数组（created 倒序；handle_message 已移除 errorlog）"))
		public List<EspierUploadFilesListRowDoc> list;
	}

	@Schema(name = "EspierUploadFilesListRow")
	public static class EspierUploadFilesListRowDoc {

		@Schema(description = "上传记录主键 ID（列表形态转 Long）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（列表形态转 Long）", example = "1")
		public Long company_id;

		@Schema(description = "操作员 ID（列表形态转 Long）", example = "1")
		public Long operator_id;

		@Schema(description = "供应商 ID（supplier 操作员为操作员 ID，否则 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "原始文件名（空白缺省 upload.xlsx）", example = "goods.xlsx")
		public String file_name;

		@Schema(description = "上传文件类型", example = "member_info")
		public String file_type;

		@Schema(description = "文件字节数（数字或字符串）", example = "10240")
		public Object file_size;

		@Schema(description = "文件大小格式化串（B/KB/MB，无空格）", example = "10KB")
		public String file_size_format;

		@Schema(description = "处理状态（wait/finish 等）", example = "finish")
		public String handle_status;

		@Schema(description = "已处理行数（数字或字符串）", example = "100")
		public Object handle_line_num;

		@Schema(description = "完成时间（Unix 秒；未完成 null）", nullable = true, example = "1764500100")
		public Long finish_time;

		@Schema(description = "完成时间格式化串（yyyy-MM-dd HH:mm:ss，Asia/Shanghai；未完成 null）", nullable = true, example = "2026-12-01 12:01:40")
		public String finish_date;

		@Schema(
				description = "处理消息（JSON 解码 Map；写入端固定键 successLine/errorLine/errorlog（EspierUploadFileAsyncRunner），"
						+ "**列表形态已移除 errorlog 键**，剩 successLine/errorLine；无消息 null）",
				nullable = true,
				example = "{\"successLine\":98,\"errorLine\":2}")
		public Object handle_message;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Integer created;

		@Schema(description = "创建时间格式化串（yyyy-MM-dd HH:mm:ss，Asia/Shanghai）", example = "2026-12-01 12:00:00")
		public String created_date;

		@Schema(description = "更新时间（Unix 秒）", example = "1764500100")
		public Integer updated;

		@Schema(description = "门店 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "关联 ID（条件键：relation_id 列存在时出现）", example = "0")
		public Long relation_id;

		@Schema(description = "剩余任务数", example = "0")
		public Integer left_job_num;

		@Schema(description = "商户 ID（列表形态转 Long）", example = "0")
		public Long merchant_id;
	}
}