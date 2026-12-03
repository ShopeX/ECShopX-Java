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
 * 仅 OpenAPI 文档；回复评价业务失败信封（HTTP 仍 200）：
 * OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）渲染 BadRequest/Resource →
 * {@code {"data":{message,status_code:422}}}（嵌入码缺省 422；无字段错误/业务码）。
 * message：「回复必填」（content 空白）/「评价ID异常」（rate_id null/空白/非数字）/
 * 「操作员信息异常」（JWT operator_id 缺失/非数字）/「未查询到更新数据」（rate_id+company_id 更新 0 行，事务回滚）。
 */
@Schema(
		name = "OrdersTradeRateReplyBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class OrdersTradeRateReplyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersTradeRateReplyBizFailDataDoc data;

	@Schema(name = "OrdersTradeRateReplyBizFailData")
	public static class OrdersTradeRateReplyBizFailDataDoc {

		@Schema(description = "错误文案：回复必填 / 评价ID异常 / 操作员信息异常 / 未查询到更新数据", example = "回复必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}