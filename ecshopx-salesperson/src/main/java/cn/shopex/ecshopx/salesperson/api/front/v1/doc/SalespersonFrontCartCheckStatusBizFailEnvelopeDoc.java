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
 * 仅 OpenAPI 文档；修改购物车选中状态**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（服务内硬编码）：
 * <ul>
 *   <li>**您的账号有误** —— auth.salesperson_id 或 auth.company_id 宽松解析后 ≤0</li>
 *   <li>**购物车参数错误** —— cart_id 缺失/null/空串/"0"/非数字/≤0；
 *       或数组为空、数组含非正元素；或既非字符串/数字/集合/数组的其他类型</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontCartCheckStatusBizFailEnvelope",
		description = "修改购物车选中状态业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontCartCheckStatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontCartCheckStatusBizFailDataDoc data;

	@Schema(name = "SalespersonFrontCartCheckStatusBizFailData")
	public static class SalespersonFrontCartCheckStatusBizFailDataDoc {

		@Schema(description = "错误文案（您的账号有误 / 购物车参数错误）", example = "购物车参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}