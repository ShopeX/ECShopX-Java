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

/**
 * 仅 OpenAPI 文档；评价详情 Dingo 业务失败信封（HTTP 仍 200）：
 * OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）渲染 BadRequest/Resource →
 * {@code {"data":{message,status_code}}}（嵌入码缺省 422；本端点三类失败均无嵌入码/字段错误/业务码）。
 * message：「评价不存在或无权限」（rate_id+company_id 查无）/「参数缺失」（rate_id 空白）/「参数格式错误」（非数字）。
 * **方法级 DINGO_400 声明被本 Advice 抢先接管，实际嵌入 422 而非 400**。
 */
@Schema(
		name = "OrdersTradeRateDetailBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class OrdersTradeRateDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersTradeRateDetailBizFailDataDoc data;

	@Schema(name = "OrdersTradeRateDetailBizFailData")
	public static class OrdersTradeRateDetailBizFailDataDoc {

		@Schema(description = "错误文案：评价不存在或无权限 / 参数缺失 / 参数格式错误", example = "评价不存在或无权限")
		public String message;

		@Schema(description = "嵌入状态码（本端点恒 422；DINGO_400 被 Advice 覆盖）", example = "422")
		public Integer status_code;
	}
}