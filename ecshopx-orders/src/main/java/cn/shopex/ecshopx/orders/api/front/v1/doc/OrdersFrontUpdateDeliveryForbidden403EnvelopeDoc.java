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
 * 仅 OpenAPI 文档；H5 更新自配送权限失败信封（**HTTP 仍 200**，GlobalExceptionHandler.handleForbidden DINGO 路径：
 * ForbiddenException → {"data":{message,status_code:403}}，无 code/msg 键）。
 * 唯一文案（WxappFrontMerchantSelfDeliveryAccessGuard.assertAuthorizedForDeliveryId → assertAuthorizedForOrder）：无权操作该单据。
 * 触发条件（任一）：订单 receipt_type≠merchant；claims.user_id≤0；会员手机号缺失；手机号未匹配 self_delivery_staff；
 * staff 行无 operator_id；operators 表无 self_delivery_staff 运营商；订单 distributor_id≤0 或不在运营商 distributor_ids 授权集内。
 * （发货单查无 → 422 发货单不存在；guard 订单查无 → 422 此订单不存在！。）
 */
@Schema(
		name = "OrdersFrontUpdateDeliveryForbidden403Envelope",
		description = "更新自配送权限失败信封（HTTP 200，data.status_code=403）")
public class OrdersFrontUpdateDeliveryForbidden403EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontUpdateDeliveryForbidden403DataDoc data;

	@Schema(name = "OrdersFrontUpdateDeliveryForbidden403Data")
	public static class OrdersFrontUpdateDeliveryForbidden403DataDoc {

		@Schema(description = "错误文案，固定 无权操作该单据", example = "无权操作该单据")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}