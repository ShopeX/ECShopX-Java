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
 * 仅 OpenAPI 文档；话题列表成功信封（**标准 ApiResult**，wsugc front
 * TopicController.getTopicList → FrontUgcTopicListService.buildH5TopicList）。
 *
 * <p>**data 双形态**：**命中总数为 0 → 空数组 []**；否则对象 {list, total_count}（键按字母序）。
 *
 * <p>行 = TopicDetailService.toH5TopicListRowMap：**只构造 8 个键**
 * （topic_id/topic_name/user_id/p_order/created/source/status/manual_verify_time），
 * company_id 仅内部用于会员查询、**返回前被移除**；
 * **无 mobile / enabled / is_top / updated / ai_verify_time / 两个 refuse_reason**。
 *
 * <p>派生：created>0 追加 created_text（**无 updated_text**）；
 * **manual_verify_time>0 转十进制秒字符串**；status_text（列表只取 status=1 → 恒「审核通过」）；
 * user_id≠0 追加 userInfo（会员资料非空走 H5 白名单不含 mobile；**为空则透传微信用户全字段**）。
 *
 * <p>语言切片固定 zh-CN：命中多语言表则覆盖 topic_name 并追加 **topic_name_lang**
 * （两个 refuse_reason 不在列表行内，故其 _lang 键不会出现）。
 *
 * <p>**topic_name 非空时**每行追加 **rank**（切片后的展示名 trim 后与入参 trim 相等 → -1，否则 topic_id），
 * 并按 rank、topic_id 升序**覆盖 SQL 排序**。
 *
 * <p>副作用：无（只读 SELECT + 多语言表 + 会员资料）。
 */
@Schema(
		name = "WsugcFrontTopicListSuccessEnvelope",
		description = "话题列表成功信封（标准 ApiResult；data 为 {list,total_count} 或空数组 []）")
public class WsugcFrontTopicListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分页话题（total_count>0 → {list,total_count}；**total_count=0 → 空数组 []**）",
			oneOf = {WsugcFrontTopicListDataDoc.class, List.class})
	public Object data;

	@Schema(name = "WsugcFrontTopicListData", description = "分页话题（list/total_count；键按字母序）")
	public static class WsugcFrontTopicListDataDoc {

		@Schema(description = "话题行（无 topic_name：p_order 升序 + created 降序；有 topic_name：rank 升序 + topic_id 升序）")
		@ArraySchema(
				arraySchema = @Schema(description = "话题行（仅 8 基础键 + 派生/条件键）"),
				schema = @Schema(implementation = WsugcFrontTopicListRowDoc.class))
		public List<WsugcFrontTopicListRowDoc> list;

		@Schema(description = "命中总数（selectCount，非本页条数）", example = "12")
		public Long total_count;
	}

	@Schema(name = "WsugcFrontTopicListRow", description = "话题列表行（8 基础键 + 派生/条件键；键按字母序）")
	public static class WsugcFrontTopicListRowDoc {

		@Schema(description = "话题 ID", example = "7")
		public Long topic_id;

		@Schema(description = "话题名称（可被 zh-CN 多语言切片覆盖）", example = "夏日穿搭")
		public String topic_name;

		@Schema(description = "创建人会员 ID（**输出 int**；null → 0）", example = "102")
		public Integer user_id;

		@Schema(description = "排序值", example = "0")
		public Integer p_order;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "来源（1 用户 / 2 官方；可 null）", example = "1", nullable = true)
		public Integer source;

		@Schema(description = "审核状态（**查询限定 status=1 → 恒 1**）", example = "1")
		public Integer status;

		@Schema(
				description = "人工审核时间（**>0 时为十进制秒字符串**；否则原样数值/null）",
				example = "0",
				nullable = true)
		public Object manual_verify_time;

		@Schema(description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才有；**无 updated_text**）", example = "2026-12-07 20:00:00")
		public String created_text;

		@Schema(description = "状态文案（列表只取 status=1 → **恒「审核通过」**）", example = "审核通过")
		public String status_text;

		@Schema(
				description = "**条件键（user_id≠0）**：创建人资料。会员资料非空 → H5 白名单 "
						+ "username/avatar/headimgurl/nickname/user_id；**会员资料为空 → 透传微信用户全字段（不过滤）**",
				example = "{\"nickname\":\"张三\",\"user_id\":102}")
		public Map<String, Object> userInfo;

		@Schema(
				description = "**条件键**：话题名多语言切片（zh-CN 切片非空才有）",
				example = "{\"zh-CN\":\"夏日穿搭\"}")
		public Map<String, String> topic_name_lang;

		@Schema(
				description = "**条件键（仅传 topic_name 时存在）**：内存排序权重（展示名 trim 后与入参相等 → -1；否则 topic_id）",
				example = "-1")
		public Long rank;
	}
}