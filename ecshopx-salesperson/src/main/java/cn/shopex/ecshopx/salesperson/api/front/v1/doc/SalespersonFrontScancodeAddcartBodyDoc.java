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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；扫条形码加入购物车请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道按 Content-Type 分叉**：含 application/json → query/form 后 {@code putAll(body)}
 * （**body 覆盖同名 query**）；其他 Content-Type → **只用 body**。
 *
 * <p>**只读 barcode 一个键**；company_id / distributor_id / salesperson_id 取自鉴权结果，
 * **num 固定 1、is_checked 固定 true、按累加方式加入购物车**，入参不可指定。
 */
@Schema(
		name = "SalespersonFrontScancodeAddcartBody",
		description = "扫码加购请求体（只读 barcode；数量固定 1、选中固定 true、累加）")
public class SalespersonFrontScancodeAddcartBodyDoc {

	@Schema(
			description =
					"商品条码（**唯一被读取的键**；缺失/null 按 \"0\" 处理）。"
							+ "按 (company_id, distributor_id, barcode) 查商品，查无 → 嵌入 422「商品找不到.」",
			example = "6901234567890")
	public Object barcode;
}