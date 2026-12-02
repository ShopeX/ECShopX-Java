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
 * 仅 OpenAPI 文档；规则结构成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MemberTagActionController.getRuleStructure:129-130）。data 为顶层节点数组（恒 2 个：member/order）。
 * 证据：{@code MemberTagSegmentRuleStructureService.getRuleStructure}（:37-156）返回 List.of(memberRoot, orderRoot)；
 * 会员等级选项 map_value 来自 {@code AdminMemberExportMemberCardGradesPort.getGradeListByCompanyId(companyId,false)}（grade_id/grade_name）。
 * 失败：异常 → 422「获取规则结构失败：{msg}」。副作用：只读查询会员等级，无写库。
 * @Activated(routeAlias="member.segment.rule.structure")。
 */
@Schema(name = "MemberSegmentRuleStructureSuccessEnvelope")
public class MemberSegmentRuleStructureSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "规则结构顶层节点数组（恒 2 个：member/order）")
	public List<MemberSegmentRuleStructureRowDoc> data;
}