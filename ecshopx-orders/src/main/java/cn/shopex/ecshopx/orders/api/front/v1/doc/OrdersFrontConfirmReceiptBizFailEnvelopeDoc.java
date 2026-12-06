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
 * 仅 OpenAPI 文档；H5 确认收货业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappNormalOrderConfirmReceiptService / NormalOrderConfirmReceiptTransactionService）：
 * 订单号必填（order_id null/空白/"0"）；订单号格式错误（非 Long）；
 * 订单号为{N}的订单不存在（assoc/normal_orders 查无/事务回读缺失）；仅实体单可确认（order_type≠normal）；
 * 没有需要完成的订单!（order_status≠WAIT_BUYER_CONFIRM，事务内二次校验同文案）；
 * 未发货订单不可确认收货（delivery_status 非 DONE/PARTAIL）；已取消订单不能确认收货!（cancel_status 非 FAILS/NO_APPLY_CANCEL）；
 * 售后中的订单不能确认收货!（行 aftersales_status 三阻断态计数>0）。
 * **嵌入 403**：订单数据异常（非本人，ForbiddenException DINGO 路径，HTTP 仍 200）。
 */
@Schema(
		name = "OrdersFrontConfirmReceiptBizFailEnvelope",
		description = "确认收货业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontConfirmReceiptBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontConfirmReceiptBizFailDataDoc data;

	@Schema(name = "OrdersFrontConfirmReceiptBizFailData")
	public static class OrdersFrontConfirmReceiptBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 8 条）", example = "没有需要完成的订单!")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}