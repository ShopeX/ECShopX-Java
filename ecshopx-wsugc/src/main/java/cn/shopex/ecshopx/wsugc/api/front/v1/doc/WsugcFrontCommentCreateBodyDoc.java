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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发表评论请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 请求先放 query/form 参数再 putAll(body)，
 * 即 **body 覆盖同名 query**；**非 JSON 请求只用 body**（ FlexibleBody 已折叠 form 参数）。
 *
 * <p>读取 post_id / content / parent_comment_id / reply_comment_id 四键；
 * **local profile 下额外允许 user_id 兜底**（此时 company_id 固定 1）。
 */
@Schema(
		name = "WsugcFrontCommentCreateBody",
		description = "发表评论请求体（post_id/content/parent_comment_id/reply_comment_id）")
public class WsugcFrontCommentCreateBodyDoc {

	@Schema(
			description = "笔记 ID（**必填**；宽松解析正整数，≤0 或非数字 → 嵌入 422「笔记id不能为空！」）",
			example = "8001")
	public Object post_id;

	@Schema(
			description = "评论内容（**必须是字符串**；非字符串/空 → 422「评论内容不能为空！」；"
					+ "**UTF-8 字节数 >15000 → 422「评论内容不超过500个汉字！」**）",
			example = "写得真好")
	public Object content;

	@Schema(
			description = "父评论 ID（可选；>0 时须存在且属于同一笔记，否则 422「父评论不存在」）",
			example = "0")
	public Object parent_comment_id;

	@Schema(
			description = "回复评论 ID（可选；**优先于 parent_comment_id**；>0 时须存在且同笔记，否则 422「回复的评论不存在」）",
			example = "0")
	public Object reply_comment_id;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**，此时 company_id 固定 1）",
			example = "102")
	public Object user_id;
}
