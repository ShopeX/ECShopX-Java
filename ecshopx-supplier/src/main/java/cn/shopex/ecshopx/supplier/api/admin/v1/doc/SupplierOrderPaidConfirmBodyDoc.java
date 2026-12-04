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
 * 仅 OpenAPI 文档；确认付款请求体（**类型化 @FlexibleBody SupplierOrderPaidConfirmRequest DTO，仅 order_id 一键**）。
 * body null / order_id null → 按 0 处理 → 422「订单不存在」。company_id/supplier_id(=operator_id) 取 Operator JWT。
 * 仅 body 通道（无 query 回填）。
 */
@Schema(name = "SupplierOrderPaidConfirmBody")
public class SupplierOrderPaidConfirmBodyDoc {

	@Schema(description = "平台订单ID（**必填**；null/0/不存在/非本供应商 → 422「订单不存在」；须 WAIT_PAID_CONFIRM 状态）",
			example = "7001", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long order_id;
}
