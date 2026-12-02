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
import java.util.List;

/**
 * 仅 OpenAPI 文档；规则结构顶层节点（data 数组元素，恒 2 个：member / order）。
 * 证据：{@code MemberTagSegmentRuleStructureService.getRuleStructure}（:70-152）：
 * memberRoot{type=member,total_condition=[],sub=[birthday,grade,point]}；
 * orderRoot{type=order,total_condition=[timeRange],sub=[perOrder,sumaryOrder,orderItem,hasOrder]}。
 * 键名为代码硬编码（注意 lebel 为源码原样拼写，非 label）。
 */
@Schema(name = "MemberSegmentRuleStructureRow")
public class MemberSegmentRuleStructureRowDoc {

	@Schema(description = "顶层类型：member（会员条件）/ order（订单条件）", example = "member")
	public String type;

	@Schema(description = "总条件数组（member 恒 []；order 恒 1 个 timeRange 元素）")
	public List<MemberSegmentRuleStructureTotalConditionDoc> total_condition;

	@Schema(description = "子条件数组（member 3 个：birthday/grade/point；order 4 个：perOrder/sumaryOrder/orderItem/hasOrder）")
	public List<MemberSegmentRuleStructureSubDoc> sub;

	/** total_condition 元素（condition_type/lebel/unit）。 */
	@Schema(name = "MemberSegmentRuleStructureTotalCondition")
	public static class MemberSegmentRuleStructureTotalConditionDoc {

		@Schema(description = "条件类型（order 总条件固定 timeRange）", example = "timeRange")
		public String condition_type;

		@Schema(description = "显示名（源码键 lebel）", example = "订单时间范围")
		public String lebel;

		@Schema(description = "单位（order 总条件为空串）", example = "")
		public String unit;
	}

	/** sub 元素（type/lebel/condition_type 必有；unit/map_value 按子类型条件出现）。 */
	@Schema(name = "MemberSegmentRuleStructureSub")
	public static class MemberSegmentRuleStructureSubDoc {

		@Schema(
				description = "子条件类型：birthday/grade/point（member）；perOrder/sumaryOrder/orderItem/hasOrder（order）",
				example = "grade")
		public String type;

		@Schema(description = "显示名（源码键 lebel）：生日/会员等级/会员积分/单笔金额/累计金额/下单商品/商城有下单", example = "会员等级")
		public String lebel;

		@Schema(
				description = "条件类型：timeRange（birthday）/mapping（grade）/number_rang（point,perOrder,sumaryOrder）/number_items（orderItem）/radio（hasOrder）",
				example = "mapping")
		public String condition_type;

		@Schema(description = "单位（仅 point=积分、perOrder=元 出现；其余子类型无此键）", example = "积分")
		public String unit;

		@Schema(
				description =
						"映射值（多态，按子类型）：grade → 数组 [{id:long, name:string}]（会员等级选项，来自 getGradeListByCompanyId）；"
								+ "hasOrder → 数组 [{id:long, name:string, is_default:int}]（否 id=0/is_default=1，是 id=1/is_default=0）；"
								+ "sumaryOrder → 字符串「元」；orderItem → 字符串「」；birthday/point/perOrder 无此键。"
								+ "证据：getRuleStructure:86/122/129/136-147。",
				example = "[{\"id\":1,\"name\":\"普通会员\"}]")
		public Object map_value;
	}
}