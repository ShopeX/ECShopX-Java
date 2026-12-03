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
 * 仅 OpenAPI 文档；设置发票协议请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.setInvoiceProtocol}（:948-960）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 注入（仅用作 Redis 键维度）。
 * 服务（OrderInvoiceProtocolService.setInvoiceProtocol:46-75）：
 * special_invoice_confirm_open 键必须存在且非 null，取值须布尔/数字 0|1/字符串 trim "0"|"1"
 * （isValidSpecialInvoiceConfirmOpen:154-167），否则 422「专用发票确认书不能为空」；
 * title/content 须非 loose 空（isUnsetOrEmpty:169-189 null/false/0/"0"/空串/空集合/空 Map），
 * 否则 422「发票协议标题不能为空」/「发票协议信息不能为空」；
 * **整包 merged 原样 JSON 存储**（writeValueAsString(data):65-74），其余键为透传（键名运行时决定）；
 * 序列化失败 → 422「保存失败」。
 */
@Schema(
		name = "OrdersInvoiceProtocolSetBody",
		description = "设置发票协议请求体（3 键必填；整包原样存储，其余键透传；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceProtocolSetBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "专用发票确认书开关（必填；键缺失/null/非法值 → 422「专用发票确认书不能为空」；"
					+ "合法值：布尔 true/false、数字 0/1、字符串 trim 后 \"0\"/\"1\"；存储保留原值类型）",
			example = "1")
	public Object special_invoice_confirm_open;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票协议标题（必填；loose 空〔null/false/0/\"0\"/空串/空集合/空 Map〕→ 422「发票协议标题不能为空」）",
			example = "发票协议")
	public Object title;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票协议内容（必填；loose 空 → 422「发票协议信息不能为空」；HTML/文本原样存储）",
			example = "<p>示例协议内容</p>")
	public Object content;
}