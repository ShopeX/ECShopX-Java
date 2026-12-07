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
 * 仅 OpenAPI 文档；H5 物流跟踪参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappOrderTrackerPullService）：暂不支持该订单类型的物流查询（order_type=supplier_order）；
 * 参数错误（order_id 缺失/空白/非 Long）。
 * **嵌入 422**：无此类型订单！/订单不存在（ResourceException，见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontTrackerPullParam400Envelope",
		description = "物流跟踪参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontTrackerPullParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontTrackerPullParam400DataDoc data;

	@Schema(name = "OrdersFrontTrackerPullParam400Data")
	public static class OrdersFrontTrackerPullParam400DataDoc {

		@Schema(description = "错误文案（暂不支持该订单类型的物流查询 / 参数错误）", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}