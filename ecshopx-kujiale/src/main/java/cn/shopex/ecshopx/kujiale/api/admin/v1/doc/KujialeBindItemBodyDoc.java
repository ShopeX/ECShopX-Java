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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定设计师作品与商品请求体（KuController.bindDesignerWorksItem，
 * {@code @FlexibleBody KujialeDesignerWorksBindItemRequest}，required 缺省 true）。
 * 证据：请求 DTO 仅 item_id/design_id 两键（@JsonProperty，JsonNode 承载，@JsonIgnoreProperties 忽略未知键）；
 * JSON 通道 objectMapper.readValue；非 JSON Content-Type 走 FlexibleHttpServletParameterMap.toObjectMap
 * （query/form 等价：重复键/[]/下标键折叠为数组，标量保持字符串）后 convertValue。
 * item_id 归一化（normalizeItemIds/parsePositiveLong）：正整数（整数 >0；整数值浮点 >0 且 ≤Long.MAX；
 * 字符串 BigDecimal 正整数）；非法元素静默丢弃、去重保序；全部无效 → Resource「item_id 参数无效」。
 * design_id 必须为非空 JSON 字符串（非字符串 → validation.string）。
 */
@Schema(name = "KujialeBindItemBody", description = "绑定请求体（item_id + design_id；未知键忽略）")
public class KujialeBindItemBodyDoc {

	@Schema(
			description =
					"商品 ID（必填；正整数或正整数数组，元素可为整数/整数值浮点/数字字符串；非法元素静默丢弃、去重保序；"
							+ "缺失/null → 包装 422「422 Unprocessable Content」；归一化后为空 → 包装 422「item_id 参数无效」；"
							+ "form/query 通道可用重复键 item_id=1&item_id=2 或 item_id[]=1&item_id[]=2）",
			example = "[7,8]")
	public Object item_id;

	@Schema(
			description =
					"设计师作品 ID（必填；非空字符串；缺失/null/空串/非字符串 → 包装 422「422 Unprocessable Content」）",
			example = "design-1")
	public String design_id;
}