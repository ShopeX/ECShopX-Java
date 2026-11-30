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

package cn.shopex.ecshopx.comments.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；评论列表成功信封，对应 {@code ShopCommentListService.list}：
 * data={total_count,list}；行=toListItemMap 13 键 + nickname/headimgurl/create_date 装饰 = 16 键
 * （仅非空页装饰；空页 list=[]）；stuck 倒序 + created 倒序；会员信息查无报「用户信息错误」422。
 */
@Schema(name = "CommentsListSuccessEnvelope")
public class CommentsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommentsListDataDoc data;

	@Schema(name = "CommentsListData")
	public static class CommentsListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommentsListRowDoc.class),
				arraySchema = @Schema(description = "评论行（16 键；stuck 倒序 + created 倒序；无匹配为 []）"))
		public List<CommentsListRowDoc> list;
	}

	@Schema(name = "CommentsListRow", description = "评论列表行（13 实体键 + 3 会员/日期装饰键）")
	public static class CommentsListRowDoc {

		@Schema(description = "评论 id（shop_comments.item_id 主键）", example = "1")
		public Long comment_id;

		@Schema(description = "公司 id（字符串）", example = "1")
		public String company_id;

		@Schema(description = "用户 id（字符串）", example = "5")
		public String user_id;

		@Schema(description = "店铺 id（字符串；缺省 \"0\"）", example = "0")
		public String shop_id;

		@Schema(description = "评论内容", example = "这条评论用于演示创建接口的最小长度要求。")
		public String content;

		@Schema(
				description = "评论图片（库 JSON 解析回数组；空/解析失败为 null）",
				nullable = true,
				example = "[\"https://cdn.example.com/comment/1.jpg\"]")
		public List<Object> pics;

		@Schema(description = "是否已回复", example = "false")
		public Boolean is_reply;

		@Schema(description = "回复内容（未回复 null）", nullable = true)
		public String reply_content;

		@Schema(description = "是否置顶", example = "false")
		public Boolean stuck;

		@Schema(description = "是否隐藏", example = "false")
		public Boolean hid;

		@Schema(description = "回复时间（Unix 秒；未回复 null）", nullable = true, example = "1700086400")
		public Long reply_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer updated;

		@Schema(description = "会员昵称（members 微信用户信息批量查询；可为 null）", nullable = true, example = "张三")
		public String nickname;

		@Schema(description = "会员头像 URL（同上；可为 null）", nullable = true, example = "https://cdn.example.com/avatar/5.jpg")
		public String headimgurl;

		@Schema(description = "创建日期（created 按 Asia/Shanghai 格式化 yyyy-MM-dd；null/非法为空串）", example = "2023-11-15")
		public String create_date;
	}
}