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
 * 仅 OpenAPI 文档；供应商信息 data（恒 2 键 supplier_info/filter）。查询 supplier WHERE company_id+operator_id（JWT）LIMIT 1。
 */
@Schema(name = "SupplierInfoData")
public class SupplierInfoDataDoc {

	@Schema(description = "供应商信息（命中 15 键 / 未命中 9 键全空串）",
			oneOf = {SupplierInfoRowDoc.class, SupplierInfoEmptyDoc.class})
	public Object supplier_info;

	@Schema(description = "查询条件回显（恒 2 键 company_id/operator_id，取 JWT）",
			example = "{\"company_id\":1,\"operator_id\":5}")
	public java.util.Map<String, Long> filter;
}
