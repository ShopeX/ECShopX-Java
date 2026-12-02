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
 * 仅 OpenAPI 文档；编辑人群规则成功信封（**标准 ApiResult**，{@code ApiResult.ok(ordered)}，
 * MemberTagActionController.updateSegmentRule:352-364）。data 恒 4 键 rule_id/rule_name/description/status。
 * 证据：控制器 ordered 将 rule_id/rule_name 转字符串、description null→空串、**status 固定字符串 "success"**（非 boolean）。
 * {@code MemberTagSegmentRuleUpdateService.updateSegmentRule}（:152-157）回读 fresh 行。
 * 失败：行查无 → 422「规则不存在或无权限编辑」；更新 0 行/回读缺失 → 422「更新规则失败：未查询到更新数据」。
 * 副作用：UPDATE member_segment_rule（rule_name/description/rule_config/tag_ids/status/updated）。
 * @Activated(routeAlias="member.segment.rule.update")。
 */
@Schema(name = "MemberSegmentRuleUpdateSuccessEnvelope")
public class MemberSegmentRuleUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 4 键）")
	public MemberSegmentRuleUpdateDataDoc data;

	@Schema(name = "MemberSegmentRuleUpdateData")
	public static class MemberSegmentRuleUpdateDataDoc {

		@Schema(description = "规则主键 ID（**字符串**）", example = "1")
		public String rule_id;

		@Schema(description = "规则名称（字符串）", example = "高价值人群")
		public String rule_name;

		@Schema(description = "人群说明（null → 空串）", example = "")
		public String description;

		@Schema(description = "状态（固定字符串 success）", example = "success")
		public String status;
	}
}