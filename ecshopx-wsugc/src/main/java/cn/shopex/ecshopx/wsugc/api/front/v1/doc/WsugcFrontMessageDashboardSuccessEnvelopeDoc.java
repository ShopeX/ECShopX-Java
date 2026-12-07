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
 * 仅 OpenAPI 文档；消息桌面成功信封（**标准 ApiResult**，wsugc front
 * MessageController.getMessageDashboard → FrontUgcMessageDashboardService.buildMessageDashboard）。
 *
 * <p>data 恒 2 键：**dashboard_info 恒 null**（占位键），**message_info 恒 5 元素**，
 * 顺序固定 system → reply → like → favoritePost → followerUser。
 *
 * <p>每元素 3 键 {type, unread_nums, recent_message}；recent_message 恒 2 键 {total_count, list}，
 * **list 最多 1 条**（该类型 created 最新一条；无消息 → []），消息行恒 11 键。
 *
 * <p>统计口径：company_id 取 claims（≤0 归 1）+ to_user_id=当前会员；unread 为 has_read=false 计数。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "WsugcFrontMessageDashboardSuccessEnvelope",
		description = "消息桌面成功信封（标准 ApiResult；data 2 键，message_info 恒 5 元素）")
public class WsugcFrontMessageDashboardSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "消息桌面数据（恒 2 键）")
	public WsugcFrontMessageDashboardDataDoc data;

	@Schema(name = "WsugcFrontMessageDashboardData", description = "消息桌面数据（dashboard_info/message_info）")
	public static class WsugcFrontMessageDashboardDataDoc {

		@Schema(description = "**恒 null 的占位键**（当前实现未填充）", nullable = true, example = "")
		public Object dashboard_info;

		@Schema(description = "按类型分组的消息概览（**恒 5 元素，顺序固定**）")
		@ArraySchema(
				arraySchema = @Schema(description = "类型分组（system/reply/like/favoritePost/followerUser）"),
				schema = @Schema(implementation = WsugcFrontMessageDashboardGroupDoc.class))
		public List<WsugcFrontMessageDashboardGroupDoc> message_info;
	}

	@Schema(name = "WsugcFrontMessageDashboardGroup", description = "类型分组（3 键）")
	public static class WsugcFrontMessageDashboardGroupDoc {

		@Schema(
				description = "消息类型（固定顺序：system/reply/like/favoritePost/followerUser）",
				example = "reply",
				allowableValues = {"system", "reply", "like", "favoritePost", "followerUser"})
		public String type;

		@Schema(description = "未读数（has_read=false）", example = "2")
		public Integer unread_nums;

		@Schema(description = "最近消息（恒 2 键 total_count/list）")
		public WsugcFrontMessageDashboardRecentDoc recent_message;
	}

	@Schema(name = "WsugcFrontMessageDashboardRecent", description = "最近消息（total_count/list）")
	public static class WsugcFrontMessageDashboardRecentDoc {

		@Schema(description = "该类型消息总数", example = "5")
		public Integer total_count;

		@Schema(description = "**最多 1 条**（created 最新；无消息 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "消息行"),
				schema = @Schema(implementation = WsugcFrontMessageDashboardRowDoc.class))
		public List<WsugcFrontMessageDashboardRowDoc> list;
	}

	@Schema(name = "WsugcFrontMessageDashboardRow", description = "消息行（恒 11 键）")
	public static class WsugcFrontMessageDashboardRowDoc {

		@Schema(description = "消息 ID（**十进制字符串**）", example = "7001")
		public String message_id;

		@Schema(description = "发送方昵称（可 null）", example = "张三", nullable = true)
		public String from_nickname;

		@Schema(description = "发送方会员 ID（**字符串**；null → \"0\"）", example = "102")
		public String from_user_id;

		@Schema(description = "接收方昵称（可 null）", example = "李四", nullable = true)
		public String to_nickname;

		@Schema(description = "接收方会员 ID（**字符串**；null → \"0\"）", example = "101")
		public String to_user_id;

		@Schema(description = "消息标题（可 null）", example = "回复了您", nullable = true)
		public String title;

		@Schema(description = "消息内容（可 null）", example = "写得真好", nullable = true)
		public String content;

		@Schema(description = "消息类型", example = "reply")
		public String type;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1765123200")
		public Integer created;

		@Schema(description = "创建日期 MM-dd（JVM 默认时区；≤0 → 空串）", example = "12-07")
		public String created_text;

		@Schema(
				description = "相对时间文本（刚刚 / N分钟前 / HH:mm / 昨天HH:mm / 前天HH:mm / N天前 / MM-dd / yyyy-MM-dd；≤0 → 空串）",
				example = "5分钟前")
		public String created_moment;
	}
}
