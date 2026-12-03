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
 * 仅 OpenAPI 文档；获取任务佣金记录成功信封（**标准 ApiResult**，BrokerageController.getTaskBrokerageList:912）。
 * data 恒 2 键 total_count（Long）/list（行恒 16 键，见 PopularizeTaskBrokerageLogsRow）。
 * promoter_mobile 非空白且非"0" → 加密查会员，**查无 → 直接返回 total_count=0、list=[]**。
 * 过滤 company_id + user_id + order_id 精确 + item_name contains + status 精确 + updated ≥/≤ + plan_date（月末归一）；
 * created DESC，DB 分页。副作用：无（只读 + 会员手机号批量解密）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="popularize.task.brokerage.logs")。
 */
@Schema(name = "PopularizeTaskBrokerageLogsListSuccessEnvelope")
public class PopularizeTaskBrokerageLogsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizeTaskBrokerageLogsListDataDoc data;

	@Schema(name = "PopularizeTaskBrokerageLogsListData")
	public static class PopularizeTaskBrokerageLogsListDataDoc {

		@Schema(description = "总条数（Long；手机号查无恒 0）", example = "1")
		public Long total_count;

		@Schema(description = "任务佣金记录行数组（恒 16 键；无数据 []）")
		public List<PopularizeTaskBrokerageLogsRowDoc> list;
	}
}