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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发票备注更新请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.updateInvoiceRemark}（:647-658）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；**仅读取 remark 一个键**（:654-655）：
 * raw == null → ""（缺失/null 即清空备注），否则 String.valueOf(raw) 原样字符串化，无类型/长度/枚举校验。
 * 服务（OrderInvoiceUpdateService.updateInvoiceRemark:336-343）：UPDATE orders_invoice SET remark, update_time
 * WHERE id + company_id；不校验订单状态、不校验发票状态。
 */
@Schema(
		name = "OrdersInvoiceUpdateRemarkBody",
		description = "发票备注更新请求体（仅 remark 一个键，可选；缺失/null → 空串即清空备注；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceUpdateRemarkBodyDoc {

	@Schema(
			description = "备注（可选；任意值 String.valueOf 原样字符串化存储，无类型/长度校验；缺失或 null → 空串，即清空备注）",
			example = "已与买家确认抬头信息")
	public Object remark;
}