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
 * 仅 OpenAPI 文档；订单发票更新请求体（{@code @FlexibleBody(required=false) Map}，部分更新）。
 * 证据：{@code InvoiceController.updateInvoice}（:435-444）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）。
 * 服务（OrderInvoiceUpdateService.applyWhitelistSets:382-428）：COLS_ORDER 36 列中除 id/update_time 外
 * **34 列均可更新**（仅出现且非 null 的键生效，isIssetForUpdate:474-476）；
 * 数字列 user_id/company_id/regionauth_id（toLong）与 try_times/invoice_amount/is_oms/create_time/end_time/
 * close_aftersales_time（toInteger）非数字 → 422「参数类型错误」；其余列 String.valueOf 原样存储。
 * 差异日志按 ALLOW_FIELD_LABELS:49-62 的 12 键归纳（invoice_status/invoice_file_url/invoice_method/company_title/
 * company_tax_number/company_address/company_telephone/bank_name/bank_account/email/mobile/remark）。
 * merged 为空 → 不写库，原样返回当前 36 列行。
 */
@Schema(
		name = "OrdersInvoiceUpdateBody",
		description = "订单发票更新请求体（部分更新，34 列均可选，仅更新出现且非 null 的键；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceUpdateBodyDoc {

	@Schema(description = "发票申请单号（可选；字符串原样存储）", example = "202311010001")
	public Object invoice_apply_bn;

	@Schema(description = "用户 ID（可选；数字/数字字符串，非数字 → 422「参数类型错误」）", example = "1")
	public Object user_id;

	@Schema(description = "公司 ID（可选；**用户可更新列**；数字/数字字符串，非数字 → 422「参数类型错误」）", example = "1")
	public Object company_id;

	@Schema(description = "区域 ID（可选；数字/数字字符串，非数字 → 422「参数类型错误」）", example = "0")
	public Object regionauth_id;

	@Schema(description = "订单号（可选；字符串原样存储；多订单逗号分隔，首段用于订单校验）", example = "202311010001")
	public Object order_id;

	@Schema(description = "开票类型（可选；enterprise 企业 / individual 个人；原样存储无枚举校验）", example = "enterprise")
	public Object invoice_type;

	@Schema(description = "公司抬头（可选；原样存储；差异日志键）", example = "示例科技有限公司")
	public Object company_title;

	@Schema(description = "公司税号（可选；原样存储；差异日志键）", example = "91310000MA1FL0000X")
	public Object company_tax_number;

	@Schema(description = "公司地址（可选；原样存储；差异日志键）", example = "上海市示例路 1 号")
	public Object company_address;

	@Schema(description = "公司电话（可选；原样存储；差异日志键）", example = "021-00000000")
	public Object company_telephone;

	@Schema(description = "开户银行（可选；原样存储；差异日志键）", example = "示例银行上海分行")
	public Object bank_name;

	@Schema(description = "开户账号（可选；原样存储；差异日志键）", example = "6222000000000000")
	public Object bank_account;

	@Schema(description = "电子邮箱（可选；原样存储；差异日志键）", example = "user@example.com")
	public Object email;

	@Schema(description = "手机号码（可选；原样存储；差异日志键）", example = "13800000000")
	public Object mobile;

	@Schema(description = "开票状态（可选；原样存储无枚举校验；差异日志键；同步覆写订单 invoice_status）", example = "success")
	public Object invoice_status;

	@Schema(description = "重试次数（可选；整数，非数字 → 422「参数类型错误」）", example = "0")
	public Object try_times;

	@Schema(description = "开票金额（分；可选；整数，非数字 → 422「参数类型错误」）", example = "9900")
	public Object invoice_amount;

	@Schema(description = "发票文件地址（可选；原样存储；差异日志键）", example = "https://example.com/invoice.pdf")
	public Object invoice_file_url;

	@Schema(description = "红票文件地址（可选；原样存储）", example = "https://example.com/invoice-red.pdf")
	public Object invoice_file_url_red;

	@Schema(description = "开票方式（可选；online/offline；原样存储；差异日志键）", example = "online")
	public Object invoice_method;

	@Schema(description = "开票来源（可选；user/oms；原样存储）", example = "user")
	public Object invoice_source;

	@Schema(description = "备注（可选；原样存储；差异日志键）", example = "")
	public Object remark;

	@Schema(description = "是否推送 OMS（可选；整数 0/1，非数字 → 422「参数类型错误」）", example = "0")
	public Object is_oms;

	@Schema(description = "创建时间（可选；Unix 秒整数，非数字 → 422「参数类型错误」）", example = "1700000000")
	public Object create_time;

	@Schema(description = "开票类型编码（可选；01 增值税专用 / 02 增值税普通；原样存储）", example = "02")
	public Object invoice_type_code;

	@Schema(description = "订单完成时间（可选；Unix 秒整数，非数字 → 422「参数类型错误」）", example = "1700000000")
	public Object end_time;

	@Schema(description = "售后截止时间（可选；Unix 秒整数，非数字 → 422「参数类型错误」）", example = "1700604800")
	public Object close_aftersales_time;

	@Schema(description = "蓝票查询内容（可选；JSON 文本原样存储）")
	public Object query_content;

	@Schema(description = "冲红内容（可选；JSON 文本原样存储）")
	public Object red_content;

	@Schema(description = "发票流水号（可选；原样存储）", example = "031002100111")
	public Object serial_no;

	@Schema(description = "红冲流水号（可选；原样存储）")
	public Object red_serial_no;

	@Schema(description = "红冲申请单号（可选；原样存储）")
	public Object red_apply_bn;

	@Schema(description = "订单店铺 ID（可选；字符串原样存储）", example = "0")
	public Object order_shop_id;

	@Schema(description = "用户卡号（可选；原样存储）", example = "")
	public Object user_card_code;
}