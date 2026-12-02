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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；运费模板请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setItemsTemplate}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * templates_id 经 parseRequiredTemplatesIdForSetItemsTemplate（1–Integer.MAX_VALUE 整数；null/空白/非数字/越界 → 包装 422「请选择运费模板」）；
 * item_id 经 parseRequiredItemIdsForSetItemsTemplate（数字/数字串/数组；null/空白/空数组/非法元素 → 包装 422「请选择商品」）；
 * supplierOperator 取 JWT operator_type=="supplier"。
 * {@code ItemsTemplateWriteService.setItemsTemplate}（事务）：平台逐 ID 校验本公司行（否则 请确认您的商品信息后再提交）后按 default_item_id 更新 templates_id；
 * supplier 按 default_item_id 查 supplier_items（空 → 请确认您的商品信息后再提交；他公司 → 没有权限修改该商品），更新 templates_id + audit_status=processing，
 * 关联平台商品存在时同步 templates_id；持久化异常 → 运费模板更新失败，请稍后重试。
 */
@Schema(
		name = "GoodsItemsTemplateSetBody",
		description = "运费模板请求体（templates_id/item_id 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsTemplateSetBodyDoc {

	@Schema(
			description = "运费模板 ID（必填；1–2147483647 整数，数字/数字串；null/空白/非数字/越界 → 包装 422「请选择运费模板」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object templates_id;

	@Schema(
			description = "商品 ID 列表（必填；多形态：数字 → 单值；数字串 → 单值；数组 → Number/数字串元素；null/空白/空数组/非法元素 → 包装 422「请选择商品」；按 default_item_id 更新同 SPU 全部 SKU）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[101,102]")
	public Object item_id;
}