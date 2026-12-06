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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 订单发票列表成功信封（标准 ApiResult，front OrderInvoiceController.getInvoiceList）。
 * 证据：UserOrderInvoiceWxappListService.getInvoiceList —— data 恒 2 键 {total_count,list}：
 * user_order_invoice 按 company_id+user_id 分页（total_count=全量计数）；
 * **行双形态**：order_id 可解析且订单行命中（按类型分组走 wxapp 列表管线，from=api）→
 * 订单行（OrdersFrontOrderListRow 同构）+ **invoice_url**（v.invoice，null → 空串）+ 发票富化键；
 * order_id 非正 Long/订单查无/类型未注册 → **shapeA 6 键** {id,order_id,user_id,company_id,status,invoice}
 * （user_order_invoice 原行，见 OrdersFrontOrderInvoiceFallbackRow）。
 * **user_id falsy 早退**：{total_count:0,list:[]}（total_count 数字 0）。
 * 副作用：无（只读 SELECT + Redis 读）。
 */
@Schema(name = "OrdersFrontOrderInvoiceListSuccessEnvelope")
public class OrdersFrontOrderInvoiceListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票订单分页（恒 2 键）")
	public OrdersFrontOrderInvoiceListDataDoc data;

	@Schema(name = "OrdersFrontOrderInvoiceListData")
	public static class OrdersFrontOrderInvoiceListDataDoc {

		@Schema(description = "user_order_invoice 过滤后全量计数", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(oneOf = {
					OrdersFrontOrderInvoiceListRowDoc.class,
					OrdersFrontOrderInvoiceFallbackRowDoc.class
				}),
				arraySchema = @Schema(description = "行双形态 oneOf：订单行+invoice_url / shapeA 6 键兜底"))
		public List<Object> list;
	}

	/** 订单命中行：wxapp 订单行 + invoice_url。 */
	@Schema(
			name = "OrdersFrontOrderInvoiceListRow",
			allOf = {OrdersFrontOrderListSuccessEnvelopeDoc.OrdersFrontOrderListRowDoc.class},
			description = "订单命中行（基底 OrdersFrontOrderListRow〔其自身 allOf 后台 OrdersListNormalRow〕+ invoice_url）")
	public static class OrdersFrontOrderInvoiceListRowDoc {

		@Schema(description = "发票信息/地址（user_order_invoice.invoice；null → 空串）", example = "https://example.com/invoice.pdf")
		public String invoice_url;
	}

	/** shapeA 兜底行 6 键。证据：UserOrderInvoiceWxappListService.shapeA。 */
	@Schema(name = "OrdersFrontOrderInvoiceFallbackRow", description = "兜底行（order_id 非法/订单查无/类型未注册，恒 6 键）")
	public static class OrdersFrontOrderInvoiceFallbackRowDoc {

		@Schema(description = "user_order_invoice 自增 ID", example = "1")
		public Long id;

		@Schema(description = "订单号（原样字符串，可能非数字）", example = "202612070001")
		public String order_id;

		@Schema(description = "用户 ID（可 null）", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否开票（0/1）", example = "1")
		public Integer status;

		@Schema(description = "发票信息（可 null）", example = "https://example.com/invoice.pdf")
		public String invoice;
	}
}