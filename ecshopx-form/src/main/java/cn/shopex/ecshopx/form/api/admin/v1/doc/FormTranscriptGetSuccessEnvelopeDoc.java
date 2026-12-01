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
 * 仅 OpenAPI 文档；获取成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * TranscriptsController.getTranscript）。data 恒 8 键，证据：{@code TranscriptGetService.getInfo}：
 * 按 company_id + transcript_id 查主行（不存在 → 200+422「transcriptId为{X}的成绩单不存在」）；
 * transcript_id/transcript_name/company_id/template_name/transcript_status/created/updated/indicators。
 * **transcript_status 为库内原始字符串**（""/"on"/其它，详情不做 create 那样的布尔归一）；
 * **indicators**（非 evaluate_items）为考评项目行数组：prop_id/transcript_id/company_id/prop_name/prop_unit（null → ""）。
 * 副作用：无（只读）。
 * @Activated(routeAlias="transcript.detail")。
 */
@Schema(name = "FormTranscriptGetSuccessEnvelope")
public class FormTranscriptGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "成绩单详情（恒 8 键）")
	public FormTranscriptGetDataDoc data;

	@Schema(name = "FormTranscriptGetData")
	public static class FormTranscriptGetDataDoc {

		@Schema(description = "成绩单主键 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "成绩单名称", example = "期末成绩单")
		public String transcript_name;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "小程序模板名", example = "default")
		public String template_name;

		@Schema(
				description = "状态（库内原始字符串：\"\" 禁用 / \"on\" 启用 / 其它写入值；详情不做布尔归一）",
				example = "on")
		public String transcript_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可空）", nullable = true, example = "1764500000")
		public Integer updated;

		@ArraySchema(
				schema = @Schema(implementation = FormTranscriptGetIndicatorRowDoc.class),
				arraySchema = @Schema(description = "考评项目行数组（键名 indicators；无项目 → []）"))
		public List<FormTranscriptGetIndicatorRowDoc> indicators;
	}

	@Schema(name = "FormTranscriptGetIndicatorRow")
	public static class FormTranscriptGetIndicatorRowDoc {

		@Schema(description = "考评项目主键 ID", example = "1")
		public Long prop_id;

		@Schema(description = "所属成绩单 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "考评项目名称", example = "语文")
		public String prop_name;

		@Schema(description = "考评项目单位（库值 null → 空串）", example = "分")
		public String prop_unit;
	}
}