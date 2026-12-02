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
 * 仅 OpenAPI 文档；绑定导购关系请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.bindUserSalespersonRel}（:1052-1140）merged(query+body，body 覆盖)：
 * users 必填（null/空白 → 422「用户必选」；须为 JSON 数组字符串，元素整数或数字字符串，否则 422「用户id格式错误」）；
 * salesperson_id 必填（null/空白 → 422「导购员必选」；非 long → 422「导购员id格式错误」）；
 * distributor_id 可选（**仅当 merged 值 unset/空白/0/false 时取 query 值**；非 long → 422「分销商id格式错误」）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersBindSalespersonBody",
		description = "绑定导购关系请求体（users/salesperson_id 必填；distributor_id 可选 query 回退）")
public class MembersBindSalespersonBodyDoc {

	@Schema(
			description = "用户 ID 列表（必填；JSON 数组字符串，元素整数或数字字符串，如 \"[1,2,3]\"；空 → 422「用户必选」；非数组/非法元素 → 422「用户id格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2,3]")
	public String users;

	@Schema(
			description = "导购员 ID（必填；long；空 → 422「导购员必选」；非 long → 422「导购员id格式错误」；不存在 → 422「导购员不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long salesperson_id;

	@Schema(
			description = "分销商/门店 ID（可选；仅当 body/query merged 值 unset/空白/0/false 时取 query 值作导购归属校验；非 long → 422「分销商id格式错误」）",
			example = "0")
	public Long distributor_id;
}