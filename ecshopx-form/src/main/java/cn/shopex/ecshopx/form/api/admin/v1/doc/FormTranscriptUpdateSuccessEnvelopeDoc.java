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

package cn.shopex.ecshopx.form.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * TranscriptsController.updateTranscript）。data 恒 8 键，证据：{@code TranscriptUpdateService.update}（@Transactional）：
 * transcript_id/transcript_name/company_id/template_name/transcript_status（库内原始字符串，含未设时的 "off"）/
 * created/updated（Unix 秒，updated 刷新）/evaluate_items（本次差量同步后保留/新增/更新的行数组，5 键；全部删除 → []）。
 * 主行不存在 → 422「transcriptId为{X}的成绩单不存在」；跨租户 → 422「无权访问该成绩单」（ECX-10912）。
 * @Activated(routeAlias="transcript.update")。
 */
@Schema(name = "FormTranscriptUpdateSuccessEnvelope")
public class FormTranscriptUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后成绩单（恒 8 键）")
	public FormTranscriptUpdateDataDoc data;

	@Schema(name = "FormTranscriptUpdateData")
	public static class FormTranscriptUpdateDataDoc {

		@Schema(description = "成绩单主键 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "成绩单名称", example = "期末成绩单")
		public String transcript_name;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "小程序模板名", example = "default")
		public String template_name;

		@Schema(description = "状态（库内原始字符串；请求未设 transcript_status 时为 \"off\"）", example = "on")
		public String transcript_status;

		@Schema(description = "创建时间（Unix 秒，不变）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，本次刷新）", example = "1764500100")
		public Integer updated;

		@ArraySchema(
				schema = @Schema(implementation = FormTranscriptUpdateEvaluateItemRowDoc.class),
				arraySchema = @Schema(description = "差量同步后的考评项目行（更新/新增的行；被删除的行不出现；全删 → []）"))
		public List<FormTranscriptUpdateEvaluateItemRowDoc> evaluate_items;
	}

	@Schema(name = "FormTranscriptUpdateEvaluateItemRow")
	public static class FormTranscriptUpdateEvaluateItemRowDoc {

		@Schema(description = "考评项目主键 ID", example = "1")
		public Long prop_id;

		@Schema(description = "所属成绩单 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "考评项目名称", example = "语文")
		public String prop_name;

		@Schema(description = "考评项目单位（null → 空串）", example = "分")
		public String prop_unit;
	}
}