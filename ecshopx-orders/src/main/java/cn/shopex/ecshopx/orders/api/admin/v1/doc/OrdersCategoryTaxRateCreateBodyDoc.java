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
 * 仅 OpenAPI 文档；新增分类税率请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CategoryTaxRateController.createTaxRate}（:109-120）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 覆写。
 * 服务（CategoryTaxRateAdminCreateService.createTaxRate:51-82）：
 * sales_party_id/tax_rate_type/invoice_tax_rate 必填非空标量（readRequiredNonEmptyScalar:84-103，
 * 缺失/null/空串 → 422 销售方不能为空/税率分类不能为空/发票税率不能为空；不 trim）；
 * category_ids **键必须存在**（:59-64 缺失 → 非 SPECIFIED 422「请求体缺少 category_ids」/ SPECIFIED 422「指定分类税率时，分类不能为空」）；
 * 值须数组形态（parseCategoryIdsFromMerged:105-139，元素 Number 或 Long.parseLong 字符串，否则 422「category_ids 格式错误」；
 * null → 解析 null；SPECIFIED 空/null → 422「指定分类税率时，分类不能为空」）；
 * invoice_tax_rate 去 % 后须 ^\d{1,2}(\.\d{1,2})?$ 且 0..100（validateTaxRateData:195-207，否则 422 税率格式错误/税率超出范围）；
 * 重复（company+sales_party_id+tax_rate_type，SPECIFIED 加 category_ids JSON）→ 422「分类税率已存在」。
 */
@Schema(
		name = "OrdersCategoryTaxRateCreateBody",
		description = "新增分类税率请求体（4 键均必填；可改经 query/form 传递，JSON body 同名键覆盖 query/form；query/form 的 category_ids 用 category_ids[] 括号数组形式）")
public class OrdersCategoryTaxRateCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方 ID（必填非空标量；缺失/null/空串 → 422「销售方不能为空」；不 trim，原值存储）",
			example = "SP001")
	public Object sales_party_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "税率分类（必填非空；域枚举 ALL 全部商品 / SPECIFIED 指定分类；SPECIFIED 要求 category_ids 非空数组；"
					+ "代码不强制白名单，其他非空值原样存储；缺失/null/空串 → 422「税率分类不能为空」）",
			example = "SPECIFIED")
	public Object tax_rate_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票税率（必填非空；去掉 % 后须匹配 ^\\d{1,2}(\\.\\d{1,2})?$（1-2 位整数 + 可选 1-2 位小数），"
					+ "否则 422「税率格式错误」；数值须 0..100，否则 422「税率超出范围」；原值（含 %）存储；缺失/null/空串 → 422「发票税率不能为空」）",
			example = "13%")
	public Object invoice_tax_rate;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "分类 ID 数组（**键必须存在**：缺失 → 非 SPECIFIED 422「请求体缺少 category_ids」/ SPECIFIED 422「指定分类税率时，分类不能为空」；"
					+ "值须数组（元素数字或数字字符串，否则 422「category_ids 格式错误」）；SPECIFIED 须非空数组；"
					+ "非 SPECIFIED 可 null（存 null）；空数组存 \"[]\" 且触发分类回写空集合 → 422「未查询到更新数据」回滚；"
					+ "JSON body 用数组，query/form 用 category_ids[]=1&category_ids[]=2）",
			example = "[1,2]")
	public Object category_ids;
}