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
 * 仅 OpenAPI 文档；H5 发布/编辑笔记成功信封（**标准 ApiResult**，wsugc front
 * PostController.createPost → FrontUgcPostCreateService.createOrUpdateByMember）。
 *
 * <p>data = 回读行 postToSnakeMap **42 键 + message = 43 键**（键按字母序）；
 * **share_nums / ai_verify_time / manual_verify_time 在 H5 端把 0/null 归一为 null**。
 *
 * <p>message 四态：is_draft=1「草稿已保存」；否则 status=1「发布成功」、4「笔记内容违规…」、
 * 其它「笔记已提交，人工审核中」。
 *
 * <p>副作用：INSERT/UPDATE post；图片异步送审 trace 回写；topics 重建关联；
 * 新建且非草稿且 status=1 时送积分（异常吞掉）；文本/图片调用微信内容安全接口。
 */
@Schema(
		name = "WsugcFrontPostCreateSuccessEnvelope",
		description = "发布/编辑笔记成功信封（标准 ApiResult；data 43 键，含 message）")
public class WsugcFrontPostCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "笔记行与结果文案（43 键）")
	public WsugcFrontPostCreateDataDoc data;

	@Schema(name = "WsugcFrontPostCreateData", description = "笔记行 42 键 + message（键按字母序）")
	public static class WsugcFrontPostCreateDataDoc {

		@Schema(description = "笔记 id（DB 行值，可 null）")
		public Object post_id;

		@Schema(description = "用户 id（恒 0）（DB 行值，可 null）")
		public Object user_id;

		@Schema(description = "标题（DB 行值，可 null）")
		public Object title;

		@Schema(description = "点赞数（DB 行值，可 null）")
		public Object likes;

		@Schema(description = "客户端 IP（X-Forwarded-For 首段）（DB 行值，可 null）")
		public Object ip;

		@Schema(description = "操作人手机号（JWT 缺省字符串0）（DB 行值，可 null）")
		public Object mobile;

		@Schema(description = "封面图（DB 行值，可 null）")
		public Object cover;

		@Schema(description = "视频地址（DB 行值，可 null）")
		public Object video;

		@Schema(description = "视频宽高比（DB 行值，可 null）")
		public Object video_ratio;

		@Schema(description = "视频位置（DB 行值，可 null）")
		public Object video_place;

		@Schema(description = "视频缩略图（DB 行值，可 null）")
		public Object video_thumb;

		@Schema(description = "位置（DB 行值，可 null）")
		public Object position;

		@Schema(description = "地址（DB 行值，可 null）")
		public Object address;

		@Schema(description = "话题（逗号串）（DB 行值，可 null）")
		public Object topics;

		@Schema(description = "角标（逗号串）（DB 行值，可 null）")
		public Object badges;

		@Schema(description = "商品（逗号串）（DB 行值，可 null）")
		public Object goods;

		@Schema(description = "图片（JSON 串）（DB 行值，可 null）")
		public Object images;

		@Schema(description = "正文（DB 行值，可 null）")
		public Object content;

		@Schema(description = "排序（DB 行值，可 null）")
		public Object p_order;

		@Schema(description = "可见权限（DB 行值，可 null）")
		public Object view_auth;

		@Schema(description = "是否草稿（DB 行值，可 null）")
		public Object is_draft;

		@Schema(description = "是否启用（恒 1）（DB 行值，可 null）")
		public Object enabled;

		@Schema(description = "是否禁用（DB 行值，可 null）")
		public Object disabled;

		@Schema(description = "状态（恒 1）（DB 行值，可 null）")
		public Object status;

		@Schema(description = "公司 id（DB 行值，可 null）")
		public Object company_id;

		@Schema(description = "创建时间秒（DB 行值，可 null）")
		public Object created;

		@Schema(description = "更新时间秒（DB 行值，可 null）")
		public Object updated;

		@Schema(description = "AI 审核时间（DB 行值，可 null）；**H5 端 0/null 归一为 null**")
		public Object ai_verify_time;

		@Schema(description = "人工审核时间（DB 行值，可 null）；**H5 端 0/null 归一为 null**")
		public Object manual_verify_time;

		@Schema(description = "AI 拒绝原因（DB 行值，可 null）")
		public Object ai_refuse_reason;

		@Schema(description = "人工拒绝原因（DB 行值，可 null）")
		public Object manual_refuse_reason;

		@Schema(description = "图片路径（逗号串）（DB 行值，可 null）")
		public Object image_path;

		@Schema(description = "图片标签（JSON 串）（DB 行值，可 null）")
		public Object image_tag;

		@Schema(description = "操作人 id（DB 行值，可 null）")
		public Object operator_id;

		@Schema(description = "来源（恒 2）（DB 行值，可 null）")
		public Object source;

		@Schema(description = "是否置顶（恒 0）（DB 行值，可 null）")
		public Object is_top;

		@Schema(description = "分享数（DB 行值，可 null）；**H5 端 0/null 归一为 null**")
		public Object share_nums;

		@Schema(description = "标题审核状态（DB 行值，可 null）")
		public Object title_status;

		@Schema(description = "正文审核状态（DB 行值，可 null）")
		public Object content_status;

		@Schema(description = "图片审核状态（DB 行值，可 null）")
		public Object image_status;

		@Schema(description = "媒体检查 traceid（DB 行值，可 null）")
		public Object mediacheck_traceid;

		@Schema(description = "trace ids（DB 行值，可 null）")
		public Object trace_ids;

		@Schema(
				description = "结果文案（草稿已保存 / 发布成功 / 笔记内容违规，审核失败，请修改后重新提交 / 笔记已提交，人工审核中）",
				example = "发布成功",
				allowableValues = {"草稿已保存", "发布成功", "笔记内容违规，审核失败，请修改后重新提交", "笔记已提交，人工审核中"})
		public String message;
	}
}
