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
 * 仅 OpenAPI 文档；发表评论成功信封（**标准 ApiResult**，wsugc front
 * CommentController.createComment → FrontUgcCommentCreateService.create）。
 *
 * <p>data = 回读评论行 **23 键 + message = 24 键**。
 * **多个 ID/计数字段是十进制字符串**（comment_id/user_id/reply_user_id/likes/p_order/enable/company_id），
 * post_id/parent_comment_id/reply_comment_id/status/created/updated 为数值，disabled 为 0/1 整数。
 *
 * <p>**message 三态**：status=1「发表评论成功」；status=4「评论违规」；否则「评论等待管理员审核」。
 * status 由微信文本安全检测决定（pass→1、risky→4、其它/未开启/异常→0）。
 *
 * <p>**副作用**：INSERT comment；status=1 且非回复时送积分、插入回复消息；
 * 写 Redis 评论计数；调用微信 msg_sec_check（开启内容检测时）。
 */
@Schema(
		name = "WsugcFrontCommentCreateSuccessEnvelope",
		description = "发表评论成功信封（标准 ApiResult；data 24 键，含 message）")
public class WsugcFrontCommentCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "评论行与结果文案（24 键）")
	public WsugcFrontCommentCreateDataDoc data;

	@Schema(name = "WsugcFrontCommentCreateData", description = "评论行（23 键）+ message")
	public static class WsugcFrontCommentCreateDataDoc {

		@Schema(description = "评论 ID（**十进制字符串**）", example = "9001")
		public String comment_id;

		@Schema(description = "笔记 ID（数值）", example = "8001")
		public Long post_id;

		@Schema(description = "评论人会员 ID（**十进制字符串**）", example = "102")
		public String user_id;

		@Schema(description = "父评论 ID（数值；无 → 0）", example = "0")
		public Long parent_comment_id;

		@Schema(description = "回复评论 ID（数值；无 → 0）", example = "0")
		public Long reply_comment_id;

		@Schema(description = "被回复人会员 ID（**十进制字符串**；顶层评论为笔记作者）", example = "101")
		public String reply_user_id;

		@Schema(description = "评论内容", example = "写得真好")
		public String content;

		@Schema(description = "点赞数（**字符串**；空 → \"0\"）", example = "0")
		public String likes;

		@Schema(description = "客户端 IP（X-Forwarded-For 首段优先）", example = "203.0.113.9")
		public String ip;

		@Schema(description = "省份（新建时为 null）", example = "", nullable = true)
		public String province;

		@Schema(description = "城市（新建时为 null）", example = "", nullable = true)
		public String city;

		@Schema(description = "区县（新建时为 null）", example = "", nullable = true)
		public String district;

		@Schema(description = "排序（**字符串**；新建恒 \"0\"）", example = "0")
		public String p_order;

		@Schema(
				description = "审核状态（数值；**本端点只会是 0 待审核 / 1 通过 / 4 违规**）",
				example = "1",
				allowableValues = {"0", "1", "4"})
		public Integer status;

		@Schema(description = "上架状态（**字符串**；新建恒 \"1\"）", example = "1")
		public String enable;

		@Schema(description = "是否禁用（**0/1 整数**；新建恒 0）", example = "0")
		public Integer disabled;

		@Schema(description = "公司 ID（**十进制字符串**）", example = "38")
		public String company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "机器审核时间（**0/null 归一为 null**）", example = "0", nullable = true)
		public Long ai_verify_time;

		@Schema(description = "人工审核时间（**0/null 归一为 null**）", example = "0", nullable = true)
		public Long manual_verify_time;

		@Schema(description = "机器拒绝原因（新建为 null）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "人工拒绝原因（新建为 null）", example = "", nullable = true)
		public String manual_refuse_reason;

		@Schema(
				description = "结果文案（status=1 发表评论成功 / 4 评论违规 / 其它 评论等待管理员审核）",
				example = "发表评论成功",
				allowableValues = {"发表评论成功", "评论违规", "评论等待管理员审核"})
		public String message;
	}
}
