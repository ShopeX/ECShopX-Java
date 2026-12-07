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
 * 仅 OpenAPI 文档；H5 提货码成功信封（标准 ApiResult，front WxappOrderController.getOrderPickupCode）。
 * 证据：WxappOrderPickupCodeService.getOrderPickupCode —— 成功恒返回 true → data 恒 1 键 {status:true}。
 * **提货码不在响应中**：12 位码（ziti_code + 6 位随机）经短信模板 order_pickup 发送至订单 mobile。
 * 副作用（GET 有写）：Redis admin-pickupcode:{order}|{phone} 写 12 位码 TTL 1800s（TTL>240s → 422 发送过于频繁）；
 * 自提二维码映射 saveZitiCodeOrderMapping TTL 1800s；场景短信发送（第三方）。
 */
@Schema(name = "OrdersFrontPickupCodeSuccessEnvelope")
public class OrdersFrontPickupCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送结果（恒 1 键）")
	public OrdersFrontPickupCodeDataDoc data;

	@Schema(name = "OrdersFrontPickupCodeData")
	public static class OrdersFrontPickupCodeDataDoc {

		@Schema(description = "恒 true（提货码经短信发送，不在响应中）", example = "true")
		public Boolean status;
	}
}