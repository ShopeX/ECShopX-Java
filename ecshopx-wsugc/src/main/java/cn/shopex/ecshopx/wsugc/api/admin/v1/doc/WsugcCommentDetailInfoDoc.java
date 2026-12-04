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
 * 仅 OpenAPI 文档；评论详情 comment_info（命中行；键按字母序 ksort）。基础 9 键 + created 相对时间覆盖 + created_text/nickname/headimgurl/status_text/userInfo + content_lang/reply_nickname 条件键。
 */
@Schema(name = "WsugcCommentDetailInfo")
public class WsugcCommentDetailInfoDoc {

	@Schema(description = "评论 id", example = "101")
	public Object comment_id;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "评论内容（null→空串；可被语言切片覆盖）", example = "好物推荐")
	public Object content;

	@Schema(description = "创建时间（**被覆盖为相对时间文本**：刚刚/N分钟前/HH:mm/昨天HH:mm/前天HH:mm/N天前/MM-dd/yyyy-MM-dd；≤0 → 空串）", example = "刚刚")
	public Object created;

	@Schema(description = "创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才出现）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "微信头像（无 → 空串）", example = "")
	public Object headimgurl;

	@Schema(description = "点赞数（null→字符串0）", example = "0")
	public Object likes;

	@Schema(description = "微信昵称（无 → 空串）", example = "用户A")
	public Object nickname;

	@Schema(description = "帖子 id", example = "10")
	public Object post_id;

	@Schema(description = "被回复用户 id")
	public Object reply_user_id;

	@Schema(description = "状态", example = "1")
	public Object status;

	@Schema(description = "状态文案（0 待审核/1 审核通过/2 机器拒绝/3 待人工审核/4 人工拒绝；其他空串）", example = "审核通过")
	public Object status_text;

	@Schema(description = "评论用户 id", example = "1001")
	public Object user_id;

	@Schema(description = "content 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"好物推荐\"}")
	public java.util.Map<String, String> content_lang;

	@Schema(description = "被回复人昵称（条件键：reply_user_id>0 才出现；无 → 空串）", example = "用户B")
	public String reply_nickname;

	@Schema(description = "评论用户信息（键集见 WsugcCommentDetailUserInfo；无会员行 → 4 键）")
	public WsugcCommentDetailUserInfoDoc userInfo;
}
