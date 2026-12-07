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
 * 仅 OpenAPI 文档；关注/取消关注请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。
 *
 * <p>**user_id 是被关注的博主 ID（键必须存在）**；粉丝 ID 取自 claims（local 下可用 follower_user_id 兜底）。
 *
 * <p>**切换语义**：同一 (博主, 粉丝) 首次 → follow；已关注 → unfollow；曾取消 → 重新 follow。
 */
@Schema(
		name = "WsugcFrontFollowerCreateBody",
		description = "关注/取消关注请求体（user_id=博主；local 下可带 follower_user_id）")
public class WsugcFrontFollowerCreateBodyDoc {

	@Schema(
			description = "**被关注的博主会员 ID**（**键必须存在**，缺失 → 嵌入 400「缺少必填字段: user_id」；"
					+ "等于自己 → 422「不能关注自己！」；解析为 0 时不报错但会建立 user_id=0 的关系）",
			example = "101")
	public Object user_id;

	@Schema(
			description = "粉丝会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**，company_id 固定 1）",
			example = "102")
	public Object follower_user_id;
}
