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
 * 仅 OpenAPI 文档；预览人群规则成功信封（**标准 ApiResult**，{@code ApiResult.ok(ordered)}，
 * MemberTagActionController.previewSegmentRule:161-165）。data 恒 2 键 matched_count/user_ids。
 * 证据：{@code MemberTagSegmentRuleCreateService.previewSegmentRule}（:152-155）：
 * matched_count = userIds.size()（int）；user_ids = new ArrayList<>(userIds)（List<Long>，去重升序，
 * 来自 {@code MemberSegmentRuleMatchedUsersQueryService.queryMatchedUserIds} 多顶层类型交集 + dedupeSorted）。
 * 失败：condition 非法 → 422；查询异常 → 422「查询失败：{msg}」；不支持的规则类型 → 422。
 * 副作用：只读查询（JdbcTemplate 跨 members/point_member/orders 等表），无写库。
 * @Activated(routeAlias="member.segment.rule.preview")。
 */
@Schema(name = "MemberSegmentRulePreviewSuccessEnvelope")
public class MemberSegmentRulePreviewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "预览结果（恒 2 键）")
	public MemberSegmentRulePreviewDataDoc data;

	@Schema(name = "MemberSegmentRulePreviewData")
	public static class MemberSegmentRulePreviewDataDoc {

		@Schema(description = "匹配用户数（user_ids.size()）", example = "2")
		public Integer matched_count;

		@Schema(description = "匹配用户 ID 列表（long；多顶层条件交集，去重升序；无匹配 → []）")
		public List<Long> user_ids;
	}
}