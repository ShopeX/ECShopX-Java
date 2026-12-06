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
 * 仅 OpenAPI 文档；H5 取消配送业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（证据文件:符号）：
 * 订单号必填（Controller resolveOrderIdForCancelDeliveryStaff：键缺失/null/空白）；
 * 订单号缺少！（MutationService.parseOrderIdRequired：非 Long/≤0）；
 * 此订单不存在！（AccessGuard.loadOrder 订单查无）；
 * 订单不存在（AdminCancelDeliveryStaffService：非 Long/assoc 查无/UPDATE≠1 行）；
 * 不支持该订单类型（supplier_order/service 系/bargain 系/非 normal 实体族）；
 * 订单号为{N}的订单不存在（normal_orders 查无）；当前状态不可以取消配送（CONFIRMING/DONE）。
 * **嵌入 403**：无权操作该单据（AccessGuard ForbiddenException：非 merchant 收件/非自配送员/店铺不归属 →
 * GlobalExceptionHandler.handleForbidden DINGO 路径 {data:{message,status_code:403}}，HTTP 仍 200）。
 */
@Schema(
		name = "OrdersFrontCancelDeliveryStaffBizFailEnvelope",
		description = "取消配送业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontCancelDeliveryStaffBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCancelDeliveryStaffBizFailDataDoc data;

	@Schema(name = "OrdersFrontCancelDeliveryStaffBizFailData")
	public static class OrdersFrontCancelDeliveryStaffBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 7 条）", example = "当前状态不可以取消配送")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}