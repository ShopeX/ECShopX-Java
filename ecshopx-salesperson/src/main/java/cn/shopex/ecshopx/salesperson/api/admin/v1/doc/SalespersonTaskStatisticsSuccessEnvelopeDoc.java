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
 * 仅 OpenAPI 文档；获取导购任务统计列表成功信封（**非 ApiResult：控制器直接返回 {"data":payload}，无 code/msg 键**）。
 * data 恒 3 键：total_count（分页 COUNT）+ list（9 键行，times DESC）+ task（任务 13 键对象；**查无 → []**）。
 * **task_id 缺失/空白/非数字 → {total_count:0,list:[],task:[]}（不报错）**。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="salesperson.task.statistics")。
 */
@Schema(name = "SalespersonTaskStatisticsSuccessEnvelope")
public class SalespersonTaskStatisticsSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 3 键）")
	public SalespersonTaskStatisticsDataDoc data;

	@Schema(name = "SalespersonTaskStatisticsData")
	public static class SalespersonTaskStatisticsDataDoc {

		@Schema(description = "总条数（分页 COUNT；task_id 无效 → 0）", example = "1")
		public Long total_count;

		@Schema(description = "统计行数组（9 键；空 []）")
		public java.util.List<SalespersonTaskStatisticsRowDoc> list;

		@Schema(description = "任务详情（13 键对象；查无 → 空数组 []）",
				oneOf = {SalespersonTaskStatisticsTaskDoc.class, java.util.List.class})
		public Object task;
	}
}
