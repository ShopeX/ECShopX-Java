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
 * 仅 OpenAPI 文档；删除评论成功信封（**标准 ApiResult**，wsugc front
 * CommentController.deleteComment → FrontUgcCommentDeleteService.deleteByMember）。
 *
 * <p>data = 软删后回读的评论行 **恒 23 键**（与发表评论同构，但**没有 message 键**）；
 * **disabled 恒 1**，updated 为本次删除时间；多个 ID/计数为十进制字符串。
 *
 * <p>归属校验：按 (user_id, company_id, comment_id, disabled=false) 查，**只能删自己的评论**。
 *
 * <p>**副作用**：UPDATE comment.disabled=true + updated；减少 Redis 评论计数。
 */
@Schema(
		name = "WsugcFrontCommentDeleteSuccessEnvelope",
		description = "删除评论成功信封（标准 ApiResult；data 恒 23 键，disabled=1）")
public class WsugcFrontCommentDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除后回读的评论行（23 键）")
	public WsugcFrontCommentDeleteDataDoc data;

	@Schema(name = "WsugcFrontCommentDeleteData", description = "删除后回读的评论行（恒 23 键，disabled=1）")
	public static class WsugcFrontCommentDeleteDataDoc {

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

		@Schema(description = "是否禁用（**0/1 整数**；**本端点成功后恒 1**）", example = "0")
		public Integer disabled;

		@Schema(description = "公司 ID（**十进制字符串**）", example = "38")
		public String company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；**本次删除时间**）", example = "1765123200")
		public Integer updated;

		@Schema(description = "机器审核时间（**0/null 归一为 null**）", example = "0", nullable = true)
		public Long ai_verify_time;

		@Schema(description = "人工审核时间（**0/null 归一为 null**）", example = "0", nullable = true)
		public Long manual_verify_time;

		@Schema(description = "机器拒绝原因（新建为 null）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "人工拒绝原因（新建为 null）", example = "", nullable = true)
		public String manual_refuse_reason;
	}
}
