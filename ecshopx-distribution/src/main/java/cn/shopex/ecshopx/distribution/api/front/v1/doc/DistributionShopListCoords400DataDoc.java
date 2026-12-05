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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经纬度参数失败 data（HTTP 200 嵌入 400，BadRequestException(经纬度范围错误.) → 方法级 DINGO_400 + Advice 展开 errors）。errors：仅传其一 → 缺失项 [validation.required]；非数字 → lng/lat [validation.numeric]；越界 → lng [经度超出允许范围] / lat [纬度超出允许范围]。
 */
@Schema(name = "DistributionShopListCoords400Data")
public class DistributionShopListCoords400DataDoc {

	@Schema(description = "固定文案", example = "经纬度范围错误.")
	public String message;

	@Schema(description = "字段错误（三种形态见类注释）", example = "{\"lng\":[\"validation.numeric\"],\"lat\":[\"validation.numeric\"]}")
	public java.util.Map<String, java.util.List<String>> errors;

	@Schema(description = "嵌入状态码，固定 400", example = "400")
	public Integer status_code;
}
