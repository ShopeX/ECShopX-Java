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
import java.util.Map;
import java.util.List;

/**
 * 仅 OpenAPI 文档；消息详情成功信封（**标准 ApiResult**，wsugc front
 * MessageController.getMessageDetail → FrontUgcMessageDetailService.buildMessageDetail）。
 *
 * <p>data 恒 1 键 message_info，**三形态**：
 * <ul>
 *   <li>**null** —— message_id 缺省/空白/非数字，或按 (company_id, message_id) 查无</li>
 *   <li>**原始列 16 键** —— message_id 解析为 0 且查到行（不做展示格式化）</li>
 *   <li>**格式化 18 键 + 条件嵌入** —— 正常情形（键按字母序）</li>
 * </ul>
 *
 * <p>格式化行的条件嵌入：**from_userInfo**（from_user_id≠0 时；会员信息存在则按白名单裁剪，
 * 否则原样透传微信资料）、**postInfo**（post_id≠0 且笔记存在）、**commentInfo**（comment_id≠0 且评论存在）。
 * **本端点 filterTopType=null**，故不做 system 文案改写、也不追加 mutal_follow。
 *
 * <p>副作用：无（只读 SELECT + 会员资料；**不标记已读**）。
 */
@Schema(
		name = "WsugcFrontMessageDetailSuccessEnvelope",
		description = "消息详情成功信封（标准 ApiResult；data.message_info 为对象或 null）")
public class WsugcFrontMessageDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情包装（恒 1 键）")
	public WsugcFrontMessageDetailDataDoc data;

	@Schema(name = "WsugcFrontMessageDetailData", description = "详情包装（message_info）")
	public static class WsugcFrontMessageDetailDataDoc {

		@Schema(
				description = "消息详情（**查无/非法 → null**；message_id=0 命中 → 原始列 16 键；否则格式化 18 键 + 条件嵌入）",
				oneOf = {WsugcFrontMessageDetailRowDoc.class, WsugcFrontMessageDetailRawRowDoc.class},
				nullable = true)
		public Object message_info;
	}

	@Schema(
			name = "WsugcFrontMessageDetailRow",
			description = "格式化消息行（18 固定键 + 条件 from_userInfo/postInfo/commentInfo）")
	public static class WsugcFrontMessageDetailRowDoc {

		@Schema(description = "消息 ID（**字符串**）", example = "7001")
		public String message_id;

		@Schema(description = "发送方昵称（可 null）", example = "张三", nullable = true)
		public String from_nickname;

		@Schema(description = "发送方会员 ID（**字符串**；null → \"0\"）", example = "102")
		public String from_user_id;

		@Schema(description = "接收方昵称（可 null）", example = "李四", nullable = true)
		public String to_nickname;

		@Schema(description = "接收方会员 ID（**字符串**；null → \"0\"）", example = "101")
		public String to_user_id;

		@Schema(description = "标题（可 null）", example = "回复了您", nullable = true)
		public String title;

		@Schema(description = "内容（可 null）", example = "写得真好", nullable = true)
		public String content;

		@Schema(description = "消息类型", example = "reply")
		public String type;

		@Schema(description = "子类型（可 null）", example = "replyComment", nullable = true)
		public String sub_type;

		@Schema(description = "来源（数值）", example = "1")
		public Integer source;

		@Schema(description = "关联笔记 ID（可 null）", example = "8001", nullable = true)
		public Long post_id;

		@Schema(description = "关联评论 ID（可 null）", example = "9001", nullable = true)
		public Long comment_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1765123200")
		public Integer updated;

		@Schema(description = "是否已读（布尔）", example = "false")
		public Boolean hasread;

		@Schema(description = "创建日期 yyyy-MM-dd（≤0 → 空串）", example = "2026-12-07")
		public String created_text;

		@Schema(description = "相对时间文本（刚刚 / N分钟前 / HH:mm / 昨天HH:mm / …）", example = "5分钟前")
		public String created_moment;

		@Schema(
				description = "**条件键（from_user_id≠0）**：发送方资料（会员信息存在 → 仅 username/avatar/headimgurl/nickname/user_id 中存在的键；否则原样微信资料）",
				example = "{\"nickname\":\"张三\",\"user_id\":102}")
		public Map<String, Object> from_userInfo;

		@Schema(
				description = "**条件键（post_id≠0 且笔记存在）**：笔记详情嵌入（postToSnakeMap 42 键 + 语言覆盖 + "
						+ "user_id_auth=\"\" + created_text/status_text/userInfo 等展示派生键；键集随笔记服务）",
				example = "{\"post_id\":8001,\"title\":\"示例笔记\",\"status\":1,\"status_text\":\"审核通过\"}")
		public Map<String, Object> postInfo;

		@Schema(
				description = "**条件键（comment_id≠0 且评论存在）**：评论详情嵌入（评论主行同构 + like_status=0 + child）",
				example = "{\"comment_id\":9001,\"content\":\"写得真好\",\"like_status\":0,\"child\":[]}")
		public Map<String, Object> commentInfo;

		@Schema(
				description = "**条件键（仅消息列表 type=followerUser 时出现）**：是否互相关注（0/1）；"
						+ "消息详情端点不输出该键",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer mutal_follow;
	}

	@Schema(
			name = "WsugcFrontMessageDetailRawRow",
			description = "原始列消息行（**仅 message_id=0 命中时**，16 键，无展示派生）")
	public static class WsugcFrontMessageDetailRawRowDoc {

		@Schema(description = "消息 ID（字符串；null → \"0\"）", example = "0")
		public String message_id;

		@Schema(description = "标题（可 null）", example = "", nullable = true)
		public String title;

		@Schema(description = "内容（可 null）", example = "", nullable = true)
		public String content;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "0")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "0")
		public Integer updated;

		@Schema(description = "发送方会员 ID（字符串；null → \"0\"）", example = "0")
		public String from_user_id;

		@Schema(description = "发送方昵称（可 null）", example = "", nullable = true)
		public String from_nickname;

		@Schema(description = "接收方会员 ID（字符串；null → \"0\"）", example = "0")
		public String to_user_id;

		@Schema(description = "接收方昵称（可 null）", example = "", nullable = true)
		public String to_nickname;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否已读（布尔）", example = "false")
		public Boolean hasread;

		@Schema(description = "来源（数值）", example = "1")
		public Integer source;

		@Schema(description = "消息类型", example = "system")
		public String type;

		@Schema(description = "子类型（可 null）", example = "", nullable = true)
		public String sub_type;

		@Schema(description = "关联评论 ID（可 null）", example = "0", nullable = true)
		public Long comment_id;

		@Schema(description = "关联笔记 ID（可 null）", example = "0", nullable = true)
		public Long post_id;
	}
}
