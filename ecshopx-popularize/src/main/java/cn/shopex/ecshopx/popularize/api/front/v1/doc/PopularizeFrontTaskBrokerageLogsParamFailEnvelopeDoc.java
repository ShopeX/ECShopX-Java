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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；任务佣金日志分页参数失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（BrokerageController.getTaskBrokerageList 直接抛 ResourceException）：
 * 分页参数错误（page 缺失/空白/非整数/&lt;1）；每页最多查询50条数据（pageSize 缺失/空白/非整数/&lt;1/&gt;50）。
 *
 * <p>服务内的 {@code BadRequestException("时间筛选格式错误")} 在本端点**不可达**：
 * 控制器先 try/catch 解析时间区间，失败即降级为不加时间过滤。
 */
@Schema(
		name = "PopularizeFrontTaskBrokerageLogsParamFailEnvelope",
		description = "任务佣金日志分页参数失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontTaskBrokerageLogsParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontTaskBrokerageLogsParamFailDataDoc data;

	@Schema(name = "PopularizeFrontTaskBrokerageLogsParamFailData")
	public static class PopularizeFrontTaskBrokerageLogsParamFailDataDoc {

		@Schema(description = "错误文案（分页参数错误 / 每页最多查询50条数据）", example = "分页参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}