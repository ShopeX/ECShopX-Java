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
 * 仅 OpenAPI 文档；创建成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * TranscriptsController.createTranscript）。data 恒 8 键，证据：{@code TranscriptCreateService.create}（@Transactional）：
 * transcript_id/transcript_name/company_id/template_name/transcript_status/created/updated/evaluate_items。
 * transcript_status 响应归一（transcriptStatusForResponse）：存 ""/null → false；"on" → true；其余原样字符串。
 * evaluate_items 为本次入库的考评项目行（prop_id/transcript_id/company_id/prop_name/prop_unit），未传/空 → []。
 * created/updated 为 Unix 秒（Integer）。
 * @Activated(routeAlias="transcript.create")。
 */
@Schema(name = "FormTranscriptCreateSuccessEnvelope")
public class FormTranscriptCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建成绩单（恒 8 键）")
	public FormTranscriptCreateDataDoc data;

	@Schema(name = "FormTranscriptCreateData")
	public static class FormTranscriptCreateDataDoc {

		@Schema(description = "成绩单主键 ID（自增）", example = "1")
		public Long transcript_id;

		@Schema(description = "成绩单名称", example = "期末成绩单")
		public String transcript_name;

		@Schema(description = "公司 ID（来自 JWT）", example = "1")
		public Long company_id;

		@Schema(description = "小程序模板名", example = "default")
		public String template_name;

		@Schema(
				description = "状态（响应归一：存 \"\"/null → false；\"on\" → true；其余原样字符串）",
				example = "true")
		public Object transcript_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764500000")
		public Integer updated;

		@ArraySchema(
				schema = @Schema(implementation = FormTranscriptCreateEvaluateItemRowDoc.class),
				arraySchema = @Schema(description = "本次入库的考评项目行（未传/空 evaluateItems → []）"))
		public List<FormTranscriptCreateEvaluateItemRowDoc> evaluate_items;
	}

	@Schema(name = "FormTranscriptCreateEvaluateItemRow")
	public static class FormTranscriptCreateEvaluateItemRowDoc {

		@Schema(description = "考评项目主键 ID（自增）", example = "1")
		public Long prop_id;

		@Schema(description = "所属成绩单 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "考评项目名称", example = "语文")
		public String prop_name;

		@Schema(description = "考评项目单位（缺省空串）", example = "分")
		public String prop_unit;
	}
}