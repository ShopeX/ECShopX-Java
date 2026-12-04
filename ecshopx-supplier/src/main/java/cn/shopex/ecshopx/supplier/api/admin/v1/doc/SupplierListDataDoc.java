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
 * 仅 OpenAPI 文档；供应商列表 data（恒 3 键）。查询 supplier WHERE company_id（JWT）ORDER BY id DESC 分页。
 */
@Schema(name = "SupplierListData")
public class SupplierListDataDoc {

	@Schema(description = "总数（selectPage total）", example = "1")
	public Long total_count;

	@Schema(description = "当前页行（恒 18 键+条件键 check_state）")
	public java.util.List<SupplierListRowDoc> list;

	@Schema(description = "过滤回显（company_id 恒有+命中条件键；键名含 |like 后缀，见样例）",
			example = "{\"company_id\":1,\"supplier_name|like\":\"示例\",\"is_check\":1}")
	public java.util.Map<String, Object> filter;
}
