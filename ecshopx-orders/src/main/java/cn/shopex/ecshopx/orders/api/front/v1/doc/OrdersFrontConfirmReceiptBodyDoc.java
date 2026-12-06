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
 * 仅 OpenAPI 文档；H5 确认收货请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.confirmReceipt → WxappNormalOrderConfirmReceiptService.confirmReceipt ——
 * 仅读取 order_id 一键；company_id/user_id 取自 JWT claims。
 * order_id **必填**（null/空白/"0" → 嵌入 422 订单号必填；非 Long → 422 订单号格式错误）。
 * 校验链：本人（assoc.user_id 宽松等值，非本人 → **嵌入 403 订单数据异常**）→ 仅 normal 实体单 →
 * order_status=WAIT_BUYER_CONFIRM → delivery_status DONE/PARTAIL → cancel_status FAILS/NO_APPLY_CANCEL →
 * 无售后中行（WAIT_SELLER_AGREE/WAIT_BUYER_RETURN_GOODS/WAIT_SELLER_CONFIRM_GOODS）。
 */
@Schema(name = "OrdersFrontConfirmReceiptBody", description = "确认收货入参（query/body 等价合并，body 优先；仅 order_id 键）")
public class OrdersFrontConfirmReceiptBodyDoc {

	@Schema(description = "订单号（**必填**；null/空白/\"0\" → 嵌入 422 订单号必填；非 Long → 422 订单号格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "202612070001")
	public Object order_id;
}