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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加物品批次请求体（{@code BatchsController.createBatchs} + mergeInputLikeFlexibleResolver:271-282）。
 * @FlexibleBody(required=false) Map 双通道：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。
 * 校验（均 BadRequestException → HTTP 200 嵌入 422，badRequest=DINGO_422）：
 * thing_id 必填正整数（「物品id必填」）；batch_number/batch_name 必填非空（「请填写批次编号」/「请填写批次名称」，非字符串 toString，不 trim）；
 * batch_quantity 必填正整数（「请填写批次件数」）；show_trace **键必填**（缺失/null/空白串 →「是否显示流通信息」）。
 * show_trace 值语义（ValuePresence.hasEffectiveValue）：仅有效真值（true/非0数/非空非"0"串/非空集合）才显式置 true；
 * **false/"0"/0 → 不设置 → 域缺省 true，响应 show_trace 恒 true**。
 * trace_info 可选：键存在且有效值才写库（null/""/"0"/0/false/[]/{} → 不写 → DB null → 响应 []）。
 * distributor_id：gate 读取（staff 店铺范围校验），**不落库**。
 */
@Schema(name = "OneCodeBatchsCreateBody")
public class OneCodeBatchsCreateBodyDoc {

	@Schema(description = "物品 ID（**必填**；正整数或数字字符串；null/空白/非数字/<1 → 嵌入 422「物品id必填」）", example = "1")
	public Object thing_id;

	@Schema(description = "批次编号（**必填**；非空，非字符串 toString，不 trim；null/空白 → 嵌入 422「请填写批次编号」）", example = "B20231101001")
	public Object batch_number;

	@Schema(description = "批次名称（**必填**；非空；null/空白 → 嵌入 422「请填写批次名称」）", example = "示例批次")
	public Object batch_name;

	@Schema(description = "批次件数（**必填**；正整数；null/空白/非数字/<1 → 嵌入 422「请填写批次件数」）", example = "100")
	public Object batch_quantity;

	@Schema(
			description =
					"是否显示流通信息（**键必填**：缺失/null/空白串 → 嵌入 422「是否显示流通信息」；仅有效真值显式置 true，false/\"0\"/0 不改域缺省 true，响应恒 true）",
			example = "true")
	public Object show_trace;

	@Schema(
			description =
					"流通信息（可选；json_array；键存在且有效值才写库，null/\"\"/\"0\"/0/false/[]/{} → 不写 → 响应 []）",
			example = "[]")
	public Object trace_info;

	@Schema(
			description =
					"店铺 ID（可选；仅 gate 读取——staff 类型且 JWT 带店铺列表时校验范围，越权 → 嵌入 403「您没有权限管理此店铺」；**不落库**）",
			example = "0")
	public Object distributor_id;
}