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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新排序请求体（{@code @FlexibleBody(required=false) Map}，仅取 enterprise_id/sort 两键）。
 * 证据：{@code EnterpriseController.setSort}（:1042-1059）whitelist(enterprise_id, sort) →
 * {@code EnterpriseCreateService.setSort}（:231-284）：enterprise_id 必填（空/≤0 → 422「企业ID不能为空」）；sort 必填（缺失/非整数/越界 → 422「填写的排序编号超出范围」）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价。**本端点无 @Activated**。
 */
@Schema(
		name = "EnterpriseSortBody",
		description = "更新排序请求体（enterprise_id、sort 均必填）")
public class EnterpriseSortBodyDoc {

	@Schema(
			description = "企业 ID（必填；字符串或数字；缺失/空白/≤0 → 422「企业ID不能为空」；企业不存在 → 422「记录已经删除！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object enterprise_id;

	@Schema(
			description = "排序值（必填；整数 0～2147483647；缺失/非整数/越界 → 422「填写的排序编号超出范围」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Integer sort;
}