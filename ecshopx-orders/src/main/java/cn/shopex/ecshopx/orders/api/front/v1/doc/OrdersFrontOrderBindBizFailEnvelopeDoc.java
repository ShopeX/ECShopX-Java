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
 * 仅 OpenAPI 文档；H5 绑定订单业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappOrderController.bindUserOrder / WxappOrderBindUserOrderService.bindUserOrder）：
 * 还未授权，请授权手机号！（claims.user_id≤0）；订单不存在或者验证码错误（order_id 非 Long / 订单+bind_auth_code 未命中）；
 * 该订单已绑定用户（订单 user_id>0）；绑定的用户不存在（JWT 会员查无/user_id≤0）；
 * 订单不存在（normal_orders UPDATE 0 行）；订单关联信息不存在（assoc UPDATE 0 行）；
 * 未查询到更新数据（items UPDATE 0 行 / trade 存在但 UPDATE 0 行）。
 */
@Schema(
		name = "OrdersFrontOrderBindBizFailEnvelope",
		description = "绑定订单业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderBindBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderBindBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderBindBizFailData")
	public static class OrdersFrontOrderBindBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 7 条）", example = "订单不存在或者验证码错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}