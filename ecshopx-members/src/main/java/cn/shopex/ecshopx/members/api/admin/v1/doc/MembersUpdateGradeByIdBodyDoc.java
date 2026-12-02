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
 * 仅 OpenAPI 文档；更新等级（单会员）请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.updateGradeById}（:927-959）merged(query+body，body 覆盖)；
 * {@code AdminMemberUpdateGradeByIdService.updateGradeById}（:46-122）：
 * user_id 必填正整数（parseUserIdFilter：null/空白/非正/非整数/小数 → 422「更新的用户不存在！」）；
 * grade_id 必填 long（parseGradeId：null/空白/非 long → 422「会员等级必填」）；
 * remarks 可选（操作日志备注）；old_grade_id 可选（操作日志 oldData）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersUpdateGradeByIdBody",
		description = "更新等级（单会员）请求体（user_id/grade_id 必填；remarks/old_grade_id 可选日志）")
public class MembersUpdateGradeByIdBodyDoc {

	@Schema(
			description = "会员 user_id（必填正整数；null/空白/非正/非整数/小数 → 422「更新的用户不存在！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long user_id;

	@Schema(
			description = "目标会员等级 ID（必填 long；null/空白/非 long → 422「会员等级必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "2")
	public Long grade_id;

	@Schema(
			description = "备注（可选；写入操作日志 remarks；缺省空串）",
			example = "升级")
	public String remarks;

	@Schema(
			description = "原等级 ID（可选；写入操作日志 oldData；缺省空串）",
			example = "1")
	public Long old_grade_id;
}