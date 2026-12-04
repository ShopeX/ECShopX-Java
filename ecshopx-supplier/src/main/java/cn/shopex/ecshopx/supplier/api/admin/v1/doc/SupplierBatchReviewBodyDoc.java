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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量审核供应商商品请求体（**@FlexibleBody Map，读取 audit_status/item_ids/audit_reason 三键**，其余键透传执行器但不被读取）。
 * company_id 取 Operator JWT（缺失/空白/非数字/≤0 → 422「company_id 无效」），body 传入被覆盖。
 * item_ids 为**逗号分隔字符串**（Objects.toString；数字/数组 toString 后逗号拆分解析），空白段跳过，非整数段 → 422「item_ids 格式错误」。
 */
@Schema(name = "SupplierBatchReviewBody")
public class SupplierBatchReviewBodyDoc {

	@Schema(description = "审核结果（**必填**，仅 approved/rejected（trim 后精确匹配）；其他 → 422「审核结果错误」）",
			example = "approved", requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"approved", "rejected"})
	public String audit_status;

	@Schema(description = "商品ID列表（**必填**，逗号分隔字符串，如 \"101,102\"；空白 → 422「请选择审核商品」；非整数段 → 422「item_ids 格式错误」；全空段 → 422「请选择审核商品」）",
			example = "101,102", requiredMode = Schema.RequiredMode.REQUIRED)
	public String item_ids;

	@Schema(description = "审核原因（trim；**rejected 时必填非空**，否则 422「请输入拒绝原因」；approved 可省，落库空串）",
			example = "资质齐全")
	public String audit_reason;
}
