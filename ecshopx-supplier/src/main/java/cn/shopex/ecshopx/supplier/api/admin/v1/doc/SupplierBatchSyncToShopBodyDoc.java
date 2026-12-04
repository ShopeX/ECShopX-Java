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
 * 仅 OpenAPI 文档；批量同步供应商商品到店铺请求体（**@FlexibleBody Map，仅读取 item_ids 一键**，其余键忽略）。
 * company_id/distributor_id 取 Operator JWT（缺失/空白/非数字/≤0 → 各自 422「company_id 无效」/「distributor_id 无效」）；
 * **JWT operator_type 须为 distributor（忽略大小写），否则 ForbiddenException → HTTP 200 {data:{message:仅店铺可同步供应商商品,status_code:403}}**。
 * item_ids 逗号分隔字符串；空白段跳过；去重保序逐 ID 执行。
 */
@Schema(name = "SupplierBatchSyncToShopBody")
public class SupplierBatchSyncToShopBodyDoc {

	@Schema(description = "商品ID列表（**必填**，逗号分隔字符串；空白/全空段 → 422「请选择需要同步的商品」；非整数段 → 422「item_ids 格式错误」；重复 ID 去重）",
			example = "101,102", requiredMode = Schema.RequiredMode.REQUIRED)
	public String item_ids;
}
