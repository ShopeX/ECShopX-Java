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
 * 仅 OpenAPI 文档；H5 创建订单（order_new）成功信封（标准 ApiResult，front WxappOrderController.createNewOrder）。
 * 证据：WxappOrderCreateService.createNewOrder —— registry.create **落库**（订单/订单行/库存/积分/预充点/拼团/员工购扩展）后：
 * 主形态 data 恒 5 键 {order_id（String）,pay_type（订单值回退请求值）,order_type（请求 slug）,team_id（非拼团 null）,total_fee（订单原值）}；
 * **自动支付分支**：请求 pay_type=point 且 total_fee=0 且 prescription_status=0 → doPayment（本地积分完结 pay_status=true+trade_info；
 * paypal 直接返回支付结果形态，见 OrdersFrontOrderCreatePayData）。
 * 副作用：创建订单全链写库 + 流程日志/支付提醒异步 dispatch；自动支付分支另建 trade/扣积分。
 */
@Schema(name = "OrdersFrontOrderNewSuccessEnvelope")
public class OrdersFrontOrderNewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：订单摘要（恒 5 键，主形态）/ 自动积分支付结果（仅请求 point+总额 0+非处方；paypal 返回通道形态）",
			oneOf = {
				OrdersFrontOrderNewDataDoc.class,
				OrdersFrontOrderCreateSuccessEnvelopeDoc.OrdersFrontOrderCreatePayDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontOrderNewData", description = "订单摘要（恒 5 键）")
	public static class OrdersFrontOrderNewDataDoc {

		@Schema(description = "订单 ID（字符串）", example = "202612070001")
		public String order_id;

		@Schema(description = "支付方式（订单落库值优先，空回退请求值；缺省空串）", example = "wxpay")
		public String pay_type;

		@Schema(description = "订单类型 slug（请求值）", example = "normal")
		public String order_type;

		@Schema(description = "拼团团 ID（非拼团单 null）", example = "null")
		public Object team_id;

		@Schema(description = "应付总额（分；订单原值 Long/String 随类型链）", example = "20500")
		public Object total_fee;
	}
}