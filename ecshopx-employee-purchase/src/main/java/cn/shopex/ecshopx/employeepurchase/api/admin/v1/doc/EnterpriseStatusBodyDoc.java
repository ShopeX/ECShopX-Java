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
 * 仅 OpenAPI 文档；更新企业状态请求体（{@code @FlexibleBody(required=false) Map}，仅取 enterprise_id/disabled 两键）。
 * 证据：{@code EnterpriseController.updateStatus}（:1024-1040）whitelist(enterprise_id, disabled) →
 * {@code EnterpriseCreateService.updateStatus}（:286-339）：enterprise_id 必填（空/≤0 → 422「企业ID不能为空」）；disabled 必填（缺失/null/空白 → 422「状态不能为空」，parseDisabledLoose 归一）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价。
 */
@Schema(
		name = "EnterpriseStatusBody",
		description = "更新企业状态请求体（enterprise_id、disabled 均必填）")
public class EnterpriseStatusBodyDoc {

	@Schema(
			description = "企业 ID（必填；字符串或数字；缺失/空白/≤0 → 422「企业ID不能为空」；企业不存在 → 422「记录已经删除！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object enterprise_id;

	@Schema(
			description = "禁用状态（必填；boolean true/false、字符串 \"true\"/\"false\"、0/1 兼容；缺失/null/空白 → 422「状态不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public Object disabled;
}