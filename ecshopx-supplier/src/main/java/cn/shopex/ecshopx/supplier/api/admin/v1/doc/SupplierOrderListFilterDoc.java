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
 * 仅 OpenAPI 文档；供应商订单列表 filter 回显（**键集随命中的过滤条件动态变化**）。
 * 恒 3 键：company_id/supplier_id/is_check(恒 0)；命中时追加：order_id（Long）/receiver_mobile（String）/
 * order_date（[原始起,原始止]）+create_time|gte+create_time|lte（Unix 秒）/order_status 及伴随键
 * （cancel_status/receipt_type/ziti_status/delivery_status/invoice|neq(null)/is_invoiced，按状态别名映射，见 order_status 参数说明）。
 */
@Schema(name = "SupplierOrderListFilter")
public class SupplierOrderListFilterDoc {

	@Schema(description = "公司ID（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "供应商ID（JWT operator_id，int）", example = "5")
	public Integer supplier_id;

	@Schema(description = "恒 0", example = "0")
	public Integer is_check;

	@Schema(description = "其余回显键动态（order_id/receiver_mobile/order_date/create_time|gte/create_time|lte/order_status/cancel_status/receipt_type/ziti_status/delivery_status/invoice|neq/is_invoiced）",
			example = "{\"order_status\":\"PAYED\",\"cancel_status\":[\"NO_APPLY_CANCEL\",\"FAILS\"],\"receipt_type\":\"logistics\"}")
	public java.util.Map<String, Object> extra;
}
