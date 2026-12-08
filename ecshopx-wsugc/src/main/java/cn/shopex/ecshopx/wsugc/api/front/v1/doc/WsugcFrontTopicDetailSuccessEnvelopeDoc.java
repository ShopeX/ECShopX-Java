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
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；话题详情成功信封（**标准 ApiResult**，wsugc front
 * TopicController.getTopicDetail → TopicDetailService.buildH5TopicDetailRowMap）。
 *
 * <p>**data.topic_info 三形态**：
 * <ul>
 *   <li>**null** —— topic_id 缺省/空白/非数字（parseOptionalLong 返回 null）或查无记录</li>
 *   <li>**空数组 []** —— 命中但 **status ≠ 1**，此时 data 另含 **message「话题的状态不是已审核」**</li>
 *   <li>**详情对象** —— 命中且 status = 1（17 基础键 + 派生/条件键，键按字母序）</li>
 * </ul>
 *
 * <p>与标签详情的差异：**无 updated_text**；**ai_verify_time 原样数值**（不做 0→"0" 转换）；
 * **manual_verify_time>0 转为十进制秒字符串**（不是日期文本）；**不查询 enabled**。
 *
 * <p>语言切片：控制器**硬编码 langTag=zh-CN**，命中 outside_item_multi_lang_mod_lang_zhCN 时
 * 覆盖 topic_name / ai_refuse_reason / manual_refuse_reason，并追加同名 **_lang** 键（{"zh-CN": 值}）。
 *
 * <p>userInfo：user_id≠0 时输出；会员资料非空走 H5 白名单
 * （username/avatar/headimgurl/nickname/user_id，**不含 mobile**）；
 * **会员资料为空时直接透传微信用户全字段（不做白名单过滤）**。
 * user_id 为 0/null 时**移除 mobile 键**。
 *
 * <p>副作用：无（只读 SELECT + 多语言表 + 会员资料）。
 */
@Schema(
		name = "WsugcFrontTopicDetailSuccessEnvelope",
		description = "话题详情成功信封（标准 ApiResult；topic_info 为对象 / 空数组 / null）")
public class WsugcFrontTopicDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情包装（topic_info 必有；status≠1 时另有 message）")
	public WsugcFrontTopicDetailDataDoc data;

	@Schema(name = "WsugcFrontTopicDetailData", description = "详情包装（topic_info + 条件 message）")
	public static class WsugcFrontTopicDetailDataDoc {

		@Schema(
				description = "话题详情（**查无/入参非法 → null；status≠1 → 空数组 []；status=1 → 详情对象**）",
				oneOf = {WsugcFrontTopicDetailInfoDoc.class, List.class},
				nullable = true)
		public Object topic_info;

		@Schema(
				description = "**条件键（仅命中且 status≠1）**：固定文案「话题的状态不是已审核」",
				example = "话题的状态不是已审核")
		public String message;
	}

	@Schema(name = "WsugcFrontTopicDetailInfo", description = "话题详情（17 基础键 + 派生/条件键；键按字母序）")
	public static class WsugcFrontTopicDetailInfoDoc {

		@Schema(description = "话题 ID", example = "7")
		public Long topic_id;

		@Schema(description = "话题名称（可被 zh-CN 多语言切片覆盖）", example = "夏日穿搭")
		public String topic_name;

		@Schema(description = "**条件键**：手机号（**user_id 为 0/null 时被移除**；值可 null）", example = "13800000000", nullable = true)
		public String mobile;

		@Schema(description = "排序值", example = "0")
		public Integer p_order;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200", nullable = true)
		public Integer updated;

		@Schema(description = "机器审核时间（**原样数值**，null 保持 null、0 保持数值 0）", example = "0", nullable = true)
		public Long ai_verify_time;

		@Schema(
				description = "人工审核时间（**>0 时为十进制秒字符串**，如 \"1765123200\"；否则原样数值/null）",
				example = "0",
				nullable = true)
		public Object manual_verify_time;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否启用（**详情不按 enabled 过滤**，可为 0）", example = "1")
		public Integer enabled;

		@Schema(description = "审核状态（能返回详情对象时**恒 1**）", example = "1")
		public Integer status;

		@Schema(description = "机器拒绝原因（可 null；可被多语言切片覆盖）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "人工拒绝原因（可 null；可被多语言切片覆盖）", example = "", nullable = true)
		public String manual_refuse_reason;

		@Schema(description = "是否置顶（0/1）", example = "0")
		public Integer is_top;

		@Schema(description = "创建人会员 ID（**输出 int**；null → 0）", example = "102")
		public Integer user_id;

		@Schema(description = "来源（1 用户 / 2 官方；可 null）", example = "1", nullable = true)
		public Integer source;

		@Schema(description = "经手管理员 ID（可 null）", example = "0", nullable = true)
		public Long operator_id;

		@Schema(description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才有；**无 updated_text**）", example = "2026-12-07 20:00:00")
		public String created_text;

		@Schema(description = "状态文案（详情对象恒「审核通过」）", example = "审核通过")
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
				description = "**条件键**：机器拒绝原因多语言切片（zh-CN 切片非空才有）",
				example = "{\"zh-CN\":\"含敏感词\"}")
		public Map<String, String> ai_refuse_reason_lang;

		@Schema(
				description = "**条件键**：人工拒绝原因多语言切片（zh-CN 切片非空才有）",
				example = "{\"zh-CN\":\"不符合社区规范\"}")
		public Map<String, String> manual_refuse_reason_lang;
	}
}