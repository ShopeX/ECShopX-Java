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
 * 仅 OpenAPI 文档；H5 购物车行挂促销成功信封（标准 ApiResult，front CartController.updateCartItemPromotion）。
 * 证据：控制器恒返回 ApiResult.ok(Map.of("status", true))——data 恒 1 键 status=true。
 * 副作用：UPDATE orders_cart.activity_id=入参活动 ID、activity_type=goods_promotion、updated=now
 * （WHERE cart_id+company+user+shop_type[+claims wxa_appid]）。
 * 校验失败 → 嵌入 422（见 BizFail 信封）；鉴权失败 → 真实 401/403。
 */
@Schema(name = "OrdersFrontCartPromotionSuccessEnvelope")
public class OrdersFrontCartPromotionSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "挂促销结果（恒 1 键）")
	public OrdersFrontCartPromotionDataDoc data;

	@Schema(name = "OrdersFrontCartPromotionData")
	public static class OrdersFrontCartPromotionDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}