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
 * 仅 OpenAPI 文档；退款单状态 BadRequest 失败信封（**HTTP 仍 200**）：
 * 方法级 @DingoResponse badRequest=DINGO_400 → dingoStyleError(msg, embedded ?? 400)。
 * **注意嵌入码分叉**：pay_type 缺失/未知 → BadRequestException("无此类型支付！", **500**) → data.status_code=500（无 code 键）；
 * 其余 BadRequest（微信配置/查询失败、chinaums 校验/查询失败）嵌入 400。
 */
@Schema(
		name = "OrdersRefundOrderInfoBadFailEnvelope",
		description = "BadRequest 失败（HTTP 200；data.status_code=400，pay_type 缺失/未知时 500）")
public class OrdersRefundOrderInfoBadFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersRefundOrderInfoBadFailDataDoc data;

	@Schema(name = "OrdersRefundOrderInfoBadFailData")
	public static class OrdersRefundOrderInfoBadFailDataDoc {

		@Schema(
				description =
						"错误文案：无此类型支付！〔嵌入 500〕 / 不支持支付服务，请联系商家 / 支付失败 / 退款单不存在 /"
								+ " 退款缺少 refund_id / 请检查银联支付相关配置是否完成 / 银联商务退款查询签名失败〔及参数错误/无响应〕",
				example = "退款单不存在")
		public String message;

		@Schema(description = "嵌入状态码：400（常规）；**pay_type 缺失/未知 → 500**（HTTP 均仍为 200）", example = "400")
		public Integer status_code;
	}
}