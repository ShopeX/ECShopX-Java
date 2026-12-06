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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceProtocolGetSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 发票协议成功信封（标准 ApiResult，front UserInvoiceController.getInvoiceProtocol）。
 * 证据：UserInvoiceProtocolService → OrderInvoiceProtocolService.getInvoiceProtocolForH5（Redis 键
 * invoice_protocol_{company_id}，整包 JSON 解码；单键 {"data":{...}} 包装解包）——
 * **三种 data 形态**：
 * 1) 根为对象 → 协议字段 Map（固定键 special_invoice_confirm_open/title/content 由设置端必填校验保证，
 *    其余键设置端入参原样透传，与后台 OrdersInvoiceProtocolData 同构）；
 * 2) 根为数组 → 原样 List（元素结构由设置端存储决定，无固定键证据；空数组 → []）；
 * 3) 未缓存/空串/解析失败/根为 null 或标量 → 控制器兜底 **{protocol:[]}**。
 * 副作用：无（只读 Redis；无 DB/异步/第三方）。
 */
@Schema(name = "OrdersFrontInvoiceProtocolSuccessEnvelope")
public class OrdersFrontInvoiceProtocolSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "协议载荷三形态：对象 → 协议字段 Map（固定键 special_invoice_confirm_open/title/content）；"
					+ "数组 → 原样 List（见 OrdersFrontInvoiceProtocolSuccessArrayEnvelope）；"
					+ "未缓存/解析失败 → {protocol:[]}（见 OrdersFrontInvoiceProtocolFallbackData）",
			oneOf = {OrdersInvoiceProtocolGetSuccessEnvelopeDoc.OrdersInvoiceProtocolDataDoc.class})
	public OrdersInvoiceProtocolGetSuccessEnvelopeDoc.OrdersInvoiceProtocolDataDoc data;

	/** data=数组形态的文档形状（同 200 响应 oneOf 第二分支）。 */
	@Schema(name = "OrdersFrontInvoiceProtocolSuccessArrayEnvelope", description = "发票协议成功信封（存储根为数组，data=原样 List）")
	public static class OrdersFrontInvoiceProtocolSuccessArrayEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@ArraySchema(
				schema = @Schema(description = "存储数组元素原样透传（结构由设置端存储决定，无固定键证据）"),
				arraySchema = @Schema(description = "协议存储根数组原样返回；空数组 → []"))
		public List<Object> data;
	}

	/** 兜底形态 data={protocol:[]}（控制器 Map.of("protocol", List.of())）。 */
	@Schema(
			name = "OrdersFrontInvoiceProtocolFallbackData",
			description = "兜底载荷：**恒 {protocol:[]}**（未缓存/空串/解析失败/根为 null 或标量时控制器构造）")
	public static class OrdersFrontInvoiceProtocolFallbackDataDoc {

		@Schema(description = "固定空数组 []", example = "[]")
		public List<Object> protocol;
	}

	/** data=兜底形态的信封（同 200 响应 oneOf 第三分支）。 */
	@Schema(name = "OrdersFrontInvoiceProtocolFallbackEnvelope", description = "发票协议成功信封（未缓存/解析失败，data 恒 {protocol:[]}）")
	public static class OrdersFrontInvoiceProtocolFallbackEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "兜底载荷（恒 {protocol:[]}）")
		public OrdersFrontInvoiceProtocolFallbackDataDoc data;
	}
}