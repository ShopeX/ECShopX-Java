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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；merchant front 真实 HTTP 401 标准 ApiResult 形态（**非 Dingo**）。
 * 证据：类级 @DingoResponse 未设 unauthorized（缺省 false）→ GlobalExceptionHandler.handleUnauthorized
 * 走标准 ApiResult.fail(401, 原文案)（NON_NULL，data 省略）——
 * 方法内 company_id 属性缺失抛 UnauthorizedException("无权访问该API,非法访问！") **原文透出**；
 * FrontNoAuthInterceptor 租户解析失败直写 ApiResult.fail(401, msg)（同形态）。
 */
@Schema(name = "MerchantFrontUnauthorizedPlainEnvelope", description = "merchant front 401 标准 ApiResult（msg 原文透出，data 省略）")
public class MerchantFrontUnauthorizedPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（原文透出，如 无权访问该API,非法访问！）", example = "无权访问该API,非法访问！")
	public String msg;
}
