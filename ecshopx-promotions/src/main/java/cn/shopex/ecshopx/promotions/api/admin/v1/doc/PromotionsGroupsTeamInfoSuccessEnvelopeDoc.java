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
 * 仅 OpenAPI 文档；拼团成员成功信封（标准 ApiResult，PromotionGroupsActivityController.getPromotionGroupsTeamInfo）。
 * data 恒 3 键 total_count/list/teamInfo。成员行恒 43 键（m_/o_ 合并，见 PromotionsGroupsTeamMemberRow）；
 * join_time DESC，LIMIT offset,pageSize（page 缺省 1/pageSize 缺省 20，非数字回退，无最小值钳制）。
 * teamInfo：团查有（company+team_id LIMIT 1）→ 13 键团行（**无 username**，与团列表 14 键不同）；查无 → **空数组 []**。
 * **本端点无业务 422**：teamId 原样字符串匹配；order_id 空串/0 忽略筛选。
 * 副作用：无（只读 + 会员解密 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.groups.teaminfo")。
 */
@Schema(name = "PromotionsGroupsTeamInfoSuccessEnvelope")
public class PromotionsGroupsTeamInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "数据（恒 3 键）")
	public PromotionsGroupsTeamInfoDataDoc data;

	@Schema(name = "PromotionsGroupsTeamInfoData")
	public static class PromotionsGroupsTeamInfoDataDoc {

		@Schema(description = "成员总数（Long，同筛选条件 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "成员行数组（恒 43 键；无数据 []）")
		public List<PromotionsGroupsTeamMemberRowDoc> list;

		@Schema(
				ref = "#/components/schemas/PromotionsGroupsTeamBaseRow",
				description = "团行：查有为 13 键对象（无 username，全量键见 PromotionsGroupsTeamBaseRow）；查无 → **空数组 []**")
		public Object teamInfo;
	}
}