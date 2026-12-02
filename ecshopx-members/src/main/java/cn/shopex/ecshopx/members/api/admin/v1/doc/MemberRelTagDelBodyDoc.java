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
 * 仅 OpenAPI 文档；删除会员标签关联请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.tagsRelUserDel}（:313-331）merged(query+body，body 覆盖)：
 * user_id 空选择 → 422「请选择会员」；tag_id 空选择 → 422「请选择标签」。
 * {@code MemberTagsRelUserService.tagsRelUserDel}（:51-59）：tag_id="crm" → 422「标签不能关闭」；
 * user_id/tag_id 均按**单标量** long 解析（parseSingleUserIdScalar/parseSingleTagIdScalar，非法 → 422 格式错误）→ delRelMemberTag。
 * company_id 由 DualJwtSupport 注入（缺失 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberRelTagDelBody",
		description = "删除会员标签关联请求体（user_id/tag_id 均必填，单标量）")
public class MemberRelTagDelBodyDoc {

	@Schema(
			description = "会员 ID（必填单标量 long；空选择 → 422「请选择会员」；非法 → 422 格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long user_id;

	@Schema(
			description = "标签 ID（必填单标量 long；空选择 → 422「请选择标签」；\"crm\" → 422「标签不能关闭」；非法 → 422 格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long tag_id;
}