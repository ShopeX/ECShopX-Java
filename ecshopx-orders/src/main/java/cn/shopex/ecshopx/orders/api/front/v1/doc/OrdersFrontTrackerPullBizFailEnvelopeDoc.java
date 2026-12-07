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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 物流跟踪业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappOrderTrackerPullService）：无此类型订单！（order_type 非 membercard 且不在 normal 实体管线）；
 * 订单不存在（bundle 构建失败/orderInfo 空，membercard 除外——空 orderInfo 走占位轨迹）。
 * **嵌入 400**：supplier_order/参数错误（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontTrackerPullBizFailEnvelope",
		description = "物流跟踪业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontTrackerPullBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontTrackerPullBizFailDataDoc data;

	@Schema(name = "OrdersFrontTrackerPullBizFailData")
	public static class OrdersFrontTrackerPullBizFailDataDoc {

		@Schema(description = "错误文案（无此类型订单！ / 订单不存在）", example = "订单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}