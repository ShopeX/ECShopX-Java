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
 * 仅 OpenAPI 文档；H5 更新自配送参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（AdminOrderUpdateDeliveryService.updateMerchantBranch / resolveSelfDeliveryOperatorId）：
 * 自配送状态必填（self_delivery_status 缺失/空白）；自配送状态无效（非 PACKAGED/DELIVERING/DONE/CONFIRMING，大小写敏感）；
 * 配送员标识无效（self_delivery_operator_id 字符串非数字/非字符串非数字类型）。
 */
@Schema(
		name = "OrdersFrontUpdateDeliveryParam400Envelope",
		description = "更新自配送参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontUpdateDeliveryParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontUpdateDeliveryParam400DataDoc data;

	@Schema(name = "OrdersFrontUpdateDeliveryParam400Data")
	public static class OrdersFrontUpdateDeliveryParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举 3 条）", example = "自配送状态无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}