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
 * 仅 OpenAPI 文档；提交子任务参数请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道无条件合并**：先 {@code toObjectMap(request)}（query/form）再 {@code putAll(body)}，
 * **body 覆盖同名 query**（不按 Content-Type 分叉）。
 *
 * <p>**读取 5 个键**：subtask_id / distributor_id / shop_code / employee_number / item_id。
 * 数值键宽松解析：null、空白、字面 "undefined"/"null"、非数字 **一律按 0**。
 *
 * <p>**校验不通过不报错**，而是返回 {@code status:true} + {@code input} 回显 + {@code error} 文案。
 * unionid 由 claims 优先、入参 unionid/union_id 兜底解析后随 Job 派发。
 */
@Schema(
		name = "SalespersonFrontSubtaskPostBody",
		description = "提交子任务参数请求体（5 个可读键；校验失败以 status:true + error 返回）")
public class SalespersonFrontSubtaskPostBodyDoc {

	@Schema(
			description = "子任务 ID（**业务必需**；宽松解析，≤0 → 返回 error「参数不正确」）",
			example = "701")
	public Object subtask_id;

	@Schema(
			description = "店铺 ID（与 shop_code **二选一**；两者都无效 → error「参数不正确」；"
					+ ">0 且未传 shop_code 时按有效店铺反查 shop_code）",
			example = "12")
	public Object distributor_id;

	@Schema(
			description = "门店编码（与 distributor_id 二选一；反查后仍为空 → error「门店信息获取失败」）",
			example = "SH001")
	public Object shop_code;

	@Schema(
			description = "员工工号（**业务必需**；trim 后空白 → error「参数不正确」）",
			example = "S001")
	public Object employee_number;

	@Schema(description = "商品 SKU ID（可选；宽松解析，缺省 0，随 Job 派发）", example = "1001")
	public Object item_id;
}