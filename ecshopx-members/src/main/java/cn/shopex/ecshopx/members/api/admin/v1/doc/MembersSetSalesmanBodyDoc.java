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
 * 仅 OpenAPI 文档；设置导购员请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.setMemberSalesman}（:971-1012）merged(query+body，body 覆盖)；
 * {@code AdminMemberSetMemberSalesmanService.setMemberSalesman}（:43-88）：
 * user_ids 必填（null/空白/非数组 → 422「会员id必填」；JSON 数组字符串 / 集合 / 对象数组，元素须为 {user_id} 对象，
 * user_id 正整数 long，标量数字元素/非法 → 422「会员id必填」）；salesman_id 必填 long（null/空白/非 long → 422「导购员必填」）。
 * distributor_id 仅 query 读取（null/空白 → null；非数字 → Long.MIN_VALUE 哨兵，匹配无行）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersSetSalesmanBody",
		description = "设置导购员请求体（user_ids/salesman_id 必填；distributor_id 走 query）")
public class MembersSetSalesmanBodyDoc {

	@Schema(
			description = "会员列表（必填；{user_id} 对象数组 [{\"user_id\":1},...] 或 JSON 数组字符串；元素 user_id 正整数 long；"
					+ "null/空白/非数组/标量数字元素/非法 → 422「会员id必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"user_id\":1},{\"user_id\":2}]")
	public Object user_ids;

	@Schema(
			description = "导购员 ID（必填 long；null/空白/非 long → 422「导购员必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long salesman_id;
}