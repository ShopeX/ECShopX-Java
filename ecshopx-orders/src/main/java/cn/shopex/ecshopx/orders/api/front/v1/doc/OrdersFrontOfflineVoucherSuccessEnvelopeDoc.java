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
 * 仅 OpenAPI 文档；H5 获取线下付款凭证成功信封（标准 ApiResult，front WxappOrderController.getOfflineVoucher）。
 * 证据：WxappOfflinePaymentUploadVoucherService.getOfflineVoucher:182-208 ——
 * **两种 data 形态**：命中（订单本人 + offline_payment 行存在）→ 24 键凭证行（voucher_pic 解码数组）；
 * order_id 非 Long / 订单查无 / **非本人**（order.user_id≠claims.user_id）/ 凭证行查无 → **[] 空数组**（成功返回，非报错）。
 * 副作用：无（只读 SELECT；无异步/第三方）。
 */
@Schema(name = "OrdersFrontOfflineVoucherSuccessEnvelope")
public class OrdersFrontOfflineVoucherSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "凭证行（24 键；voucher_pic 解码数组）")
	public OrdersFrontOfflineVoucherDataDoc data;
}