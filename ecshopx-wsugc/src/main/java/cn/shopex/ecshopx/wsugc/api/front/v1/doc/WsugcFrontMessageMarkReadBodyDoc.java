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
 * 仅 OpenAPI 文档；设置已读请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。
 *
 * <p>读取 type（必填）；local profile 下额外允许 user_id 兜底。
 */
@Schema(
		name = "WsugcFrontMessageMarkReadBody",
		description = "设置已读请求体（type；local 下可带 user_id）")
public class WsugcFrontMessageMarkReadBodyDoc {

	@Schema(
			description = "消息类型（**必填**；trim 后空白 → 嵌入 400「消息类型type不能为空」；"
					+ "**按该类型批量置已读，不限 company**）",
			example = "reply",
			allowableValues = {"system", "reply", "like", "favoritePost", "followerUser"})
	public Object type;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
			example = "102")
	public Object user_id;
}
