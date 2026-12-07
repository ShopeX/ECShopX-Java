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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；取消报名记录请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道优先级与常见端点相反**：{@code @RequestParam record_id}（query/form）**优先**，
 * 只有其为空白时才取 body.record_id（**body 不覆盖 query**）。
 *
 * <p>body 另可读 {@code country_code} 作为文案语言兜底（query country_code 优先）。
 */
@Schema(
		name = "SelfserviceFrontCancelRecordBody",
		description = "取消报名记录请求体（record_id；**query 优先于 body**）")
public class SelfserviceFrontCancelRecordBodyDoc {

	@Schema(
			description =
					"报名记录 ID（**必填语义**；**query/form 同名参数优先，本键仅在其空白时生效**）。"
							+ "取前导数字后为 0 → 嵌入 422「请指定报名记录ID」",
			example = "9001")
	public Object record_id;

	@Schema(
			description = "文案语言（可选；**query country_code 优先**，都无则取公司默认语言）",
			example = "zh-CN")
	public Object country_code;
}