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


package cn.shopex.ecshopx.comments.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表行（toListItemMap 13 键 + enrich 恒 3 键 nickname/headimgurl/create_date；**无 source 键，与发表响应不同**）。
 * company_id/user_id/shop_id 字符串；pics JSON 解析（空 → null）；**任一行用户信息缺失 → 整体 422 用户信息错误**；create_date=created 按 Asia/Shanghai yyyy-MM-dd（null/非法 → 空串）。
 */
@Schema(name = "CommentsFrontListRow")
public class CommentsFrontListRowDoc {

	@Schema(description = "评论 id", example = "1")
	public Long comment_id;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "用户 id（字符串）", example = "1001")
	public String user_id;

	@Schema(description = "门店 id（字符串）", example = "0")
	public String shop_id;

	@Schema(description = "评论内容", example = "这件商品质量非常好，值得购买！")
	public String content;

	@Schema(description = "图片数组（JSON 解析；空 → null）", nullable = true, example = "[\"https://img.example.com/1.jpg\"]")
	public java.util.List<Object> pics;

	@Schema(description = "是否已回复", example = "false")
	public Boolean is_reply;

	@Schema(description = "回复内容（可 null）", nullable = true)
	public String reply_content;

	@Schema(description = "置顶", example = "false")
	public Boolean stuck;

	@Schema(description = "隐藏", example = "false")
	public Boolean hid;

	@Schema(description = "回复时间秒（可 null）", nullable = true)
	public Long reply_time;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Integer updated;

	@Schema(description = "用户昵称（enrich 恒写入；getWechatUserInfoByUserIds）", example = "用户A")
	public Object nickname;

	@Schema(description = "用户头像（enrich 恒写入）", example = "https://img.example.com/avatar.jpg")
	public Object headimgurl;

	@Schema(description = "创建日期文本（Asia/Shanghai yyyy-MM-dd；null/非法 → 空串）", example = "2026-01-01")
	public String create_date;
}
