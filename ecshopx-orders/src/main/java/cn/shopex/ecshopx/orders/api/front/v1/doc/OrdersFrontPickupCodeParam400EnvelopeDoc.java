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
 * 仅 OpenAPI 文档；H5 提货码参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappOrderPickupCodeService）：订单号必填（path 空串/\"0\"）；
 * 此订单不存在！（纯空白/非 Long/assoc 查无）。
 */
@Schema(
		name = "OrdersFrontPickupCodeParam400Envelope",
		description = "提货码参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontPickupCodeParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPickupCodeParam400DataDoc data;

	@Schema(name = "OrdersFrontPickupCodeParam400Data")
	public static class OrdersFrontPickupCodeParam400DataDoc {

		@Schema(description = "错误文案（订单号必填 / 此订单不存在！）", example = "此订单不存在！")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}