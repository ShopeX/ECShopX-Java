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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；用户权益数据校验失败信封（**HTTP 仍 200，嵌入 422 + errors 字段错误映射**）：
 * RightsController.getRightsListData:106-166 收集 fieldErrors 抛 BadRequestException("获取权益列表出错.", fieldErrors)，
 * 经 OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE，orders.api.admin.v1 包）写出
 * {data:{message,status_code:422,errors:{字段:[validation.*]}}}。
 * 证实错误码：validation.required / validation.integer / validation.min.numeric / validation.max.numeric / validation.date。
 */
@Schema(
		name = "OrdersRightsGetdataValidationFailEnvelope",
		description = "参数校验失败（HTTP 200，data.status_code=422 + errors 字段映射）")
public class OrdersRightsGetdataValidationFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersRightsGetdataValidationFailDataDoc data;

	@Schema(name = "OrdersRightsGetdataValidationFailData")
	public static class OrdersRightsGetdataValidationFailDataDoc {

		@Schema(description = "固定文案", example = "获取权益列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description =
						"字段错误映射（键=出错字段 user_id/page/pageSize/end_time；值=错误码数组：validation.required 缺失 /"
								+ " validation.integer 非整数 / validation.min.numeric <1 / validation.max.numeric pageSize>100 /"
								+ " validation.date end_time 解析失败）",
				example = "{\"user_id\":[\"validation.required\"],\"page\":[\"validation.min.numeric\"]}")
		public Map<String, List<String>> errors;
	}
}