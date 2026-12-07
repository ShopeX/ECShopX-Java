/**
 * Copyright 2019-2026 ShopeeX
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

package cn.shopex.ecshopx.supplier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；已转账请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：body 优先且以「键是否存在」判定**（{@code mergeOrderIdRaw}）——
 * body 只要**含 order_id 键**就用 body 值（**即使为 null 也覆盖 query**，此时按缺省报「订单号不能为空」）；
 * 不含该键才用 query。
 *
 * <p>body 值归一：数组取**首个非空标量**；Number 取 longValue 的字符串；String trim；其他 toString().trim()。
 */
@Schema(
		name = "SupplierFrontSetOrderPayStatusBody",
		description = "已转账请求体（order_id；**body 含该键即覆盖 query**）")
public class SupplierFrontSetOrderPayStatusBodyDoc {

	@Schema(
			description = "订单号（**必填语义**；body 含本键即优先于 query，值为 null 时视为缺省 → 嵌入 422「订单号不能为空」；"
					+ "数组取首个非空元素，数字取整数值）",
			example = "202612070001")
	public Object order_id;
}
