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
 * 仅 OpenAPI 文档；经纬度参数失败信封（HTTP 200 {data:{message,status_code:400}}；方法级 @DingoResponse(resource=PLAIN, badRequest=DINGO_400) → DistributionFrontV1BadRequestFieldErrorsAdvice 嵌入 400，无 errors）。
 * 文案：请授权当前所在位置或传入正确的经纬度（lng ∉[-180,180] / lat ∉[-90,90] / BigDecimal 解析失败；仅传其一时只校验该项）。
 */
@Schema(name = "DistributionNearAftersalesCoords400Envelope")
public class DistributionNearAftersalesCoords400EnvelopeDoc {

	@Schema(description = "坐标失败 data（嵌入 400）")
	public DistributionNearAftersalesCoords400DataDoc data;
}
