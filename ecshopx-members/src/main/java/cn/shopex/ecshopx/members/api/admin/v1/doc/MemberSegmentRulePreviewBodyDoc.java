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
 * 仅 OpenAPI 文档；预览人群规则请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagActionController.previewSegmentRule}（:130-166）merged=query+body（body 覆盖）；
 * {@code MemberTagSegmentRuleCreateService.previewSegmentRule}（:143-160）仅读取 condition 与 distributor_id：
 * condition 必填（parsePreviewConditionToJsonNode:162-171：null/字符串 → 422「规则配置必填且必须是数组」；
 * validateConditionShape:198-202 非数组 → 同文案；validateConditionNonEmpty:204-208 空数组 → 422「规则配置不能为空」）；
 * distributor_id 可选（resolveDistributorId:282-290：operator_type=distributor 用 JWT，否则 merged 值宽松 int → long）。
 * condition 动态嵌套结构见 {@code MemberSegmentRuleMatchedUsersQueryService.queryMatchedUserIds}（:46-79）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberSegmentRulePreviewBody",
		description = "预览人群规则请求体（condition 必填非空数组；distributor_id 可选，query 与 body 等价、body 覆盖）")
public class MemberSegmentRulePreviewBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description =
					"规则条件（必填；须非空数组：null/字符串/非数组 → 422「规则配置必填且必须是数组」，空数组 → 422「规则配置不能为空」）。"
							+ "动态嵌套结构：顶层元素 {type: member|order（其它 → 422「不支持的规则类型: {type}」）, sub: 非空数组, total_condition: 数组}；"
							+ "member 的 sub 元素 {type: birthday|grade|point, params: 数组}；order 的 sub 元素 {type, params} + total_condition 首元素"
							+ " {condition_type: timeRange, params: [start,end]}。params 按子类型宽松解析（asLong）。"
							+ "证据：MemberSegmentRuleMatchedUsersQueryService.queryMatchedUserIds:46-79 / queryMemberType:81-109。",
			example = "[{\"type\":\"member\",\"sub\":[{\"type\":\"grade\",\"params\":[1]}]}]")
	public Object condition;

	@Schema(
			description =
					"分销商/门店 ID（可选；宽松 int，字符串或数字 → long；operator_type=distributor 时用 JWT distributor_id，否则用本值；"
							+ "query 与 body 等价、body 覆盖）",
			example = "1")
	public Object distributor_id;
}