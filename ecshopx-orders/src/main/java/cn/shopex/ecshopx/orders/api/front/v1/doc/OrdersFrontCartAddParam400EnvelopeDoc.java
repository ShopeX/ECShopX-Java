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
 * 仅 OpenAPI 文档；H5 加购参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * OrdersFrontV1BadRequestFieldErrorsAdvice / GlobalExceptionHandler → {"data":{message,status_code:400}}，
 * 本端点 BadRequestException 均无 fieldErrors，不展开 errors 键）。
 * 可证文案：参数非法（item_id 非 Long / package items_id 非法 JSON / iscrossborder/isShopScreen 非整数 / num 非数字）；
 * 提交购物车数据有误（item_id≤0 / num 缺失 / num≤0 且无已有行 / items 元素非对象）；
 * 数量不能少于起订量（checkStartNum：start_num>0 且 num<start_num）。
 */
@Schema(
		name = "OrdersFrontCartAddParam400Envelope",
		description = "加购参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontCartAddParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartAddParam400DataDoc data;

	@Schema(name = "OrdersFrontCartAddParam400Data")
	public static class OrdersFrontCartAddParam400DataDoc {

		@Schema(description = "错误文案（参数非法 / 提交购物车数据有误 / 数量不能少于起订量）", example = "参数非法")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}