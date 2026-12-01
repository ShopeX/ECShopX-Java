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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建用户成绩单请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UserTranscriptsController.createUserTranscript}：mergeInputLikeFlexibleResolver（JSON 时 query/form + body 合并，
 * body 覆盖；非 JSON 取 form 映射）；user_id/transcript_id/transcript_name 必填非空白（isNonBlankParam），
 * 否则 BadRequestException「参数缺失：user_id」/「参数缺失：transcript_id」/「参数缺失：transcript_name」
 * （类级 DINGO_422 → HTTP 200 + data.status_code=422）。
 * {@code UserTranscriptCreateService.create}（@Transactional）：user_id/transcript_id 经 toLong（非数字 → NumberFormatException
 * 未捕获 → 真实 500）；shop_id 可选（键缺失/null/空白 → null，否则 toLong）；
 * indicator_details 可选（null → null；String 原样；Map/List JSON 序列化，失败 → 422「指标详情格式错误」；内部结构客户端自定义）。
 * company_id 由 Operator JWT 注入（非请求字段）。
 */
@Schema(
		name = "FormUserTranscriptCreateBody",
		description = "创建用户成绩单请求体（user_id/transcript_id/transcript_name 必填；shop_id/indicator_details 可选）")
public class FormUserTranscriptCreateBodyDoc {

	@Schema(
			description = "用户 ID（必填非空白，否则嵌入 422「参数缺失：user_id」；须可解析为 long，非数字 → 真实 500）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1001")
	public String user_id;

	@Schema(
			description = "成绩单 ID（必填非空白，否则嵌入 422「参数缺失：transcript_id」；须可解析为 long，非数字 → 真实 500）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String transcript_id;

	@Schema(
			description = "成绩单名称（必填非空白，否则嵌入 422「参数缺失：transcript_name」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "期末成绩单")
	public String transcript_name;

	@Schema(description = "门店 ID（可选；键缺失/null/空白 → 存 null；否则须可解析为 long）", example = "0")
	public String shop_id;

	@Schema(
			description = "指标详情（可选；内部结构客户端自定义透传：String 原样存、Map/List JSON 序列化；序列化失败 → 嵌入 422「指标详情格式错误」）",
			example = "[]")
	public Object indicator_details;
}