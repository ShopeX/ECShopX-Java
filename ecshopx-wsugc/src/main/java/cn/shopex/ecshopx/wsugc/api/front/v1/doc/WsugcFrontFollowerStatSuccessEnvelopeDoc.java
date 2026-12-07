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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；粉丝统计成功信封（**标准 ApiResult**，wsugc front
 * FollowerController.getFollowerStat → FrontUgcFollowerStatService.buildStat）。
 *
 * <p>data 恒 9 键。统计主体 targetUserId：query user_id 非空且非 "0" 时用其值（解析失败回落 JWT 会员），
 * 否则用 JWT 会员；company_id 取 claims（≤0 归 1）。
 *
 * <p>**userInfo 双形态**：微信资料缺失或白名单键全缺 → **空数组 []**；否则对象（**只保留 nickname/user_id/headimgurl/unionid 中存在的键**）。
 *
 * <p>**draft_post 三形态**：query user_id 缺失/空串/非正/不等于 JWT 会员 → **[]**；
 * 命中且有草稿 → **{post_id,title,cover}**（最新一条）；命中但无草稿 → **{total_count,list:[]}**。
 *
 * <p>副作用：无（只读 SELECT + Redis 关注状态 + 会员微信资料）。
 */
@Schema(
		name = "WsugcFrontFollowerStatSuccessEnvelope",
		description = "粉丝统计成功信封（标准 ApiResult；data 恒 9 键）")
public class WsugcFrontFollowerStatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计数据（恒 9 键）")
	public WsugcFrontFollowerStatDataDoc data;

	@Schema(name = "WsugcFrontFollowerStatData", description = "粉丝统计（9 键）")
	public static class WsugcFrontFollowerStatDataDoc {

		@Schema(description = "粉丝数（被关注关系，disabled=false）", example = "12")
		public Long followers;

		@Schema(description = "关注数（我关注的人，disabled=false）", example = "8")
		public Long idols;

		@Schema(description = "获赞数（该用户未删除笔记收到的有效点赞总数）", example = "36")
		public Long likes;

		@Schema(
				description = "用户资料（**缺失 → 空数组 []**；否则仅 nickname/user_id/headimgurl/unionid 中存在的键）",
				oneOf = {WsugcFrontFollowerStatUserInfoDoc.class, List.class})
		public Object userInfo;

		@Schema(description = "已发布笔记数（is_draft=0 且未删除，按 claims 公司过滤）", example = "5")
		public Long post_all_nums;

		@Schema(description = "未读消息数（to_user_id=主体 且 has_read=false）", example = "2")
		public Long unread_nums;

		@Schema(
				description = "是否互相关注（**键名 mutal_follow，原拼写**；双向有效关注 → 1）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer mutal_follow;

		@Schema(
				description = "我是否已关注该主体（**Redis 关注哈希优先，回落 DB**；0/1）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer follow_status;

		@Schema(
				description = "草稿信息（**三形态**：[] / {post_id,title,cover} / {total_count,list:[]}）",
				oneOf = {
					WsugcFrontFollowerStatDraftPostDoc.class,
					WsugcFrontFollowerStatDraftEmptyDoc.class,
					List.class
				})
		public Object draft_post;
	}

	@Schema(name = "WsugcFrontFollowerStatUserInfo", description = "用户资料（白名单键，存在才输出）")
	public static class WsugcFrontFollowerStatUserInfoDoc {

		@Schema(description = "昵称", example = "张三")
		public String nickname;

		@Schema(description = "会员 ID", example = "102")
		public Long user_id;

		@Schema(description = "头像", example = "https://cdn.example.com/a.png")
		public String headimgurl;

		@Schema(description = "微信 unionid", example = "oUNION1234567890")
		public String unionid;
	}

	@Schema(name = "WsugcFrontFollowerStatDraftPost", description = "最新草稿（3 键）")
	public static class WsugcFrontFollowerStatDraftPostDoc {

		@Schema(description = "草稿笔记 ID（post_id 倒序取最新）", example = "8010")
		public Long post_id;

		@Schema(description = "标题（可 null）", example = "未完成的笔记", nullable = true)
		public String title;

		@Schema(description = "封面（可 null）", example = "", nullable = true)
		public String cover;
	}

	@Schema(name = "WsugcFrontFollowerStatDraftEmpty", description = "无草稿时的包装（2 键）")
	public static class WsugcFrontFollowerStatDraftEmptyDoc {

		@Schema(description = "草稿总数（此形态下为 0）", example = "0")
		public Long total_count;

		@Schema(description = "**恒空数组**")
		public List<Object> list;
	}
}
