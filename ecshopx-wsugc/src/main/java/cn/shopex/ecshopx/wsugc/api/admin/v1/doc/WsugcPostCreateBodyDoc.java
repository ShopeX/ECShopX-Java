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
 * 仅 OpenAPI 文档；发布笔记请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；否则仅 body；18 键白名单）。
 * cover 必填（空白 → 422「封面图不能为空」）；image_path 必填**非空数组**（标量/空 → 422「image_path参数不能为空」；逗号拼接落库）；
 * images 提供时不可空（422「images参数不能为空」；数组 JSON 序列化）；topics/badges/goods 逗号拼接（空 → null）；image_tag JSON 序列化（失败 → 422「image_tag 格式无效」）。
 * post_id：缺席/null/空白/≤0 → 新建；正整数 → 更新（无行 → 422「未查询到更新数据」；他租户 → 422「无权访问该笔记」）；非整数 → 422「post_id 格式无效」。
 * is_top=1 → 落库 is_top=0/p_order=0 并触发**置顶上限 2 篇淘汰**（按 created 倒序保留最新 2，其余取消置顶）。
 * 恒重置 source=2/user_id=0/enabled=1/status=1；operator_id/mobile/company_id 取 JWT（local profile 可用 user_id 兜底 operator）。
 */
@Schema(name = "WsugcPostCreateBody")
public class WsugcPostCreateBodyDoc {

	@Schema(description = "笔记 id（正整数=更新；缺席/≤0=新建；非整数 → 422）", example = "10")
	public Object post_id;

	@Schema(description = "标题", example = "秋季穿搭分享")
	public Object title;

	@Schema(description = "正文", example = "今天分享一套秋季穿搭")
	public Object content;

	@Schema(description = "封面图（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/cover.jpg")
	public Object cover;

	@Schema(description = "图片列表（提供时不可空；数组 JSON 序列化落库）", example = "[\"https://cdn.example.com/1.jpg\"]")
	public Object images;

	@Schema(description = "图片路径数组（必填非空数组；逗号拼接落库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"ugc/2026/1.jpg\"]")
	public Object image_path;

	@Schema(description = "图片标签（JSON 序列化落库；空 → null）", example = "[]")
	public Object image_tag;

	@Schema(description = "话题 id 列表（逗号拼接；空 → null；重建 post_topic 关联）", example = "[1,2]")
	public Object topics;

	@Schema(description = "角标 id 列表（逗号拼接；重建 post_badge 关联；非法段跳过）", example = "[1]")
	public Object badges;

	@Schema(description = "商品 id 列表（逗号拼接；空 → null）", example = "[4001]")
	public Object goods;

	@Schema(description = "视频地址", example = "")
	public Object video;

	@Schema(description = "视频宽高比", example = "")
	public Object video_ratio;

	@Schema(description = "视频位置", example = "")
	public Object video_place;

	@Schema(description = "视频缩略图", example = "")
	public Object video_thumb;

	@Schema(description = "是否草稿（整数宽松解析）", example = "0")
	public Object is_draft;

	@Schema(description = "是否置顶（1 触发置顶上限淘汰；落库恒 0）", example = "0")
	public Object is_top;

	@Schema(description = "排序（整数宽松解析；≤0 → 0）", example = "0")
	public Object p_order;

	@Schema(description = "操作人 id 兜底（仅 local profile 且 JWT operator_id 为 0 时生效；落库 user_id 恒 0）", example = "1001")
	public Object user_id;
}
