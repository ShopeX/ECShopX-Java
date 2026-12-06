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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新发票申请成功信封（标准 ApiResult，front UserInvoiceController.updateInvoice）。
 * 证据：OrderInvoiceUpdateService.updateInvoiceForFrontMember → applyInvoiceUpdateAfterOrderChecks ——
 * data=更新后重读发票行 **36 列**（OrderInvoiceApiRowSupport.toColumnNamesData，与后台 OrdersInvoiceUpdateRow 同构；
 * update_time 本次写入；invoice_status 取消分支为 cancel）。
 * 前置订单校验：发票 order_id 首段非 Long/订单查无 → 422 订单号为{N}的订单不存在；
 * 订单 CANCEL（含 NOTPAY 超时合成取消，drug 类除外）→ 422 订单已取消，无法修改发票信息。
 * 副作用：UPDATE order_invoice（34 列白名单中出现的键 + update_time；0 行 → 422 未查询到更新数据）；
 * UPDATE normal_orders.invoice_status=生效开票状态/update_time（0 行 → 422 订单不存在）；
 * INSERT order_invoice_log（更新发票，operator_type=user，差异按 12 键标签归纳）；无异步/第三方。
 */
@Schema(name = "OrdersFrontInvoiceUpdateSuccessEnvelope")
public class OrdersFrontInvoiceUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后发票行（恒 36 列；update_time 本次写入）")
	public OrdersInvoiceUpdateSuccessEnvelopeDoc.OrdersInvoiceUpdateRowDoc data;
}