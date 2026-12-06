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
 * 仅 OpenAPI 文档；H5 订单列表业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（WxappOrderListTypeDispatchService）：无此类型订单！
 * （order_type=supplier_order/membercard（大小写不敏感）或 registry 未注册类型/解析为 SUPPLIER_ORDER/MEMBERCARD 执行器）。
 * 过滤参数均宽松解析（时间表达式失败回退 Long、非法忽略），不产生业务失败。
 */
@Schema(
		name = "OrdersFrontOrderListBizFailEnvelope",
		description = "订单列表业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderListBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderListBizFailData")
	public static class OrdersFrontOrderListBizFailDataDoc {

		@Schema(description = "错误文案，固定 无此类型订单！", example = "无此类型订单！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}