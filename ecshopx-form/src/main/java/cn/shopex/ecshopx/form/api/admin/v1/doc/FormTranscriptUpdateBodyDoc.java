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
 * 仅 OpenAPI 文档；更新成绩单请求体（{@code @FlexibleBody(required=false) Map}，PATCH 差量语义）。
 * 证据：{@code TranscriptsController.updateTranscript}：mergeInputLikeFlexibleResolver（JSON 时 query/form + body 合并，body 覆盖；
 * 非 JSON 取 form 映射）；company_id/transcript_id 由 JWT/path 注入覆盖。
 * {@code TranscriptUpdateService.update}（@Transactional）：transcript_name/template_name 键存在且非 null 才更新；
 * **transcript_status 未设/null → 存 "off"**（与 create 的 "" 不同；Boolean/Number 归一 on/""；其余原样）；
 * **evaluateItems 实际必填**（键缺失/null → BadRequest「缺少 evaluateItems，无法更新考评项」；非数组 → 「evaluateItems 须为数组」；
 * 类级 badRequest=NONE → 真实 HTTP 400）。行差量同步：truthy prop_id（非 0/false/空白）→ 按 company+transcript+prop_id 定位更新
 * （不存在 → 422「propid为{X}的属性不存在」；非数字 → 400「prop_id 格式无效」）；无 prop_id → prop_name 必需（缺失整行跳过）新增；
 * 旧属性 prop_id 不在新列表 → 删除；prop_name 重复 → 422「考评项目名称不能重复！」。
 */
@Schema(
		name = "FormTranscriptUpdateBody",
		description = "更新成绩单请求体（evaluateItems 实际必填；transcript_name/template_name/transcript_status 可选差量）")
public class FormTranscriptUpdateBodyDoc {

	@Schema(description = "成绩单名称（可选；键存在且非 null 才更新）", example = "期末成绩单")
	public String transcript_name;

	@Schema(description = "小程序模板名（可选；键存在且非 null 才更新）", example = "default")
	public String template_name;

	@Schema(
			description = "状态（可选；**未设/null → 存 \"off\"**；Boolean true/Number 非 0 → \"on\"，false/0 → \"\"；其余值原样存字符串）",
			example = "on")
	public Object transcript_status;

	@ArraySchema(
			schema = @Schema(implementation = FormTranscriptUpdateEvaluateItemDoc.class),
			arraySchema =
					@Schema(description = "考评项目全量列表（**实际必填**，缺失/null → 真实 400「缺少 evaluateItems，无法更新考评项」；"
							+ "须为数组；差量同步：带 truthy prop_id 的行更新，无 prop_id 的行新增，旧属性不在列表则删除；空数组 → 删除全部旧属性）"))
	public List<FormTranscriptUpdateEvaluateItemDoc> evaluateItems;

	@Schema(name = "FormTranscriptUpdateEvaluateItem")
	public static class FormTranscriptUpdateEvaluateItemDoc {

		@Schema(
				description = "考评项目 ID（可选；truthy（非 0/false/空白）时按 company+transcript+prop_id 定位更新，"
						+ "不存在 → 422「propid为{X}的属性不存在」，非数字 → 真实 400「prop_id 格式无效」；缺省/0 → 按新增处理）",
				example = "1")
		public Object prop_id;

		@Schema(
				description = "考评项目名称（新增行必需，缺失整行跳过；更新行可选（键存在且非 null 才改）；同成绩单内重复 → 422「考评项目名称不能重复！」）",
				example = "语文")
		public String prop_name;

		@Schema(description = "考评项目单位（可选；新增缺省 \"\"；更新时键存在即生效，null → \"\"）", example = "分")
		public String prop_unit;
	}
}