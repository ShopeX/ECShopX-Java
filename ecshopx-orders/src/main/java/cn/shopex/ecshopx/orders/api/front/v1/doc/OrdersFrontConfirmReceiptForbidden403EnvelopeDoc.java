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
 * 仅 OpenAPI 文档；H5 确认收货权限失败信封（**HTTP 仍 200**，GlobalExceptionHandler.handleForbidden DINGO 路径：
 * ForbiddenException → {"data":{message,status_code:403}}，无 code/msg 键）。
 * 唯一文案（WxappNormalOrderConfirmReceiptService）：订单数据异常（assoc.user_id 与 claims.user_id 宽松不等值）。
 */
@Schema(
		name = "OrdersFrontConfirmReceiptForbidden403Envelope",
		description = "确认收货权限失败信封（HTTP 200，data.status_code=403）")
public class OrdersFrontConfirmReceiptForbidden403EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontConfirmReceiptForbidden403DataDoc data;

	@Schema(name = "OrdersFrontConfirmReceiptForbidden403Data")
	public static class OrdersFrontConfirmReceiptForbidden403DataDoc {

		@Schema(description = "错误文案，固定 订单数据异常", example = "订单数据异常")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}