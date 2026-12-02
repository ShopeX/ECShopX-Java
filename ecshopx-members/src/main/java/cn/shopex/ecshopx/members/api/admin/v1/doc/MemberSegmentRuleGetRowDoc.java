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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；人群规则详情行（data，9 键）。
 * 证据：{@code MemberTagSegmentRuleGetService.getSegmentRule}（:103-118）逐键写入：
 * rule_id/rule_name/description/condition/tag_ids/tags/status/created/updated；
 * condition 解析自 rule_config JSON（parseCondition:141-150，空/非法 → {}）+ 订单项参数富化（enrichOrderItemParams，item_name/pics）；
 * tag_ids 解析自 tag_ids JSON（parseTagIds:121-139，非法 → []）；tags 按 tag_id 查 member_tags（tag_id/tag_name 2 键）；
 * updated null/≤0 → null。类型来自 {@code MemberSegmentRule} 域。
 */
@Schema(name = "MemberSegmentRuleGetRow")
public class MemberSegmentRuleGetRowDoc {

	@Schema(description = "规则主键 ID", example = "1")
	public Long rule_id;

	@Schema(description = "规则名称（null → 空串）", example = "高价值人群")
	public String rule_name;

	@Schema(description = "人群说明（null → 空串）", example = "")
	public String description;

	@Schema(description = "规则条件（解析自 rule_config JSON 的动态条件结构；空/非法 → {}；订单项条件富化 item_name/pics）",
			example = "[]")
	public Object condition;

	@Schema(description = "标签 ID 列表（解析自 tag_ids JSON；非法 → []）")
	public List<Long> tag_ids;

	@ArraySchema(schema = @Schema(implementation = MemberSegmentRuleGetTagDoc.class),
			arraySchema = @Schema(description = "标签明细数组（tag_id/tag_name 2 键；无标签 → []）"))
	public List<MemberSegmentRuleGetTagDoc> tags;

	@Schema(description = "状态（null → 0）", example = "1")
	public Integer status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；null/≤0 → null）", example = "1700000000")
	public Long updated;

	/** tags 元素（tag_id/tag_name）。 */
	@Schema(name = "MemberSegmentRuleGetTag")
	public static class MemberSegmentRuleGetTagDoc {
		@Schema(description = "标签 ID（null → 0）", example = "1")
		public Long tag_id;
		@Schema(description = "标签名（null → 空串）", example = "高价值")
		public String tag_name;
	}
}