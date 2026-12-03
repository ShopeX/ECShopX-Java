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
 * 仅 OpenAPI 文档；发票协议查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(...)}，
 * InvoiceController.getInvoiceProtocol:966-978）。data 两形态：
 * <ul>
 * <li>命中协议 → 协议字段 Map 直接作为 data（OrderInvoiceProtocolService.getInvoiceProtocol:83-91；
 * 存储为设置端整包 JSON〔setInvoiceProtocol:65-74 writeValueAsString(merged)〕，键由设置端入参决定；
 * 设置端校验保证的固定键：special_invoice_confirm_open/title/content；
 * 单键 {"data":{...}} 包装会被解包〔unwrapSingleDataEnvelope:135-148〕）；</li>
 * <li>未缓存/解析失败/根为数组或标量 → 控制器返回 {data:null}（:971-975）。</li>
 * </ul>
 * Redis 键 invoice_protocol_{company_id}。
 * 副作用：无（只读 Redis；GET 不触发 @ShopLog；无异步/第三方/DB）。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceProtocolGetSuccessEnvelope")
public class OrdersInvoiceProtocolGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "协议载荷两形态：命中 → 协议字段对象（固定键 special_invoice_confirm_open/title/content + 设置端透传键，"
					+ "见 OrdersInvoiceProtocolData）；未缓存/解析失败/根非对象 → {data:null}（见 OrdersInvoiceProtocolNullEnvelope）",
			oneOf = {
				OrdersInvoiceProtocolDataDoc.class,
				OrdersInvoiceProtocolNullEnvelopeDoc.class
			})
	public Object data;

	/**
	 * 协议字段对象。证据：setInvoiceProtocol:46-75 校验并整包存储；固定键为设置端必填校验键，
	 * 其余键为设置端 merged 入参原样透传（运行时决定，取值范围即设置端请求键值）。
	 */
	@Schema(
			name = "OrdersInvoiceProtocolData",
			description = "协议字段对象（固定键 special_invoice_confirm_open/title/content 由设置端必填校验保证；"
					+ "其余键为设置端入参原样透传，键名运行时决定）")
	public static class OrdersInvoiceProtocolDataDoc {

		@Schema(
				description = "专用发票确认书开关（设置端必填；布尔或 0/1〔数字或字符串〕，存储保留设置端原值类型）",
				example = "1")
		public Object special_invoice_confirm_open;

		@Schema(description = "发票协议标题（设置端必填非空）", example = "发票协议")
		public Object title;

		@Schema(description = "发票协议内容（设置端必填非空；HTML/文本原样存储）", example = "<p>示例协议内容</p>")
		public Object content;
	}

	@Schema(
			name = "OrdersInvoiceProtocolNullEnvelope",
			description = "空载荷形态：**恒 {data:null}**（未缓存/解析失败/根为数组或标量时控制器构造）")
	public static class OrdersInvoiceProtocolNullEnvelopeDoc {

		@Schema(description = "固定 null", example = "null")
		public Object data;
	}
}