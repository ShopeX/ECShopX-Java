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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建/更新评论成功信封，对应
 * {@code ApiResult.ok(ShopCommentResponseMaps.buildCommentResponseMap(entity))}（data 11 键）。
 */
@Schema(name = "CommentsWriteSuccessEnvelope")
public class CommentsWriteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "评论对象（11 键）")
	public CommentsWriteDataDoc data;

	@Schema(name = "CommentsWriteData")
	public static class CommentsWriteDataDoc {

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
				description = "评论图片（库 JSON 解析回数组；空/解析失败为 null；创建时至多 3 个 URL 元素）",
				nullable = true,
				example = "[\"https://cdn.example.com/comment/1.jpg\"]")
		public List<Object> pics;

		@Schema(description = "是否置顶（创建恒 false）", example = "false")
		public Boolean stuck;

		@Schema(description = "是否隐藏（创建恒 false）", example = "false")
		public Boolean hid;

		@Schema(description = "评论来源（未传为 null；常见 wechat/ali）", nullable = true, example = "wechat")
		public String source;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer updated;
	}
}