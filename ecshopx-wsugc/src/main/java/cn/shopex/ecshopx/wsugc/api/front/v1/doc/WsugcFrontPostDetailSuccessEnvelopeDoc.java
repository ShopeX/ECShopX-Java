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
 * 仅 OpenAPI 文档；笔记详情成功信封（**标准 ApiResult**，wsugc front
 * PostController.getPostDetail → FrontUgcPostDetailEmbedService.buildPostInfoForH5Detail）。
 *
 * <p>data 恒 1 键 post_info，**三形态**：
 * <ul>
 *   <li>**null** —— 按 (company_id, post_id) 查无（post_id 缺省 → 查 post_id IS NULL；空串 → 查 0；非数字 → 原样 SQL 比较）</li>
 *   <li>**原始 42 键** —— 命中但 post_id 无有效值（不做任何展示派生）</li>
 *   <li>**详情形态** —— 42 键基础上：语言覆盖、**移除 mobile/ip（非 null 时）**、
 *       topics/badges 展开为对象数组并保留 *_origin、goods 展开为商品详情数组、
 *       追加 user_id_auth（**访客 ID，匿名为 0**）/userInfo/created_text/status/status_text/
 *       like_status/favorite_status/follow_status/favorite_nums；
 *       **ai_verify_time/manual_verify_time 转字符串（0 → "0"，null 保持 null）**；
 *       **ai_refuse_reason/manual_refuse_reason 及其 _lang 在空值时被移除**</li>
 * </ul>
 *
 * <p>副作用：无（只读 SELECT/Redis + 会员资料）。
 */
@Schema(
		name = "WsugcFrontPostDetailSuccessEnvelope",
		description = "笔记详情成功信封（标准 ApiResult；data.post_info 为详情对象 / 原始行 / null）")
