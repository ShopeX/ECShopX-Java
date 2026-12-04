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
 * 仅 OpenAPI 文档；话题列表行（键 ksort；toAdminListRowMap：formatDetail(stripMobile=false)）。
 * 基础 17 键 + created_text（created>0；**无 updated_text**）+ status_text + userInfo 条件键（user_id 非 0，admin 白名单 6 键）
 * + **mobile 恒保留（与详情不同）** + 3 个 *_lang 条件键 + rank 条件键（topic_name 搜索时）。
 * manual_verify_time >0 → 时间文本（0/null DB 原样）；ai_verify_time DB 原值。
 */
@Schema(name = "WsugcTopicListRow")
public class WsugcTopicListRowDoc {

	@Schema(description = "话题 id", example = "1")
	public Object topic_id;

	@Schema(description = "话题名（可被语言切片覆盖）", example = "秋季穿搭")
	public Object topic_name;

	@Schema(description = "手机号（**列表形态恒保留**，详情才移除）", example = "13800138000")
	public Object mobile;

	@Schema(description = "排序", example = "0")
	public Object p_order;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "创建时间文本（created>0；无 updated_text）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "AI 审核时间（DB 原值，可 null）", nullable = true)
	public Object ai_verify_time;

	@Schema(description = "人工审核时间（>0 → yyyy-MM-dd HH:mm:ss 文本；0/null 原样）", nullable = true)
	public Object manual_verify_time;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "是否启用", example = "1")
	public Object enabled;

	@Schema(description = "状态", example = "1")
	public Object status;

	@Schema(description = "状态文案（5 枚举映射；其他空串）", example = "审核通过")
	public Object status_text;

	@Schema(description = "AI 拒绝原因（可被语言切片覆盖）", nullable = true)
	public Object ai_refuse_reason;

	@Schema(description = "人工拒绝原因（可被语言切片覆盖）", nullable = true)
	public Object manual_refuse_reason;

	@Schema(description = "是否置顶", example = "0")
	public Object is_top;

	@Schema(description = "用户 id（null→0）", example = "0")
	public Object user_id;

	@Schema(description = "来源", example = "2")
	public Object source;

	@Schema(description = "操作人 id", example = "1001")
	public Object operator_id;

	@Schema(description = "用户信息（条件键：user_id 非 0；admin 白名单 username/avatar/headimgurl/nickname/user_id/mobile 存在者）", example = "{\"nickname\":\"用户A\",\"user_id\":1001}")
	public java.util.Map<String, Object> userInfo;

	@Schema(description = "topic_name 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"秋季穿搭\"}")
	public java.util.Map<String, String> topic_name_lang;

	@Schema(description = "ai_refuse_reason 语言切片（条件键）")
	public java.util.Map<String, String> ai_refuse_reason_lang;

	@Schema(description = "manual_refuse_reason 语言切片（条件键）")
	public java.util.Map<String, String> manual_refuse_reason_lang;

	@Schema(description = "排序权重（**条件键：topic_name 搜索时才有**；显示名 trim 全等搜索词 → -1 否则 topic_id；行按 rank,topic_id 升序，覆盖 sort）", example = "-1")
	public Long rank;
}
