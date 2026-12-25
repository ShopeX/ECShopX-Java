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
 * 仅 OpenAPI 文档；H5 用户评价参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappTradeRateAddRateService）：order_id 必填 / order_id 格式错误 / rates 不能为空 / rates 格式错误 /
 * item_id 无效 / content 不能为空 / star 无效（非精确整数或不在 1–5）/ pics 格式错误。
 */
@Schema(
		name = "OrdersFrontRateCreateParam400Envelope",
		description = "用户评价参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontRateCreateParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRateCreateParam400DataDoc data;

	@Schema(name = "OrdersFrontRateCreateParam400Data")
	public static class OrdersFrontRateCreateParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举 8 条）", example = "rates 不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}