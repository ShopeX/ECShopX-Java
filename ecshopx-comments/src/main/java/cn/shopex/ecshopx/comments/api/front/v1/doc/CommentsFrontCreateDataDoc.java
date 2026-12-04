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
 * 仅 OpenAPI 文档；发表评论成功 data（落库行恒 11 键；**company_id/user_id/shop_id 为字符串**；pics 解析回数组；stuck/hid 恒 false；source 未提供 → null）。
 * 副作用：INSERT shop_comments（created/updated=now；is_reply=false 不落响应）。
 */
@Schema(name = "CommentsFrontCreateData")
public class CommentsFrontCreateDataDoc {

	@Schema(description = "评论 id", example = "1")
	public Long comment_id;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "用户 id（字符串）", example = "1001")
	public String user_id;

	@Schema(description = "门店 id（字符串；缺省 0）", example = "0")
	public String shop_id;

	@Schema(description = "评论内容", example = "这件商品质量非常好，值得购买！")
	public String content;

	@Schema(description = "图片数组（JSON 解析回读；空 → null）", example = "[\"https://img.example.com/1.jpg\"]")
	public java.util.List<Object> pics;

	@Schema(description = "置顶（恒 false）", example = "false")
	public Boolean stuck;

	@Schema(description = "隐藏（恒 false）", example = "false")
	public Boolean hid;

	@Schema(description = "来源（未提供 → null）", nullable = true)
	public String source;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间秒（=created）", example = "1767225600")
	public Integer updated;
}
