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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建图文文章元素（7 键；未知键读入但推送时丢弃）。
 * title/author/content/thumb_media_id String 化后必填非空白（否则 422「请填写完整的图文消息」）；digest/content_source_url 可选（空白 → 空串）；
 * show_cover_pic：Boolean/非0数字/「1」「true」（忽略大小写）→ 1，其余 0。
 */
@Schema(name = "WechatNewsCreateArticle")
public class WechatNewsCreateArticleDoc {

	@Schema(description = "标题（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例图文标题")
	public String title;

	@Schema(description = "作者（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例作者")
	public String author;

	@Schema(description = "正文 HTML（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "<p>示例正文</p>")
	public String content;

	@Schema(description = "封面图片素材 media_id（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "THUMB_MEDIA_ID_DEMO")
	public String thumb_media_id;

	@Schema(description = "摘要（可选，空白 → 空串）", example = "示例摘要")
	public String digest;

	@Schema(description = "原文链接（可选，空白 → 空串）", example = "https://example.com/article")
	public String content_source_url;

	@Schema(description = "是否显示封面（Boolean/非0数字/「1」「true」→ 1，其余 0）", example = "1")
	public Object show_cover_pic;
}
