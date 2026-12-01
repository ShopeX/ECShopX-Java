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
 * 仅 OpenAPI 文档；创建成绩单请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code TranscriptsController.createTranscript}：mergeInputLikeFlexibleResolver——
 * application/json 时 query/form + body 合并（body 覆盖）；非 JSON 时取 FlexibleBody 解析的 form 映射。
 * transcript_name/template_name 必填非空白（isNonBlankParam），否则 BadRequestException「成绩单名称必填！」/「模板必填」
 * （携带嵌入码 411，但类级 @DingoResponse 仅 resource=DINGO、badRequest=NONE → **真实 HTTP 400** 标准 ApiResult，嵌入码被忽略）。
 * {@code TranscriptCreateService.create}：transcript_status 未设/null → ""；Boolean → on/""；Number ≠0 → on；其余原样字符串；
 * evaluateItems 须为非空 List 才处理，元素须为 Map 且 prop_name 非 null（否则跳过该行）；prop_unit 缺省 ""；
 * 同成绩单 prop_name 重复 → ResourceException「考评项目名称不能重复！」（200+422）。
 * company_id 由 Operator JWT 注入并覆盖请求值（非请求字段）。
 */
@Schema(
		name = "FormTranscriptCreateBody",
		description = "创建成绩单请求体（transcript_name/template_name 必填；transcript_status/evaluateItems 可选）")
public class FormTranscriptCreateBodyDoc {

	@Schema(
			description = "成绩单名称（必填非空白，否则真实 HTTP 400「成绩单名称必填！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "期末成绩单")
	public String transcript_name;

	@Schema(
			description = "小程序模板名（必填非空白，否则真实 HTTP 400「模板必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "default")
	public String template_name;

	@Schema(
			description = "状态（可选；未设/null → 存 \"\"；Boolean true/Number 非 0 → \"on\"，false/0 → \"\"；其余值原样存字符串）",
			example = "on")
	public Object transcript_status;

	@ArraySchema(
			schema = @Schema(implementation = FormTranscriptCreateEvaluateItemDoc.class),
			arraySchema =
					@Schema(description = "考评项目列表（可选；须为非空数组才处理；非对象元素/缺 prop_name 的行被跳过；prop_name 同成绩单内不可重复）"))
	public List<FormTranscriptCreateEvaluateItemDoc> evaluateItems;

	@Schema(name = "FormTranscriptCreateEvaluateItem")
	public static class FormTranscriptCreateEvaluateItemDoc {

		@Schema(
				description = "考评项目名称（行内必需；null/缺失则整行跳过；重复 → 200+422「考评项目名称不能重复！」）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "语文")
		public String prop_name;

		@Schema(description = "考评项目单位（可选；缺省空串）", example = "分")
		public String prop_unit;
	}
}