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
 * 仅 OpenAPI 文档；关联会员标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.tagsRelUser}（:316-336）merged(query+body，body 覆盖)：
 * user_ids 空选择 → 422「请选择会员」；tag_ids 空选择 → 422「请选择标签」。
 * {@code MemberTagsRelUserService.tagsRelUser}（:77-102）三分支：双数组 → 笛卡尔积批量关联；
 * user 标量 + tag 列表/逗号串 → 按会员替换关联；user 数组 + tag 标量 → 按标签批量关联。
 * 正整数去重；非法标量 → 422（会员/标签参数格式错误）。
 * company_id 由 DualJwtSupport 注入（缺失 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberRelTagBody",
		description = "关联会员标签请求体（user_ids/tag_ids 均必填；标量或数组）")
public class MemberRelTagBodyDoc {

	@Schema(
			description = "会员 ID（必填；标量 long 或数组 [1,2]，正整数去重；空选择 → 422「请选择会员」；标量非法 → 422 格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2,3]")
	public Object user_ids;

	@Schema(
			description = "标签 ID（必填；标量 long / 数组 [1,2] / 逗号串 \"1,2\"，正整数去重；空选择 → 422「请选择标签」；非法 → 422「标签参数格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2]")
	public Object tag_ids;
}