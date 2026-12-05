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
 * 仅 OpenAPI 文档；经纬度参数失败 data（HTTP 200 嵌入 400，BadRequestException → 方法级 DINGO_400，Advice 无 fieldErrors 分支，无 code 键）。
 */
@Schema(name = "DistributionNearAftersalesCoords400Data")
public class DistributionNearAftersalesCoords400DataDoc {

	@Schema(description = "固定文案", example = "请授权当前所在位置或传入正确的经纬度")
	public String message;

	@Schema(description = "嵌入状态码，固定 400", example = "400")
	public Integer status_code;
}
