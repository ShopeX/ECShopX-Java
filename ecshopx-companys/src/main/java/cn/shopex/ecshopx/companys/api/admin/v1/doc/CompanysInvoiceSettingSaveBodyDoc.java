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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发票选项显示状态设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.postInvoiceSetting}（query 首个非空白值 + body 覆盖；
 * **invoice_status 键存在且非 null 才走写分支**，否则等价 GET 读回显）→
 * {@code InvoiceSettingRedisService.setInvoiceSetting}（**整 merged map 原样 JSON 序列化写入，无白名单/无校验**；
 * 规范 11 键见 orders OrderInvoiceSettingService，本端点不强制）。
 */
@Schema(
		name = "CompanysInvoiceSettingSaveBody",
		description =
				"发票选项设置请求体（invoice_status 非 null 触发写入，否则读回显；写分支整 map 原样存 Redis"
						+ "（任意键透传，无校验）；下列 11 键为 orders 开票配置写入方约定的规范键集）")
public class CompanysInvoiceSettingSaveBodyDoc {

	@Schema(
			description = "是否启用开票功能（**写分支触发键**：存在且非 null 即整 map 写入；本端点不校验取值，"
					+ "orders 写入方约定 \"1\"/\"0\"；缺失/null 时本请求等价 GET 读回显）",
			example = "1")
	public Object invoice_status;

	@Schema(description = "开票维度（规范值 item/order；本端点透传不校验）", example = "order")
	public Object invoice_limit;

	@Schema(description = "开票渠道（规范值 offline/online；透传）", example = "online")
	public Object invoice_method;

	@Schema(description = "运费是否开票（规范值 \"1\"/\"2\"；透传）", example = "1")
	public Object freight_invoice;

	@Schema(description = "运费开票行名称（可空；透传）", example = "运费")
	public Object freight_name;

	@Schema(description = "开票申请方式（规范值 1/2；透传）", example = "1")
	public Object apply_type;

	@Schema(description = "可开票期限（天；规范为非负整数；本端点透传不归一）", example = "30")
	public Object invoice_open_term;

	@Schema(description = "专用发票展示（规范值 1/2；透传）", example = "1")
	public Object special_invoice;

	@Schema(description = "申请开票节点（规范值 1/2；透传）", example = "1")
	public Object apply_node;

	@Schema(description = "开票方类型（规范值 1/2；透传）", example = "1")
	public Object invoice_seller_type;

	@Schema(description = "运费税率（规范 0..100；透传）", example = "6")
	public Object freight_tax_rate;
}