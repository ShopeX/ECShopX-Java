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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑人群规则请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagActionController.updateSegmentRule}（:299-365）merged(query+body，body 覆盖)；
 * {@code MemberTagSegmentRuleUpdateService.updateSegmentRule}（:49-158）：各键 submitted（键存在且非 null）才更新，**至少一项否则 422「没有需要更新的数据」**：
 * rule_name 字符串 ≤100（否则 422「规则名称不能超过100个字符」）；description 字符串 ≤255（否则 422「人群说明不能超过255个字符」）；
 * condition 须 Map/List 非空（字符串/空 → 422「规则配置不能为空」）；tag_ids（parseTagIdsForUpdate）；status 宽松 int。
 * rule_id 走 path（^-?\d+$ >0）；distributor_id 走 query（分销商范围）。company_id 由 JWT 注入（缺失/非数字 → 401 包装）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberSegmentRuleUpdateBody",
		description = "编辑人群规则请求体（rule_name/description/condition/tag_ids/status 均可选，至少一项）")
public class MemberSegmentRuleUpdateBodyDoc {

	@Schema(description = "规则名称（可选；字符串 ≤100，否则 422「规则名称不能超过100个字符」）", example = "高价值人群")
	public String rule_name;

	@Schema(description = "人群说明（可选；字符串 ≤255，否则 422「人群说明不能超过255个字符」）", example = "")
	public String description;

	@Schema(description = "规则条件（可选；须对象/数组且非空；字符串或空 → 422「规则配置不能为空」）", example = "[]")
	public Object condition;

	@Schema(description = "标签 ID 列表（可选；须数组，元素为数字或可解析为 long 的字符串，否则 422「标签ID数组必须是数组」；解析为 long 列表入库）", example = "[1,2]")
	public Object tag_ids;

	@Schema(description = "状态（可选；宽松 int）", example = "1")
	public Integer status;
}