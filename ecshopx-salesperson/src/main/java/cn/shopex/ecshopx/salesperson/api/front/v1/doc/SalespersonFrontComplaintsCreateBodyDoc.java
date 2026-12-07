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
 * 仅 OpenAPI 文档；提交投诉导购员请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道按 Content-Type 分叉**：含 application/json → query/form 后 {@code putAll(body)}
 * （**body 覆盖同名 query**）；其他 Content-Type → **只用 body**。
 *
 * <p>**只读 complaints_content 与 complaints_images 两个键**；
 * 投诉人 user_id/company_id/user_name/user_mobile 与被投诉导购信息**全部由服务端解析**，入参无法指定。
 */
@Schema(
		name = "SalespersonFrontComplaintsCreateBody",
		description = "提交投诉请求体（complaints_content / complaints_images 两键）")
public class SalespersonFrontComplaintsCreateBodyDoc {

	@Schema(
			description =
					"投诉内容（**必填**）：trim 后空白 → 嵌入 422「投诉内容不能为空」；"
							+ "**按码点数 >255 → 嵌入 422「投诉内容不能超过255个字符」**（先判长度再判空）",
			example = "服务态度不佳",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object complaints_content;

	@Schema(
			description = "投诉图片（可选；原样 trim 后落库的字符串，服务端不校验格式；缺省空串）",
			example = "https://cdn.example.com/c1.jpg")
	public Object complaints_images;
}