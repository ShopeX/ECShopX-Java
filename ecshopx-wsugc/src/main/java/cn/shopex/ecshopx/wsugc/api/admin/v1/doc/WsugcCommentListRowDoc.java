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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表行（键 ksort）。全量 23 行键 + created 相对时间覆盖 + created_text/nickname/headimgurl/status_text/userInfo + content_lang/reply_nickname 条件键（同评论详情 enrichment）。
 */
@Schema(name = "WsugcCommentListRow")
public class WsugcCommentListRowDoc {

	@Schema(description = "AI 拒绝原因")
	public Object ai_refuse_reason;

	@Schema(description = "AI 审核时间秒")
	public Object ai_verify_time;

	@Schema(description = "市")
	public Object city;

	@Schema(description = "评论 id", example = "101")
	public Object comment_id;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "评论内容（null→空串；可被语言切片覆盖）", example = "好物推荐")
	public Object content;

	@Schema(description = "创建时间（**覆盖为相对时间文本**，同评论详情）", example = "刚刚")
	public Object created;

	@Schema(description = "创建时间文本（created>0）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "是否禁用")
	public Object disabled;

	@Schema(description = "区")
	public Object district;

	@Schema(description = "是否启用")
	public Object enable;

	@Schema(description = "微信头像（无 → 空串）", example = "")
	public Object headimgurl;

	@Schema(description = "评论 IP")
	public Object ip;

	@Schema(description = "点赞数（null→字符串0）", example = "0")
	public Object likes;

	@Schema(description = "人工拒绝原因")
	public Object manual_refuse_reason;

	@Schema(description = "人工审核时间秒")
	public Object manual_verify_time;

	@Schema(description = "微信昵称（无 → 空串）", example = "用户A")
	public Object nickname;

	@Schema(description = "排序")
	public Object p_order;

	@Schema(description = "父评论 id")
	public Object parent_comment_id;

	@Schema(description = "帖子 id", example = "10")
	public Object post_id;

	@Schema(description = "省")
	public Object province;

	@Schema(description = "被回复评论 id")
	public Object reply_comment_id;

	@Schema(description = "被回复用户 id")
	public Object reply_user_id;

	@Schema(description = "状态", example = "1")
	public Object status;

	@Schema(description = "状态文案（5 枚举映射）", example = "审核通过")
	public Object status_text;

	@Schema(description = "更新时间秒")
	public Object updated;

	@Schema(description = "评论用户 id", example = "1001")
	public Object user_id;

	@Schema(description = "content 语言切片（条件键：请求语言有非空译文才出现）", example = "{\"zh-CN\":\"好物推荐\"}")
	public java.util.Map<String, String> content_lang;

	@Schema(description = "被回复人昵称（条件键：reply_user_id>0）", example = "用户B")
	public String reply_nickname;

	@Schema(description = "评论用户信息（同评论详情 userInfo：members+info+占位+nickanme/headimgurl；无会员行 → 4 键）")
	public WsugcCommentDetailUserInfoDoc userInfo;
}
