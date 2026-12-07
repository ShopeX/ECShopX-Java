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
 * 仅 OpenAPI 文档；导购员信息免登**校验失败**信封（**HTTP 仍 200**，
 * {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>唯一可证文案：**请输入导购员id** —— 控制器 {@code dingoValidation422} **直接构造响应**（不抛异常），
 * 两种触发：salesperson_id 无有效值（null/空白/字面 "0"），或取前导数字后 ≤0。
 *
 * <p>**导购查无不走本形态**：返回 {@code data:{distributor:[]}}。
 */
@Schema(
		name = "SalespersonFrontNologinInfoParamFailEnvelope",
		description = "导购员信息免登校验失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontNologinInfoParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontNologinInfoParamFailDataDoc data;

	@Schema(name = "SalespersonFrontNologinInfoParamFailData")
	public static class SalespersonFrontNologinInfoParamFailDataDoc {

		@Schema(description = "错误文案，固定「请输入导购员id」", example = "请输入导购员id")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}