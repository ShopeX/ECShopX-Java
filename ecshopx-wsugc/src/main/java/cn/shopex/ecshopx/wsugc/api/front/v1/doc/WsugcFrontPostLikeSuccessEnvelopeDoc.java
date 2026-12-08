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
 * 仅 OpenAPI 文档；笔记点赞成功信封（**标准 ApiResult**，wsugc front
 * PostController.likePost → FrontUgcPostLikeService.like）。
 *
 * <p>data 恒 2 键：**action**（like / unlike）与 **likes**（该笔记当前有效点赞总数）。
 *
 * <p>三态切换：无记录 → INSERT 并 like（送积分 + 插「赞了您的笔记」消息，均异常吞掉）；
 * 已赞 → disabled=true 并 unlike；曾取消 → disabled=false 并 like。
 *
 * <p>**副作用**：写 post_like；首次点赞送积分与消息；增减 Redis 点赞计数；
 * **回写 post.likes 为当前有效点赞数**（影响 0 行仅记日志）。
 */
@Schema(
		name = "WsugcFrontPostLikeSuccessEnvelope",
		description = "笔记点赞成功信封（标准 ApiResult；data={action,likes}）")
public class WsugcFrontPostLikeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞结果（恒 2 键）")
	public WsugcFrontPostLikeDataDoc data;

	@Schema(name = "WsugcFrontPostLikeData", description = "点赞结果（action/likes）")
	public static class WsugcFrontPostLikeDataDoc {

		@Schema(
				description = "本次动作（**like=点赞或重新点赞；unlike=取消点赞**）",
				example = "like",
				allowableValues = {"like", "unlike"})
		public String action;

		@Schema(description = "该笔记当前有效点赞总数（同步回写 post.likes）", example = "5")
		public Long likes;
	}
}
