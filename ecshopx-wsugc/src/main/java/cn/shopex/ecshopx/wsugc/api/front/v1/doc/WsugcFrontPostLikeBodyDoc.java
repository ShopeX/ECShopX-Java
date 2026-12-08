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
 * 仅 OpenAPI 文档；笔记点赞请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。
 *
 * <p>读取 post_id（必填正整数）；local profile 下额外允许 user_id 兜底（company 固定 1）。
 * **切换语义**：首次 → like；已赞 → unlike；曾取消 → 重新 like。
 */
@Schema(
		name = "WsugcFrontPostLikeBody",
		description = "笔记点赞请求体（post_id；local 下可带 user_id）")
public class WsugcFrontPostLikeBodyDoc {

	@Schema(
			description = "笔记 ID（**必填**；键缺失或解析 ≤0 → 嵌入 422「笔记id不能为空！」；查无 → 422「关联数据不存在」）",
			example = "8001")
	public Object post_id;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**，company_id 固定 1）",
			example = "102")
	public Object user_id;
}
