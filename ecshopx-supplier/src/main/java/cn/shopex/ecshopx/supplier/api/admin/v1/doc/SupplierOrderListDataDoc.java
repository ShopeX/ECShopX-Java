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
 * 仅 OpenAPI 文档；供应商订单列表 data（恒 4 键）。查询 supplier_order WHERE company_id+supplier_id（JWT）ORDER BY id DESC 分页。
 */
@Schema(name = "SupplierOrderListData")
public class SupplierOrderListDataDoc {

	@Schema(description = "总数（selectPage total）", example = "1")
	public Long total_count;

	@Schema(description = "当前页订单行（每行恒 77 键）")
	public java.util.List<SupplierOrderListRowDoc> list;

	@Schema(description = "datapass 标记回显（header 优先→query→缺省 0；**原样透传不脱敏**）", example = "0")
	public Object datapass_block;

	@Schema(description = "过滤条件回显（恒 3 键+动态命中键）")
	public SupplierOrderListFilterDoc filter;
}
