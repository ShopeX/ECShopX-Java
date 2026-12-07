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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；评论列表主行（commentToMainListRowMap 9 键 + 展示富化 + child）。
 *
 * <p>主查询过滤：post_id + **status=1 + enable=1 + disabled=false + company_id**，
 * parent_comment_id=0 取顶层，否则取该父评论的直接回复；排序 p_order 升序、created 倒序。
 *
 * <p>**匿名（无有效 JWT user_id）时 company_id 过滤值为 0**，通常查不到数据（local profile 例外，固定 1）。
 *
 * <p>富化：created 改相对时间文本、created_text 为 yyyy-MM-dd HH:mm:ss（仅 created>0）、
 * nickname/headimgurl/userInfo（**注意拼写 nickanme**）、status_text、like_status、child（最多 2 条）。
 */
@Schema(name = "WsugcFrontCommentListRow", description = "评论主行（9 基础键 + 富化/条件键 + child）")
public class WsugcFrontCommentListRowDoc {

	@Schema(description = "评论 ID（数值）", example = "9001")
	public Long comment_id;

	@Schema(description = "笔记 ID", example = "8001")
	public Long post_id;

	@Schema(description = "评论人会员 ID", example = "102")
	public Long user_id;

	@Schema(description = "被回复人会员 ID（顶层评论为笔记作者）", example = "101")
	public Long reply_user_id;

	@Schema(description = "评论内容（多语言覆盖；null → 空串）", example = "写得真好")
	public String content;

	@Schema(description = "点赞数（**字符串**；null → \"0\"）", example = "3")
	public String likes;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(
			description = "创建时间（**相对时间文本**：刚刚 / N分钟前 / HH:mm / 昨天HH:mm / 前天HH:mm / N天前 / MM-dd / yyyy-MM-dd）",
			example = "昨天10:20")
	public String created;

	@Schema(description = "审核状态（**本端点只查 1**）", example = "1")
	public Integer status;

	@Schema(
			description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（JVM 默认时区；created>0 才有）",
			example = "2026-12-07 20:00:00")
	public String created_text;

	@Schema(description = "评论人微信昵称（无 → 空串）", example = "张三")
	public String nickname;

	@Schema(description = "评论人微信头像（无 → 空串）", example = "https://cdn.example.com/a.png")
	public String headimgurl;

	@Schema(description = "评论人信息（**恒 2 键 nickanme/headimgurl，注意 nickanme 拼写**）")
	public WsugcFrontCommentListUserInfoDoc userInfo;

	@Schema(description = "**条件键**：被回复人昵称（reply_user_id>0 才有）", example = "李四")
	public String reply_nickname;

	@Schema(
			description = "状态文案（0 待审核 / 1 审核通过 / 2 机器拒绝 / 3 待人工审核 / 4 人工拒绝；其它空串）",
			example = "审核通过")
	public String status_text;

	@Schema(description = "当前会员是否已赞（0/1；匿名为 0）", example = "1")
	public Integer like_status;

	@Schema(description = "子回复预览（**最多 2 条**；无 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "子回复行"),
			schema = @Schema(implementation = WsugcFrontCommentListChildRowDoc.class))
	public List<WsugcFrontCommentListChildRowDoc> child;

	@Schema(
			description = "**条件键**：内容语言映射 {语言标签: 译文}（语言分表命中才有）",
			example = "{\"en-US\":\"nice\"}")
	public Map<String, Object> content_lang;

	@Schema(name = "WsugcFrontCommentListUserInfo", description = "评论人信息（2 键，nickanme 为原拼写）")
	public static class WsugcFrontCommentListUserInfoDoc {

		@Schema(description = "昵称（**键名为 nickanme，非 nickname**）", example = "张三")
		public String nickanme;

		@Schema(description = "头像（无 → 空串）", example = "https://cdn.example.com/a.png")
		public String headimgurl;
	}
}