public class WsugcFrontPostDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情包装（恒 1 键）")
	public WsugcFrontPostDetailDataDoc data;

	@Schema(name = "WsugcFrontPostDetailData", description = "详情包装（post_info）")
	public static class WsugcFrontPostDetailDataDoc {

		@Schema(
				description = "笔记详情（查无 → null；post_id 无有效值 → 原始 42 键；否则详情形态）",
				oneOf = {
					WsugcFrontPostDetailInfoDoc.class,
					WsugcFrontPostCreateSuccessEnvelopeDoc.WsugcFrontPostCreateDataDoc.class
				},
				nullable = true)
		public Object post_info;
	}

	@Schema(
			name = "WsugcFrontPostDetailInfo",
			description = "笔记详情形态（42 键基础 - mobile/ip + 展示派生与条件键；键按字母序）")
	public static class WsugcFrontPostDetailInfoDoc {

		@Schema(description = "笔记 ID", example = "8001")
		public Long post_id;

		@Schema(description = "作者会员 ID", example = "102")
		public Long user_id;

		@Schema(description = "标题（语言覆盖）", example = "示例笔记")
		public String title;

		@Schema(description = "正文（语言覆盖）", example = "正文内容")
		public String content;

		@Schema(description = "封面", example = "https://cdn.example.com/cover.jpg")
		public String cover;

		@Schema(description = "点赞数", example = "3")
		public Integer likes;

		@Schema(description = "图片 JSON 串（**空白归一 null**）", example = "[\"https://cdn.example.com/1.jpg\"]", nullable = true)
		public String images;

		@Schema(description = "图片标签（**空白归一 null**）", example = "", nullable = true)
		public String image_tag;

		@Schema(description = "图片相对路径", example = "/1.jpg")
		public String image_path;

		@Schema(description = "话题（**有效值时展开为对象数组**：topic_id/topic_name/status/created；否则原串或 []）",
				example = "[{\"topic_id\":3,\"topic_name\":\"穿搭\",\"status\":1,\"created\":1764892800}]")
		public Object topics;

		@Schema(description = "**条件键**：话题原始逗号串（topics 有效值时才有）", example = "3")
		public String topics_origin;

		@Schema(description = "徽章（**有效值时展开为对象数组**：badge_id/badge_name/badge_memo/status/created 及 *_lang/*_text）",
				example = "[{\"badge_id\":5,\"badge_name\":\"达人\"}]")
		public Object badges;

		@Schema(description = "**条件键**：徽章原始逗号串", example = "5")
		public String badges_origin;

		@Schema(description = "关联商品（**有效值时展开为商品详情数组**，键集随 goods 服务；否则原串或 []）",
				example = "[{\"item_id\":4001,\"item_name\":\"示例商品\"}]")
		public Object goods;

		@Schema(description = "视频地址", example = "")
		public String video;

		@Schema(description = "视频宽高比", example = "")
		public String video_ratio;

		@Schema(description = "视频位置", example = "")
		public String video_place;

		@Schema(description = "视频封面", example = "")
		public String video_thumb;

		@Schema(description = "定位", example = "")
		public String position;

		@Schema(description = "地址", example = "")
		public String address;

		@Schema(description = "排序", example = "0")
		public Integer p_order;

		@Schema(description = "查看权限", example = "0")
		public Object view_auth;

		@Schema(description = "是否草稿（0/1）", example = "0")
		public Integer is_draft;

		@Schema(description = "上架状态", example = "1")
		public Integer enabled;

		@Schema(description = "是否删除（0/1）", example = "0")
		public Integer disabled;

		@Schema(description = "审核状态（**归一为整数**）", example = "1")
		public Integer status;

		@Schema(description = "状态文案（0 待审核 / 1 审核通过 / 2 机器拒绝 / 3 待人工审核 / 4 人工拒绝）", example = "审核通过")
		public String status_text;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才有）", example = "2026-12-07 20:00:00")
		public String created_text;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "机器审核时间（**字符串**；0 → \"0\"；null 保持 null）", example = "0", nullable = true)
		public String ai_verify_time;

		@Schema(description = "人工审核时间（**字符串**；0 → \"0\"；null 保持 null）", example = "0", nullable = true)
		public String manual_verify_time;

		@Schema(description = "**条件键**：机器拒绝原因（空值时连同 _lang 一起被移除）", example = "")
		public String ai_refuse_reason;

		@Schema(description = "**条件键**：人工拒绝原因（空值时连同 _lang 一起被移除）", example = "")
		public String manual_refuse_reason;

		@Schema(description = "经手人 ID（本端点恒 0）", example = "0")
		public Long operator_id;

		@Schema(description = "来源（H5 发布为 1）", example = "1")
		public Integer source;

		@Schema(description = "是否置顶", example = "0")
		public Integer is_top;

		@Schema(description = "分享数（null 保持 null）", example = "0", nullable = true)
		public Integer share_nums;

		@Schema(description = "标题审核状态", example = "1")
		public Integer title_status;

		@Schema(description = "正文审核状态", example = "1")
		public Integer content_status;

		@Schema(description = "图片审核状态", example = "1")
		public Integer image_status;

		@Schema(description = "图片送审 trace（JSON 串，可 null）", example = "", nullable = true)
		public String mediacheck_traceid;

		@Schema(description = "trace 汇总串（可 null）", example = "", nullable = true)
		public String trace_ids;

		@Schema(description = "**访客会员 ID**（匿名为 0）", example = "102")
		public Long user_id_auth;

		@Schema(
				description = "作者资料（会员存在 → 白名单键；否则微信资料原样；作者 ID 为 0 → 官方账号 nickname/headimgurl）",
				example = "{\"nickname\":\"张三\",\"user_id\":102}")
		public Map<String, Object> userInfo;

		@Schema(description = "当前访客是否已赞（匿名为 0）", example = "0")
		public Integer like_status;

		@Schema(description = "当前访客是否已收藏（匿名为 0）", example = "0")
		public Integer favorite_status;

		@Schema(description = "当前访客是否已关注作者（匿名为 0）", example = "0")
		public Integer follow_status;

		@Schema(description = "收藏总数（有效收藏计数）", example = "2")
		public Long favorite_nums;
	}
}
