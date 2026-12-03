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
 * 仅 OpenAPI 文档；支付单状态 BadRequest 失败信封（**HTTP 仍 200，嵌入 400**）：
 * 方法级 @DingoResponse badRequest=DINGO_400 → {@code GlobalExceptionHandler.handleBadRequest}
 * dingoStyleError(msg, embedded ?? 400)，写出 {@code {"data":{message,status_code:400}}}。
 * 来源：pay_type 缺失/未知（「无此类型支付！」）、微信配置/查询失败（「不支持支付服务，请联系商家」/「支付失败」）、
 * adapay/bspay 公司内 trade 查无（「交易ID不存在」）、通道配置/查询失败（「请检查adapay支付配置」/「请先配置支付信息」/
 * 「缺少原交易信息，无法查询斗拱订单」/「AdaPay 查询失败」/「斗拱查询失败」）、chinaums 配置/transaction_id 缺失/查询失败。
 */
@Schema(name = "OrdersPayOrderInfoBadFailEnvelope", description = "BadRequest 失败（HTTP 200，data.status_code=400）")
public class OrdersPayOrderInfoBadFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersPayOrderInfoBadFailDataDoc data;

	@Schema(name = "OrdersPayOrderInfoBadFailData")
	public static class OrdersPayOrderInfoBadFailDataDoc {

		@Schema(
				description =
						"错误文案：无此类型支付！ / 不支持支付服务，请联系商家 / 支付失败 / 交易ID不存在 / 请检查adapay支付配置 /"
								+ " AdaPay 查询失败 / 请先配置支付信息 / 缺少原交易信息，无法查询斗拱订单 / 斗拱查询失败 /"
								+ " 请检查银联支付相关配置是否完成 / 交易缺少 transaction_id / 银联商务订单查询签名失败 /"
								+ " 银联商务订单查询参数错误 / 银联商务订单查询无响应",
				example = "无此类型支付！")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}