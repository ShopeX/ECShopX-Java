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
 * 仅 OpenAPI 文档；H5 提货码权限失败信封（**HTTP 仍 200**，GlobalExceptionHandler.handleForbidden DINGO 路径：
 * ForbiddenException → {"data":{message,status_code:403}}，无 code/msg 键）。
 * 唯一文案（WxappOrderPickupCodeService）：操作失败（assoc.user_id≠claims.user_id，非本人）。
 */
@Schema(
		name = "OrdersFrontPickupCodeForbidden403Envelope",
		description = "提货码权限失败信封（HTTP 200，data.status_code=403）")
public class OrdersFrontPickupCodeForbidden403EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPickupCodeForbidden403DataDoc data;

	@Schema(name = "OrdersFrontPickupCodeForbidden403Data")
	public static class OrdersFrontPickupCodeForbidden403DataDoc {

		@Schema(description = "错误文案，固定 操作失败", example = "操作失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}