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
 * 仅 OpenAPI 文档；H5 创建订单（order_new）参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案：身份证格式错误（iscrossborder=1）；推荐加购 7 条（同 OrdersFrontFreightFeeParam400Envelope）；
 * 自动支付分支：无此类型支付（paypal 之外未知 effectivePayType 不可达——仅 point 触发；保留证据说明）。
 * 本端点不处理 epidemic_register_info / auth_code / adapay pay_channel 校验（相关 400 文案不可达）。
 */
@Schema(
		name = "OrdersFrontOrderNewParam400Envelope",
		description = "创建订单参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontOrderNewParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderNewParam400DataDoc data;

	@Schema(name = "OrdersFrontOrderNewParam400Data")
	public static class OrdersFrontOrderNewParam400DataDoc {

		@Schema(description = "错误文案（身份证格式错误 / 推荐加购系列）", example = "身份证格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}