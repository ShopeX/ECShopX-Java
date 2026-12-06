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
 * 仅 OpenAPI 文档；H5 取消配送权限失败信封（**HTTP 仍 200**，GlobalExceptionHandler.handleForbidden DINGO 路径：
 * ForbiddenException → {"data":{message,status_code:403}}，无 code/msg 键）。
 * 唯一文案（WxappFrontMerchantSelfDeliveryAccessGuard）：无权操作该单据
 * （receipt_type≠merchant / user_id≤0 / 会员 mobile 空 / 非自配送员 / operator 无有效 ID /
 * 订单 distributor_id≤0 或不在配送员归属店铺集合）。
 */
@Schema(
		name = "OrdersFrontCancelDeliveryStaffForbidden403Envelope",
		description = "取消配送权限失败信封（HTTP 200，data.status_code=403）")
public class OrdersFrontCancelDeliveryStaffForbidden403EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCancelDeliveryStaffForbidden403DataDoc data;

	@Schema(name = "OrdersFrontCancelDeliveryStaffForbidden403Data")
	public static class OrdersFrontCancelDeliveryStaffForbidden403DataDoc {

		@Schema(description = "错误文案，固定 无权操作该单据", example = "无权操作该单据")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}