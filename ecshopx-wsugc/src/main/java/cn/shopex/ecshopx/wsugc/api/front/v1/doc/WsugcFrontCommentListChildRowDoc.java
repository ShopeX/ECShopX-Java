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
 * 仅 OpenAPI 文档；评论列表的子回复行（commentToChildRowMap 8 键 + 展示富化）。
 *
 * <p>**子查询只按 parent_comment_id + disabled=false**（**不校验 status/enable/company_id**），
 * 取前 2 条（p_order 升序、created 倒序），因此可能出现主列表过滤掉的回复。
 *
 * <p>富化：created 改为**相对时间文本**；追加 nickname/headimgurl；
 * reply_user_id>0 时追加 reply_nickname；like_status（0/1）；content 多语言命中时追加 content_lang。
 * **子行没有 status/created_text/userInfo/status_text**。
 */
@Schema(name = "WsugcFrontCommentListChildRow", description = "子回复行（8 基础键 + 富化/条件键）")
public class WsugcFrontCommentListChildRowDoc {

	@Schema(description = "评论 ID（数值）", example = "9002")
	public Long comment_id;

	@Schema(description = "笔记 ID", example = "8001")
	public Long post_id;

	@Schema(description = "评论人会员 ID", example = "103")
	public Long user_id;

	@Schema(description = "被回复人会员 ID", example = "102")
	public Long reply_user_id;

	@Schema(description = "评论内容（多语言覆盖）", example = "同意")
	public String content;

	@Schema(description = "点赞数（**字符串**；null → \"0\"）", example = "1")
	public String likes;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(
			description = "创建时间（**相对时间文本**：刚刚 / N分钟前 / HH:mm / 昨天HH:mm / 前天HH:mm / N天前 / MM-dd / yyyy-MM-dd；≤0 → 空串）",
			example = "5分钟前")
	public String created;

	@Schema(description = "评论人微信昵称（无 → 空串）", example = "张三")
	public String nickname;

	@Schema(description = "评论人微信头像（无 → 空串）", example = "https://cdn.example.com/a.png")
	public String headimgurl;

	@Schema(description = "**条件键**：被回复人昵称（reply_user_id>0 才有）", example = "李四")
	public String reply_nickname;

	@Schema(description = "当前会员是否已赞（0/1；匿名为 0）", example = "0")
	public Integer like_status;

	@Schema(
			description = "**条件键**：内容语言映射 {语言标签: 译文}（语言分表命中才有）",
			example = "{\"en-US\":\"agree\"}")
	public Map<String, Object> content_lang;
}
