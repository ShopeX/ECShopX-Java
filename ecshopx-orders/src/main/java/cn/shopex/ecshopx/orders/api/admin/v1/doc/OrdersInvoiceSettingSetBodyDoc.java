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
 * 仅 OpenAPI 文档；设置开票配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.setInvoiceSetting}（:877-889）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 注入（Redis 键维度）。
 * 服务（OrderInvoiceSettingService.setInvoiceSetting:60-77 + validateField:95-155）：
 * 按 RULE_KEY_ORDER:37-49 顺序校验 11 键，10 键必填（freight_name 除外），
 * 失败文案均带前缀「设置开票配置出错:」；仅存储出现且非 null 的白名单键（11 键上限）。
 */
@Schema(
		name = "OrdersInvoiceSettingSetBody",
		description = "设置开票配置请求体（10 键必填 + freight_name 可选；仅存储白名单 11 键；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceSettingSetBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否启用开票功能（必填；trim 后 \"1\"/\"0\"；缺失/null/其他值 → 422「设置开票配置出错:是否启用开票功能必填」）",
			example = "1")
	public Object invoice_status;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票维度（必填；trim 忽略大小写 item 按商品 / order 按订单；否则 → 422「设置开票配置出错:开票维度必填」）",
			example = "order")
	public Object invoice_limit;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票渠道（必填；trim 后 offline 线下 / online 线上；否则 → 422「设置开票配置出错:开票渠道必填」）",
			example = "online")
	public Object invoice_method;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "运费是否开票（必填；trim 后 \"1\"/\"2\"；否则 → 422「设置开票配置出错:运费是否开票必填」）",
			example = "1")
	public Object freight_invoice;

	@Schema(description = "运费开票行名称（可选；允许为空，开票行缺省展示「运费」；不做必填校验）", example = "运费")
	public Object freight_name;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票申请方式（必填；trim 后 \"1\"/\"2\"；否则 → 422「设置开票配置出错:开票申请方式必填」）",
			example = "1")
	public Object apply_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "可开票期限（天；必填非负整数，数字或整数样字符串，归一为 long 存储；小数/负数/非数字 → 422「设置开票配置出错:可开票期限应为正整数」）",
			example = "30")
	public Object invoice_open_term;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "专用发票展示（必填；trim 后 \"1\"/\"2\"；否则 → 422「设置开票配置出错:专用发票展示必填」）",
			example = "1")
	public Object special_invoice;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "申请开票节点（必填；trim 后 \"1\"/\"2\"；否则 → 422「设置开票配置出错:申请开票节点必填」）",
			example = "1")
	public Object apply_node;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票方类型（必填；trim 后 \"1\"/\"2\"；否则 → 422「设置开票配置出错:开票方类型必填」）",
			example = "1")
	public Object invoice_seller_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "运费税率（必填；BigDecimal 0..100；非数字/越界 → 422「设置开票配置出错:运费税率最小为0，最大为100的整数」）",
			example = "6")
	public Object freight_tax_rate;
}