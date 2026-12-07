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
 * 仅 OpenAPI 文档；笔记收藏成功信封（**标准 ApiResult**，wsugc front
 * PostController.favoritePost → FrontUgcPostFavoriteService.favorite）。
 *
 * <p>data 恒 2 键：**action**（favorite / unfavorite）与 **likes**。
 * **注意 likes 实际是该笔记的「有效收藏总数」**（沿用点赞接口的键名，非点赞数）。
 *
 * <p>三态切换：无记录 → INSERT 并 favorite（送积分 + 插「收藏了您的笔记」消息，均异常吞掉）；
 * 已收藏 → disabled=true 并 unfavorite；曾取消 → disabled=false 并 favorite。
 *
 * <p>**副作用**：写 post_favorite；首次收藏送积分与消息；增减 Redis 收藏计数。
 */
@Schema(
		name = "WsugcFrontPostFavoriteSuccessEnvelope",
		description = "笔记收藏成功信封（标准 ApiResult；data={action,likes}，likes 为收藏总数）")
public class WsugcFrontPostFavoriteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "收藏结果（恒 2 键）")
	public WsugcFrontPostFavoriteDataDoc data;

	@Schema(name = "WsugcFrontPostFavoriteData", description = "收藏结果（action/likes）")
	public static class WsugcFrontPostFavoriteDataDoc {

		@Schema(
				description = "本次动作（**favorite=收藏或重新收藏；unfavorite=取消收藏**）",
				example = "favorite",
				allowableValues = {"favorite", "unfavorite"})
		public String action;

		@Schema(
				description = "**该笔记当前有效收藏总数**（键名沿用 likes，实际统计 post_favorite disabled=false）",
				example = "2")
		public Long likes;
	}
}
