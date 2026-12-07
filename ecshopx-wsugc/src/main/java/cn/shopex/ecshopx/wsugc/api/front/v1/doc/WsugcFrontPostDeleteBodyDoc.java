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
 * 仅 OpenAPI 文档；删除笔记请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则**：JSON 与非 JSON 都是 body 覆盖同名 query/form；
 * **非 JSON 时还会把表单里重复/索引写法的 post_id 去重收集**：多个 → 数组，单个 → 标量（覆盖 body 值）。
 *
 * <p>post_id 支持**标量或数组**（数组即批量删除）；local profile 下额外允许 user_id 兜底。
 */
@Schema(
		name = "WsugcFrontPostDeleteBody",
		description = "删除笔记请求体（post_id 标量或数组；local 下可带 user_id）")
public class WsugcFrontPostDeleteBodyDoc {

	@Schema(
			description = "笔记 ID（**必填**；标量或数组；null/空串/空数组/非正/非数字 → 嵌入 422「post_id参数不能为空」；"
					+ "**数组即批量删除，任一非本人 → 422「此笔记{id}不属于您，不能删除」**）",
			example = "8001")
	public Object post_id;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**，company_id 固定 1）",
			example = "102")
	public Object user_id;
}
