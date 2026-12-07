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
 * 仅 OpenAPI 文档；投诉详情**参数失败**信封（**HTTP 仍 200**，方法级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>**导购更新用户信息错误** —— claims 属性非 Map、user_id 缺失/≤0/空白/字面 "0"/非数字，或超出 int 范围</li>
 *   <li>**参数错误** —— path id 取前导数字后仍无法解析为 int（如超长数字串）</li>
 * </ul>
 *
 * <p>**注意**：path id 为空白或字面 "0" **不报错**，而是返回 {@code data:[]}；
 * 非数字串取前导数字（无数字 → "0"）后多半查无，同样返回 {@code data:[]}。
 */
@Schema(
		name = "SalespersonFrontComplaintsDetailParamFailEnvelope",
		description = "投诉详情参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontComplaintsDetailParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontComplaintsDetailParamFailDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsDetailParamFailData")
	public static class SalespersonFrontComplaintsDetailParamFailDataDoc {

		@Schema(description = "错误文案（导购更新用户信息错误 / 参数错误）", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}