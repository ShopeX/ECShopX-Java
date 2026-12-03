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
 * 仅 OpenAPI 文档；新增销售方请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceSellerController.createSeller}（:105-116）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 覆写。
 * 服务（InvoiceSellerAdminCreateService.createSeller:37-78）：
 * 6 键必填非空标量（readRequiredNonEmptyScalar:80-99，缺失/null/空串 → 422 各自文案；不 trim 原值存储）；
 * seller_tax_no 全局唯一（findOneBySellerTaxNo 无 company 过滤，已存在 → 422「销售方税号已存在」）；
 * seller_name/payee/reviewer 可选（resolveOptionalSpaceField:101-113，缺失/null/空串 → ""）。
 */
@Schema(
		name = "OrdersInvoiceSellerCreateBody",
		description = "新增销售方请求体（6 键必填 + 3 键可选；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceSellerCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方名称（必填非空；缺失/null/空串 → 422「销售方名称不能为空」；不 trim 原值存储）",
			example = "示例科技有限公司")
	public Object seller_company_name;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方税号（必填非空；缺失/null/空串 → 422「销售方税号不能为空」；全局唯一〔现实现无 company 过滤〕，"
					+ "已存在 → 422「销售方税号已存在」）",
			example = "91310000MA1FL0000X")
	public Object seller_tax_no;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方开户行（必填非空；缺失/null/空串 → 422「销售方开户行不能为空」）",
			example = "示例银行上海分行")
	public Object seller_bank_name;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方银行账号（必填非空；缺失/null/空串 → 422「销售方银行账号不能为空」）",
			example = "6222000000000000")
	public Object seller_bank_account;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方电话（必填非空；缺失/null/空串 → 422「销售方电话不能为空」）",
			example = "021-00000000")
	public Object seller_phone;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方地址（必填非空；缺失/null/空串 → 422「销售方地址不能为空」）",
			example = "上海市示例路 1 号")
	public Object seller_address;

	@Schema(description = "开票人（可选；缺失/null/空串 → 空串存储）", example = "张三")
	public Object seller_name;

	@Schema(description = "收款人（可选；缺失/null/空串 → 空串存储）", example = "李四")
	public Object payee;

	@Schema(description = "复核人（可选；缺失/null/空串 → 空串存储）", example = "王五")
	public Object reviewer;
}