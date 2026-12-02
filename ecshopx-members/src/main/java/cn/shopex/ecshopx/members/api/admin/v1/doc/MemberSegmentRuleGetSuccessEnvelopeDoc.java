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
 * 仅 OpenAPI 文档；人群规则详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MemberTagActionController.getSegmentRule:393）。data 为规则行（9 键）。
 * 证据：{@code MemberTagSegmentRuleGetService.getSegmentRule}（:56-118）：rule_id 非法/≤0 或行查无 → 422「规则不存在或无权限查看」；
 * 按 company_id + 分销商范围（operator_type=distributor 用 JWT distributor_id，否则 query distributor_id）匹配。
 * 副作用：只读查询 + 标签明细/订单项参数富化。@Activated(routeAlias="member.segment.rule.get")。
 */
@Schema(name = "MemberSegmentRuleGetSuccessEnvelope")
public class MemberSegmentRuleGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "人群规则详情（9 键）")
	public MemberSegmentRuleGetRowDoc data;
}