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
 * 仅 OpenAPI 文档；笔记详情 post_info（命中行，键 ksort）。
 * 基础=postToSnakeMap 42 键，经以下变换：**mobile/ip 非 null 被移除**；topics/badges 有效值 → 展开对象数组 + topics_origin/badges_origin 原串；goods 有效值 → 商品详情数组（goods 模块 listForPostDetail，键随该服务）；
 * status int 化 + status_text；created_text；userInfo（官方/会员两形态）；like_status/favorite_status/follow_status 恒 0；**user_id_auth 详情形态恒空串**；
 * ai/manual_verify_time null→null、0→字符串0、其他→字符串；images/image_tag 空白→null；**ai/manual_refuse_reason 双空时连同 *_lang 一起移除**；
 * 5 个 *_lang 条件键（title/address/content/ai_refuse_reason/manual_refuse_reason 语言译文）。
 */
@Schema(name = "WsugcPostDetailInfo")
public class WsugcPostDetailInfoDoc {

	@Schema(description = "笔记 id", example = "10")
	public Object post_id;

	@Schema(description = "用户 id（官方笔记 0）", example = "0")
	public Object user_id;

	@Schema(description = "标题（可被语言切片覆盖）", example = "秋季穿搭分享")
	public Object title;

	@Schema(description = "点赞数", example = "0")
	public Object likes;

	@Schema(description = "封面图", example = "https://cdn.example.com/cover.jpg")
	public Object cover;

	@Schema(description = "视频地址")
	public Object video;

	@Schema(description = "视频宽高比")
	public Object video_ratio;

	@Schema(description = "视频位置")
	public Object video_place;

	@Schema(description = "视频缩略图")
	public Object video_thumb;

	@Schema(description = "位置")
	public Object position;

	@Schema(description = "地址（可被语言切片覆盖）")
	public Object address;

	@Schema(description = "话题（有效值 → 展开数组；否则原串/null）", example = "[{\"topic_id\":1,\"topic_name\":\"秋季穿搭\",\"status\":1,\"created\":1767225600}]")
	public Object topics;

	@Schema(description = "话题原逗号串（条件键：topics 有效值时）", example = "1,2")
	public Object topics_origin;

	@Schema(description = "角标（有效值 → 展开数组；否则原串/null）")
	public Object badges;

	@Schema(description = "角标原逗号串（条件键：badges 有效值时）", example = "1")
	public Object badges_origin;

	@Schema(description = "商品（详情形态有效值 → 商品详情数组，键随 goods 模块 listForPostDetail；否则原串/null）")
	public Object goods;

	@Schema(description = "图片（JSON 串；空白 → null）")
	public Object images;

	@Schema(description = "正文（可被语言切片覆盖）", example = "今天分享一套秋季穿搭")
	public Object content;

	@Schema(description = "排序", example = "0")
	public Object p_order;

	@Schema(description = "可见权限")
	public Object view_auth;

	@Schema(description = "是否草稿")
	public Object is_draft;

	@Schema(description = "是否启用", example = "1")
	public Object enabled;

	@Schema(description = "是否禁用")
	public Object disabled;

	@Schema(description = "状态（int 化；无法解析 → -1）", example = "1")
	public Object status;

	@Schema(description = "状态文案（5 枚举映射；其他空串）", example = "审核通过")
	public Object status_text;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "创建时间文本（created>0）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "AI 审核时间（null→null；0→字符串0；其他→字符串）", nullable = true)
	public Object ai_verify_time;

	@Schema(description = "人工审核时间（同上规则）", nullable = true)
	public Object manual_verify_time;

	@Schema(description = "人工拒绝原因（**双空时连同 _lang 移除**；条件键）")
	public Object manual_refuse_reason;

	@Schema(description = "AI 拒绝原因（**双空时连同 _lang 移除**；条件键）")
	public Object ai_refuse_reason;

	@Schema(description = "图片路径（逗号串）", example = "ugc/2026/1.jpg")
	public Object image_path;

	@Schema(description = "图片标签（JSON 串；空白 → null）")
	public Object image_tag;

	@Schema(description = "操作人 id", example = "1001")
	public Object operator_id;

	@Schema(description = "来源（2=官方）", example = "2")
	public Object source;

	@Schema(description = "是否置顶", example = "0")
	public Object is_top;

	@Schema(description = "分享数（null→null）")
	public Object share_nums;

	@Schema(description = "标题审核状态")
	public Object title_status;

	@Schema(description = "正文审核状态")
	public Object content_status;

	@Schema(description = "图片审核状态")
	public Object image_status;

	@Schema(description = "媒体检查 traceid")
	public Object mediacheck_traceid;

	@Schema(description = "trace ids")
	public Object trace_ids;

	@Schema(description = "点赞状态（恒 0）", example = "0")
	public Integer like_status;

	@Schema(description = "收藏状态（恒 0）", example = "0")
	public Integer favorite_status;

	@Schema(description = "关注状态（恒 0）", example = "0")
	public Integer follow_status;

	@Schema(description = "用户授权标记（**详情形态恒空串**；列表形态为 0）", example = "")
	public Object user_id_auth;

	@Schema(description = "用户信息（官方 2 键 / 会员白名单键，见 WsugcPostDetailUserInfo）")
	public WsugcPostDetailUserInfoDoc userInfo;

	@Schema(description = "title 语言切片（条件键）", example = "{\"zh-CN\":\"秋季穿搭分享\"}")
	public java.util.Map<String, String> title_lang;

	@Schema(description = "address 语言切片（条件键）")
	public java.util.Map<String, String> address_lang;

	@Schema(description = "content 语言切片（条件键）")
	public java.util.Map<String, String> content_lang;

	@Schema(description = "ai_refuse_reason 语言切片（条件键；原因双空时移除）")
	public java.util.Map<String, String> ai_refuse_reason_lang;

	@Schema(description = "manual_refuse_reason 语言切片（条件键；原因双空时移除）")
	public java.util.Map<String, String> manual_refuse_reason_lang;
}
