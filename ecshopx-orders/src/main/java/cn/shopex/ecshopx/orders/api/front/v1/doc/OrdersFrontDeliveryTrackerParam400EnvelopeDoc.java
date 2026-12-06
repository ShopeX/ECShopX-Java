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
 * 仅 OpenAPI 文档；H5 发货单物流参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一控制器文案（DeliveryController.deliveryInfo）：缺少发货单id（delivery_id 缺失/空白）。
 * 注：trackerpull 内部「快递公司编码不能为空/快递单号编码不能为空」被 deliveryInfo 捕获为占位轨迹，不透出。
 */
@Schema(
		name = "OrdersFrontDeliveryTrackerParam400Envelope",
		description = "发货单物流参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontDeliveryTrackerParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontDeliveryTrackerParam400DataDoc data;

	@Schema(name = "OrdersFrontDeliveryTrackerParam400Data")
	public static class OrdersFrontDeliveryTrackerParam400DataDoc {

		@Schema(description = "错误文案，固定 缺少发货单id", example = "缺少发货单id")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}