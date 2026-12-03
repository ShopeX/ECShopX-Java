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

/**
 * 仅 OpenAPI 文档；获取任务佣金记录参数失败信封（HTTP 仍 200）：
 * BadRequestException → 方法级 DINGO_422 → {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：分页参数错误（page/pageSize 缺失/非整数/<1）/ 每页最多查询50条数据（pageSize>50）/
 * 时间筛选格式错误（time_start/time_end 成对但格式非法，buildLogsListFilter 捕获后转 BadRequest）。
 */
@Schema(
		name = "PopularizeTaskBrokerageLogsListBizFailEnvelope",
		description = "参数失败（HTTP 200，data.status_code=422）")
public class PopularizeTaskBrokerageLogsListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeTaskBrokerageLogsListBizFailDataDoc data;

	@Schema(name = "PopularizeTaskBrokerageLogsListBizFailData")
	public static class PopularizeTaskBrokerageLogsListBizFailDataDoc {

		@Schema(description = "错误文案：分页参数错误 / 每页最多查询50条数据 / 时间筛选格式错误", example = "时间筛选格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}