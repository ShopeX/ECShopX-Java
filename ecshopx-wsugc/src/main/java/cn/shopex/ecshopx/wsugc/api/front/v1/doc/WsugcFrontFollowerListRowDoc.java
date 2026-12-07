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
 * 仅 OpenAPI 文档；关注/粉丝列表行（FrontUgcFollowerListService.buildList，**恒 4 键**）。
 *
 * <p>user_type=user 列出「我关注的人」（取 follower_user_id）；否则列出「我的粉丝」（取 user_id）。
 * 对端 memberUserId>0 → 取微信昵称/头像（**查不到 nickname 直接抛 422「用户信息不完整」**）；
 * 对端为 0 → 用官方账号展示配置（official.nickname / official.headerimgurl），user_id 输出 0。
 *
 * <p>mutal_follow（**原拼写，非 mutual**）：双向都存在有效关注关系时为 1，否则 0。
 */
@Schema(name = "WsugcFrontFollowerListRow", description = "关注/粉丝列表行（恒 4 键）")
public class WsugcFrontFollowerListRowDoc {

	@Schema(description = "对端会员 ID（官方账号行为 0）", example = "103")
	public Long user_id;

	@Schema(description = "昵称（微信昵称；官方账号取 official.nickname；无 → 空串）", example = "王五")
	public String nickname;

	@Schema(description = "头像（微信头像；官方账号取 official.headerimgurl；无 → 空串）", example = "https://cdn.example.com/a.png")
	public String headimgurl;

	@Schema(
			description = "是否互相关注（**键名为 mutal_follow，原拼写**；双向有效关注 → 1，否则 0）",
			example = "1",
			allowableValues = {"0", "1"})
	public Integer mutal_follow;
}
