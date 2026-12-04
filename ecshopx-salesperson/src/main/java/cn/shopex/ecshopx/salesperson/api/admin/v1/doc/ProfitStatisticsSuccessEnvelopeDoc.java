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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取分润统计成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 2 键 total_count（COUNT）+ list（8 键行）。**查询条件仅 date/profit_user_type/name like，无 company_id 过滤**。
 * profit_user_type 空白 → **IS NULL 筛选**（非忽略）；date 空白/0 → 上月 yyyyMM（固定 Asia/Shanghai）。
 * pageSize null/≤0 → 全量；page null → 0（MP 归一第 1 页）。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="profit.statistics.list.get")。
 */
@Schema(name = "ProfitStatisticsSuccessEnvelope")
public class ProfitStatisticsSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 2 键）")
	public ProfitStatisticsDataDoc data;

	@Schema(name = "ProfitStatisticsData")
	public static class ProfitStatisticsDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "统计行数组（8 键；空 []）")
		public java.util.List<ProfitStatisticsRowDoc> list;
	}
}
