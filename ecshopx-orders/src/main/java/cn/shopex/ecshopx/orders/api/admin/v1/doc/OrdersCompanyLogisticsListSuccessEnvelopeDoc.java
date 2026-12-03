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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；公司启用物流成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CompanyRelLogisticsController.getCompanyLogisticsList:248-250）。data 恒 2 键 total_count/list。
 * 证据：{@code CompanyRelLogisticsAdminListService.getCompanyLogisticsList}（:113-116）：
 * total_count（long，物流公司总数经筛选增减 + 其他行）；list=启用行（is_enable=true，按 corp_name 首字符排序）+ 未启用行，
 * 无 corp_name 筛选且 status 非筛选态或 status=1 时前插虚拟「其他」行。
 * status 筛选：1 仅启用、2 仅未启用、null/空白/0/非数字 不筛选。corp_name 精确匹配简称（启用行始终保留）。
 * 失败：company_id 超 int → 422「参数错误」。副作用：只读查询。@Activated(routeAlias="company.logistics.list")。
 */
@Schema(name = "OrdersCompanyLogisticsListSuccessEnvelope")
public class OrdersCompanyLogisticsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public OrdersCompanyLogisticsListDataDoc data;

	@Schema(name = "OrdersCompanyLogisticsListData")
	public static class OrdersCompanyLogisticsListDataDoc {

		@Schema(description = "总条数（long；物流公司总数经筛选增减，含其他行）", example = "20")
		public Long total_count;

		@Schema(description = "物流行数组（启用行在前含 is_enable，未启用行在后；首页可前插虚拟其他行；异构见 OrdersCompanyLogisticsListRow）")
		public List<OrdersCompanyLogisticsListRowDoc> list;
	}
}