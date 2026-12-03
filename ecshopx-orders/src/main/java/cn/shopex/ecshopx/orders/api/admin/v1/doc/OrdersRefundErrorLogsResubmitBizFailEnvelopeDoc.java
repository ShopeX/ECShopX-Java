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
 * 仅 OpenAPI 文档；重新提交退款业务失败信封（HTTP 仍 200）：
 * OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）渲染 BadRequest/Resource →
 * {@code {"data":{message,status_code:422}}}（嵌入码缺省 422；无字段错误/业务码）。
 * message：参数错误（id 非法/data_json 缺失・解析失败・缺 refund_bn・company_id 或非正）/ 记录不存在 /
 * 退款单不存在 / 支付完结异常退款单不支持错误日志重提，请在退款单列表操作 /
 * 支付信息未找到！/ 0元订单不支持退款 / 退款单状态更新失败 / 未查询到更新数据（错误日志 UPDATE ≠1 行或重查为空）。
 */
@Schema(
		name = "OrdersRefundErrorLogsResubmitBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class OrdersRefundErrorLogsResubmitBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersRefundErrorLogsResubmitBizFailDataDoc data;

	@Schema(name = "OrdersRefundErrorLogsResubmitBizFailData")
	public static class OrdersRefundErrorLogsResubmitBizFailDataDoc {

		@Schema(description =
				"错误文案：参数错误 / 记录不存在 / 退款单不存在 / 支付完结异常退款单不支持错误日志重提，请在退款单列表操作 /"
						+ " 支付信息未找到！ / 0元订单不支持退款 / 退款单状态更新失败 / 未查询到更新数据",
				example = "记录不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}