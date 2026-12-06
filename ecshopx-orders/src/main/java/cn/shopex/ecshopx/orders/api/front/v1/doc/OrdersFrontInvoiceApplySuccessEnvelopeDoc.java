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
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 申请发票成功信封（标准 ApiResult，front UserInvoiceController.createInvoice → ApiResult.ok(payload)）。
 * 证据：UserInvoiceCreateTxService ——
 * **两种 data 形态**：
 * 1) 单订单模式（请求 order_id 非空白）→ createInvoiceOrder → data=**36 列发票申请行对象**
 *    （OrderInvoiceApiRowSupport.toColumnNamesData，与后台 OrdersInvoiceUpdateRow 同构；新申请行
 *    invoice_status=pending/try_times=0/is_oms=0/invoice_source=user/invoice_method=online（或租户配置）、
 *    invoice_apply_bn=I{company_id}{13 位时间}{4 位随机}、invoice_amount=商品行净额合计+运费行（freight_invoice=2 时））；
 * 2) 多订单模式（无 order_id）→ createUserInvoice → data=**36 列行数组**：
 *    租户 invoice_limit=order（默认）每订单一行；invoice_limit=item 合并为一行（order_id 为逗号拼接订单号）。
 * 副作用（@Transactional）：INSERT order_invoice/order_invoice_items（商品行+条件运费行）/order_invoice_log（用户申请发票）；
 * UPDATE order_invoice.invoice_amount、normal_orders_items.is_invoice=1、normal_orders.invoice_status=pending；
 * Redis 防重锁自增（10s）；**多订单模式**事务内 publish InvoicePushOmsJob（OMS 推送）；单订单模式不发 OMS 事件。
 */
@Schema(name = "OrdersFrontInvoiceApplySuccessEnvelope")
public class OrdersFrontInvoiceApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "单订单模式（order_id 非空白）：新申请行 36 列（invoice_status=pending）",
			oneOf = {OrdersInvoiceUpdateSuccessEnvelopeDoc.OrdersInvoiceUpdateRowDoc.class})
	public OrdersInvoiceUpdateSuccessEnvelopeDoc.OrdersInvoiceUpdateRowDoc data;

	/** 多订单模式 data=行数组的文档形状（同 200 响应 oneOf 第二分支）。 */
	@Schema(name = "OrdersFrontInvoiceApplySuccessListEnvelope", description = "申请发票成功信封（多订单模式，data=36 列行数组）")
	public static class OrdersFrontInvoiceApplySuccessListEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@ArraySchema(
				schema = @Schema(implementation = OrdersInvoiceUpdateSuccessEnvelopeDoc.OrdersInvoiceUpdateRowDoc.class),
				arraySchema = @Schema(
						description = "发票申请行数组（每行 36 列；invoice_limit=order 每订单一行，invoice_limit=item 合并一行且 order_id 逗号拼接）"))
		public List<OrdersInvoiceUpdateSuccessEnvelopeDoc.OrdersInvoiceUpdateRowDoc> data;
	}
}