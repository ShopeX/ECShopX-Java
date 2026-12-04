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
 * 仅 OpenAPI 文档；角标详情 badge_info（命中行时；键按字母序输出 ksort）。
 * 基础 18 键 + created_text/status_text 派生 + 4 个 *_lang 条件键（请求语言=JWT country_code 缺省 zh-CN；outside 语言表有非空译文才出现并覆盖原字段）+ userInfo 条件键（user_id 非 0）。
 */
@Schema(name = "WsugcBadgeDetailInfo")
public class WsugcBadgeDetailInfoDoc {

	@Schema(description = "AI 拒绝原因（可被语言切片覆盖）")
	public Object ai_refuse_reason;

	@Schema(description = "AI 审核时间秒（0/null → null）")
	public Object ai_verify_time;

	@Schema(description = "角标 id", example = "1")
	public Object badge_id;

	@Schema(description = "角标备注（可被语言切片覆盖）", example = "新品上架角标")
	public Object badge_memo;

	@Schema(description = "角标名称（可被语言切片覆盖）", example = "新品")
	public Object badge_name;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "创建时间文本 yyyy-MM-dd HH:mm:ss（系统时区；created>0 才出现）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "是否启用", example = "1")
	public Object enabled;

	@Schema(description = "是否置顶", example = "0")
	public Object is_top;

	@Schema(description = "人工拒绝原因（可被语言切片覆盖）")
	public Object manual_refuse_reason;

	@Schema(description = "人工审核时间秒（0/null → null）")
	public Object manual_verify_time;

	@Schema(description = "操作人手机号", example = "")
	public Object mobile;

	@Schema(description = "操作人 id", example = "1001")
	public Object operator_id;

	@Schema(description = "排序", example = "0")
	public Object p_order;

	@Schema(description = "来源", example = "2")
	public Object source;

	@Schema(description = "状态（0 待审核/1 审核通过/2 机器拒绝/3 待人工审核/4 人工拒绝）", example = "1")
	public Object status;

	@Schema(description = "状态文案（待审核/审核通过/机器拒绝/待人工审核/人工拒绝；其他 → 空串）", example = "审核通过")
	public Object status_text;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "用户 id（null→0）", example = "0")
	public Object user_id;

	@Schema(description = "badge_name 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"新品\"}")
	public java.util.Map<String, String> badge_name_lang;

	@Schema(description = "badge_memo 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"新品\"}")
	public java.util.Map<String, String> badge_memo_lang;

	@Schema(description = "ai_refuse_reason 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"新品\"}")
	public java.util.Map<String, String> ai_refuse_reason_lang;

	@Schema(description = "manual_refuse_reason 语言切片（条件键：请求语言有非空译文才出现；{langTag: 译文}）", example = "{\"zh-CN\":\"新品\"}")
	public java.util.Map<String, String> manual_refuse_reason_lang;

	@Schema(description = "会员信息（条件键：user_id 非 0 才出现；avatar/headimgurl/nickname/user_id/username 中存在者，键排序）", example = "{\"nickname\":\"用户A\",\"user_id\":1001}")
	public java.util.Map<String, Object> userInfo;
}
