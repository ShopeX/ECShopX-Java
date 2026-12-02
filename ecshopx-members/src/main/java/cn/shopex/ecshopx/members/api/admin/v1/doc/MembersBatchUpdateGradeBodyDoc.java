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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量更新等级请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.updateGrade}（:958-989）merged(query+body，body 覆盖)；
 * {@code AdminMemberBatchUpdateGradeService.updateGrade}（:57-143）：
 * user_ids 必填（null/空白串/空列表/空集合 → 422「未指定用户」；须为对象数组或 JSON 数组字符串，元素对象，否则 422「用户id格式错误」；
 * 每元素 user_id 必填 long，否则 422「会员 id 必填」）；grade_id 必填 long（否则 422「会员等级必填」）；remarks 可选（操作日志备注）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersBatchUpdateGradeBody",
		description = "批量更新等级请求体（user_ids/grade_id 必填；remarks 可选）")
public class MembersBatchUpdateGradeBodyDoc {

	@Schema(
			description = "用户列表（必填；对象数组 [{user_id:1},...] 或 JSON 数组字符串；空 → 422「未指定用户」；非对象数组 → 422「用户id格式错误」；"
					+ "元素 user_id 必填 long，否则 422「会员 id 必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"user_id\":1},{\"user_id\":2}]")
	public Object user_ids;

	@Schema(
			description = "目标会员等级 ID（必填 long；null/空白/非 long → 422「会员等级必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "2")
	public Long grade_id;

	@Schema(
			description = "备注（可选；写入操作日志 remarks；缺省空串）",
			example = "批量升级")
	public String remarks;
}