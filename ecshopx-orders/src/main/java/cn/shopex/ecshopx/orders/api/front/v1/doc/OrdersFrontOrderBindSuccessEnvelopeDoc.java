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
 * 仅 OpenAPI 文档；H5 绑定订单成功信封（标准 ApiResult，front WxappOrderController.bindUserOrder）。
 * 证据：控制器恒返回 data={status:true}（服务成功后）。
 * 副作用（@Transactional）：四表 user_id/mobile 回写（normal_orders/order_associations/normal_orders_items/trade〔存在时〕）+
 * 售后单绑定 + 新客标签 reconcile（SOURCE_BIND）。
 */
@Schema(name = "OrdersFrontOrderBindSuccessEnvelope")
public class OrdersFrontOrderBindSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定结果（恒 1 键）")
	public OrdersFrontOrderBindDataDoc data;

	@Schema(name = "OrdersFrontOrderBindData")
	public static class OrdersFrontOrderBindDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}