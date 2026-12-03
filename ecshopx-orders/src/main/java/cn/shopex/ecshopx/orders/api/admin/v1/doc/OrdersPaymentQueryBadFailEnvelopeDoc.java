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
 * 仅 OpenAPI 文档；支付结果查询 BadRequest 失败信封（**HTTP 仍 200，嵌入 400**）：
 * 方法级 @DingoResponse badRequest=DINGO_400 → {@code GlobalExceptionHandler.handleBadRequest}
 * dingoStyleError(msg, embedded ?? 400)，写出 {@code {"data":{message,status_code:400}}}。
 * 来源：trade_id 键存在但空/\"0\"、trade 查无（「支付单不存在」，嵌入 400）；通道查询运行时异常归一「支付失败」（嵌入 400）；
 * finalize CAS「更新已处理，不需要更新」/「交易单状态更新失败」（BadRequest 无嵌入码 → 400）。
 */
@Schema(name = "OrdersPaymentQueryBadFailEnvelope", description = "BadRequest 失败（HTTP 200，data.status_code=400）")
public class OrdersPaymentQueryBadFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersPaymentQueryBadFailDataDoc data;

	@Schema(name = "OrdersPaymentQueryBadFailData")
	public static class OrdersPaymentQueryBadFailDataDoc {

		@Schema(description = "错误文案：支付单不存在 / 支付失败 / 更新已处理，不需要更新 / 交易单状态更新失败", example = "支付单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}