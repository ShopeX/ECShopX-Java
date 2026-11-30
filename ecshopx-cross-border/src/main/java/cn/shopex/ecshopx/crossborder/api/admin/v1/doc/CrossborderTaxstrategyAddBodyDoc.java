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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；税费策略添加请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code TaxstrategyController.isAdd} +
 * {@code mergeInputLikeFlexibleResolver}（**Content-Type 依赖**：application/json →
 * query 首个非空白值并入 + body 覆盖；其他 Content-Type → 仅 body）。
 * 仅读 taxstrategy_name/taxstrategy_content 两键，其余键忽略。
 * name 校验（validatedTaxstrategyName）：须 String、trim 非空、码点数 ≤20，
 * 否则 422「策略名称不能为空,且长度不大于20个字。」；存储不 trim、无重名检查。
 * content 校验（validatedTaxstrategyContentJson）：valueToTree 后须为 JSON 数组或对象
 * （null/标量 → 422「策略内容不能为空」），序列化为字符串存储；内层键代码不读取（完全透传）。
 * 注意：详情接口（TaxstrategyInfoQueryService.getInfo）仅接受数组形态，写入对象将导致详情 422 操作失败。
 */
@Schema(
		name = "CrossborderTaxstrategyAddBody",
		description = "税费策略添加请求体（仅 2 键生效，均必填；其余键忽略；"
				+ "application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class CrossborderTaxstrategyAddBodyDoc {

	@Schema(
			description = "策略名称（**必填 String**；trim 非空且码点数 ≤20；"
					+ "缺失/非 String/空白/超长 → 422 策略名称不能为空,且长度不大于20个字。；"
					+ "存储不 trim，公司内无重名检查）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "跨境综合税")
	public String taxstrategy_name;

	@Schema(
			description = "策略内容（**必填**；须为 JSON 数组或对象，null/字符串/数字/布尔等标量 →"
					+ " 422 策略内容不能为空；序列化为字符串原样存储，内层键代码不读取（完全透传，无固定键）。"
					+ "元素可为对象/数组/含 JSON 的字符串；详情接口仅接受数组形态，"
					+ "写入对象将导致详情读取 422 操作失败）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{}]")
	public Object taxstrategy_content;
}