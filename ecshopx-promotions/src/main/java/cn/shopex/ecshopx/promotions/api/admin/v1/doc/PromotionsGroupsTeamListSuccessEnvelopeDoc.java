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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；拼团数据详情成功信封（标准 ApiResult，PromotionGroupsActivityController.getPromotionGroupsTeamList）。
 * data 恒 3 键 total_count/list/groupsActivity。团行恒 14 键（created DESC，DB 分页 page 缺省 1/pageSize 缺省 20，非数字回退缺省，无最小值钳制）。
 * groupsActivity：活动查有（disabled=false）→ 24 键活动行（多语言覆盖）；查无/已禁用 → **空数组 []**。
 * **本端点无业务 422**：groupId 前导数字解析（LeadingNumberParser，非数字 → 0 → 空结果）；view/start_time/end_time 为 0/null 忽略筛选。
 * 副作用：无（只读 + 会员解密 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.groups.teamlist")。
 */
@Schema(name = "PromotionsGroupsTeamListSuccessEnvelope")
public class PromotionsGroupsTeamListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "数据（恒 3 键）")
	public PromotionsGroupsTeamListDataDoc data;

	@Schema(name = "PromotionsGroupsTeamListData")
	public static class PromotionsGroupsTeamListDataDoc {

		@Schema(description = "团总数（Long，同筛选条件 selectCount）", example = "1")
		public Long total_count;

		@Schema(description = "团行数组（恒 14 键；无数据 []）")
		public List<PromotionsGroupsTeamRowDoc> list;

		@Schema(
				ref = "#/components/schemas/PromotionsGroupsTeamActivityRow",
				description = "活动行：查有为 24 键对象（全量键见 PromotionsGroupsTeamActivityRow）；查无/已禁用 → **空数组 []**")
		public Object groupsActivity;
	}
}