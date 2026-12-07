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
 * 仅 OpenAPI 文档；修改购物车选中状态请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道按 Content-Type 分叉**：含 application/json → query/form 后 {@code putAll(body)}
 * （**body 覆盖同名 query**）；其他 Content-Type → **只用 body**。
 *
 * <p>**只读 cart_id 与 is_checked 两个键**；company_id 取自鉴权结果，
 * **UPDATE 只按 company_id + cart_id，不再校验 salesperson_id 归属**。
 */
@Schema(
		name = "SalespersonFrontCartCheckStatusBody",
		description = "修改购物车选中状态请求体（cart_id / is_checked 两键）")
public class SalespersonFrontCartCheckStatusBodyDoc {

	@Schema(
			description =
					"购物车行 ID（**必填**）：可为正整数、数字串，或**数组**（批量）。"
							+ "缺失/null/空串/\"0\"/非数字/≤0（数组含任一非正元素或为空数组）→ 嵌入 422「购物车参数错误」。"
							+ "**数字类型允许负数**（仅排除 0），与字符串分支不同",
			example = "[8001,8002]")
	public Object cart_id;

	@Schema(
			description =
					"是否选中（**缺省 false**）：布尔原值；数字 0 → false，其余数字 → true；"
							+ "字符串空白或 \"false\" → false，**其余非空字符串（含 \"0\"）→ true**",
			example = "true")
	public Object is_checked;
}