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
 * 仅 OpenAPI 文档；发布/编辑笔记请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则**：JSON 请求 body 覆盖同名 query/form；非 JSON 也是 body 覆盖参数表。
 * **只保留白名单 19 键**（其余键忽略）；images/image_path/topics/badges/goods 会被规整为字符串数组，
 * image_tag 单独规整。
 *
 * <p>**post_id 存在且可解析 → 编辑**（须本人笔记）；否则新建。
 * **is_draft=1 时跳过封面/图片校验**；否则 cover / images / image_path 三者必填非空。
 */
@Schema(
		name = "WsugcFrontPostCreateBody",
		description = "发布/编辑笔记请求体（白名单 19 键；post_id 决定新建或编辑）")
public class WsugcFrontPostCreateBodyDoc {

	@Schema(description = "笔记 ID（**给出且可解析 → 编辑本人笔记**；查无 → 422「笔记不存在」；非本人 → 422「非法操作：不能编辑别人的笔记」）", example = "8001")
	public Object post_id;

	@Schema(description = "话题 ID（白名单透传）", example = "3")
	public Object topic_id;

	@Schema(description = "标题（编辑时缺省沿用原值；送微信文本安全检测）", example = "示例笔记")
	public Object title;

	@Schema(description = "正文（编辑时缺省沿用原值；送微信文本安全检测）", example = "正文内容")
	public Object content;

	@Schema(description = "封面图（**非草稿必填**，空白 → 422「封面图不能为空」）", example = "https://cdn.example.com/cover.jpg")
	public Object cover;

	@Schema(description = "图片数组（**非草稿必填非空**；规整为字符串数组；空 → 422「images参数不能为空」）", example = "[\"https://cdn.example.com/1.jpg\"]")
	public Object images;

	@Schema(description = "图片标签（单独规整；与 images 对应）", example = "[]")
	public Object image_tag;

	@Schema(description = "图片相对路径数组（**非草稿必填非空**；用于异步图片送审；空 → 422「image_path参数不能为空」）", example = "[\"/1.jpg\"]")
	public Object image_path;

	@Schema(description = "话题数组（规整为字符串数组；非空时重建 post_topic 关联）", example = "[\"3\"]")
	public Object topics;

	@Schema(description = "视频地址", example = "")
	public Object video;

	@Schema(description = "视频宽高比", example = "")
	public Object video_ratio;

	@Schema(description = "视频位置", example = "")
	public Object video_place;

	@Schema(description = "视频封面", example = "")
	public Object video_thumb;

	@Schema(description = "是否草稿（**解析为 1 才视作草稿**：跳过封面/图片校验、status 强制 0、message=草稿已保存）", example = "0")
	public Object is_draft;

	@Schema(description = "是否置顶（**本端点强制写入 0**，入参不生效）", example = "0")
	public Object is_top;

	@Schema(description = "排序（解析失败 → 0）", example = "0")
	public Object p_order;

	@Schema(description = "徽章数组（规整为字符串数组后逗号串存储）", example = "[]")
	public Object badges;

	@Schema(description = "会员 ID（**白名单透传但服务侧以 claims 为准**）", example = "102")
	public Object user_id;

	@Schema(description = "关联商品数组（规整为字符串数组后逗号串存储）", example = "[\"3001\"]")
	public Object goods;
}
