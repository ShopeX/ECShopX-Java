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
 * 仅 OpenAPI 文档；关注/取消关注成功信封（**标准 ApiResult**，wsugc front
 * FollowerController.createFollow → FrontUgcFollowerCreateService.create）。
 *
 * <p>data 恒 2 键：**action**（follow / unfollow）与 **followers**（该博主当前有效粉丝总数，long）。
 *
 * <p>三态切换：无记录 → INSERT 并 follow（插「关注了您」消息，异常吞掉）；
 * 已有未禁用 → disabled=true 并 unfollow；已有已禁用 → disabled=false 并 follow。
 *
 * <p>**副作用**：写 follower 表；首次关注插消息；增减 Redis 粉丝计数。
 */
@Schema(
		name = "WsugcFrontFollowerCreateSuccessEnvelope",
		description = "关注/取消关注成功信封（标准 ApiResult；data={action,followers}）")
public class WsugcFrontFollowerCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关注结果（恒 2 键）")
	public WsugcFrontFollowerCreateDataDoc data;

	@Schema(name = "WsugcFrontFollowerCreateData", description = "关注结果（action/followers）")
	public static class WsugcFrontFollowerCreateDataDoc {

		@Schema(
				description = "本次动作（**follow=关注或重新关注；unfollow=取消关注**）",
				example = "follow",
				allowableValues = {"follow", "unfollow"})
		public String action;

		@Schema(description = "该博主当前有效粉丝总数（disabled=false 计数）", example = "12")
		public Long followers;
	}
}
