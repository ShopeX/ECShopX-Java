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
 * 仅 OpenAPI 文档；修改分类税率请求体（{@code @FlexibleBody(required=false) Map}，部分更新）。
 * 证据：{@code CategoryTaxRateController.updateTaxRate}（:524-544）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 覆写。
 * 服务（CategoryTaxRateAdminUpdateService.updateTaxRate:47-87）：仅更新 data 中出现的键
 * （CategoryTaxRateRepository.updateByIdPartialReturningRow:74-116）；
 * category_ids 数组形态 → 元素须数字/数字字符串（否则 422「category_ids 格式错误」）+
 * 占用校验（assertCategoriesNotBoundToOtherTaxRate，绑定其他税率 → 422「以下分类已绑定发票税率：{names}」）+
 * 清旧绑定/回写新分类（空数组 → 422「未查询到更新数据」）+ JSON 文本存储；
 * 非数组形态（字符串/null）→ String.valueOf/null 原样存储，不清税不回写；
 * tax_rate_type=ALL → 全局唯一校验（findFirstByTaxRateTypeAll 无 company 过滤，他行存在 → 422「全部分类税率配置已存在」）；
 * invoice_tax_rate **更新无格式校验**（String.valueOf 原样存储，区别于新增）。
 */
@Schema(
		name = "OrdersCategoryTaxRateUpdateBody",
		description = "修改分类税率请求体（部分更新，4 键均可选，仅更新出现的键；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersCategoryTaxRateUpdateBodyDoc {

	@Schema(
			description = "销售方 ID（可选；出现即更新，String.valueOf 原样存储，null → 置 null）",
			example = "1")
	public Object sales_party_id;

	@Schema(
			description = "税率分类（可选；ALL 全部商品 / SPECIFIED 指定分类；改为 ALL 时全局唯一校验，"
					+ "其他行已存在 ALL → 422「全部分类税率配置已存在」；null → 置 null）",
			example = "SPECIFIED")
	public Object tax_rate_type;

	@Schema(
			description = "发票税率（可选；**更新无格式/范围校验**，String.valueOf 原样存储（含 %），null → 置 null；"
					+ "category_ids 数组分支同时以本值回写分类 invoice_tax_rate，未传本键时回写 null）",
			example = "13%")
	public Object invoice_tax_rate;

	@Schema(
			description = "分类 ID 数组（可选；数组形态：元素数字或数字字符串，否则 422「category_ids 格式错误」；"
					+ "绑定其他税率的分类 → 422「以下分类已绑定发票税率：{分类名列表}」；先清本税率旧绑定再回写新分类，"
					+ "空数组 → 422「未查询到更新数据」；存储为 JSON 文本。非数组形态（字符串/null）原样存储，不清税不回写；"
					+ "query/form 通道用 category_ids[]=1&category_ids[]=2 括号数组形式）",
			example = "[1,2]")
	public Object category_ids;
}