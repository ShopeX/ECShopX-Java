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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；积分总览成功响应（**裸 JSON {data:{...}}，非 ApiResult 信封**，
 * PointMemberController.getPointCountIndex:163-169）。data 恒 3 键 can_use/total/used
 * （PointMemberPointCountReadService.getMemberPointTotal:35-56 → PointMemberLogMapper.selectPointCountSummaryByCompanyId）：
 * 全公司 point_member_log 聚合——total=Σincome、used=Σoutcome、can_use=total−used（COALESCE 0，恒 Long，无记录全 0）。
 * 副作用：无（只读聚合）；GET 不触发 @ShopLog。@Activated(routeAlias="member.pointcount.index")。
 */
@Schema(name = "PointMemberPointCountIndexSuccess")
public class PointMemberPointCountIndexSuccessDoc {

	@Schema(description = "积分总览（恒 3 键）")
	public PointMemberPointCountIndexDataDoc data;

	@Schema(name = "PointMemberPointCountIndexData")
	public static class PointMemberPointCountIndexDataDoc {

		@Schema(description = "可用积分（Long；Σincome−Σoutcome，可为负；无记录 0）", example = "900")
		public Long can_use;

		@Schema(description = "累计获得积分（Long；Σincome；无记录 0）", example = "1000")
		public Long total;

		@Schema(description = "累计消耗积分（Long；Σoutcome；无记录 0）", example = "100")
		public Long used;
	}
}