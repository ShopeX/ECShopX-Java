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
 * 仅 OpenAPI 文档；创建图片标签请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。
 * **只提取 tag_id / tag_name / user_id 三键**（其余忽略）。
 *
 * <p>**tag_name 必填**（trim 后非空）；**tag_id 虽被提取但服务侧不读取**（本端点只新建）；
 * user_id 仅 local profile 下作会员兜底。
 */
@Schema(
		name = "WsugcFrontTagCreateBody",
		description = "创建图片标签请求体（tag_name 必填；tag_id 提取但不使用；local 下可带 user_id）")
public class WsugcFrontTagCreateBodyDoc {

	@Schema(
			description = "标签名称（**必填**；null 或 trim 后空白 → 嵌入 422「标签名称不能为空」；"
					+ "**全表同名已存在 → 422「同名标签已存在」（不限公司）**）",
			example = "穿搭")
	public Object tag_name;

	@Schema(description = "标签 ID（**被提取但服务侧不读取**，本端点只新建）", example = "0")
	public Object tag_id;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
			example = "102")
	public Object user_id;
}
