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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取任务佣金统计成功信封（**标准 ApiResult**，BrokerageController.getTaskBrokerageCountList:973）。
 * data 恒 2 键 total_count（Long）/list（行 20 键基础，上限 21，见 PopularizeTaskBrokerageCountRow）。
 * promoter_mobile 非空白 → 加密查会员，**查无 → 直接返回 total_count=0、list=[]**（不查统计）。
 * 过滤 company_id + user_id + item_name contains + updated ≥/≤ + plan_date（月末归一）；created DESC，DB 分页。
 * 副作用：无（只读 + 会员/订单/售后批量 lookup）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="popularize.task.brokerage.count")。
 */
@Schema(name = "PopularizeTaskBrokerageCountListSuccessEnvelope")
public class PopularizeTaskBrokerageCountListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizeTaskBrokerageCountListDataDoc data;

	@Schema(name = "PopularizeTaskBrokerageCountListData")
	public static class PopularizeTaskBrokerageCountListDataDoc {

		@Schema(description = "总条数（Long；手机号查无恒 0）", example = "1")
		public Long total_count;

		@Schema(description = "任务佣金统计行数组（20 键基础，上限 21；无数据 []）")
		public List<PopularizeTaskBrokerageCountRowDoc> list;
	}
}