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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户 ForbiddenException 信封（**HTTP 仍 200**）：类级 @DingoResponse 存在 →
 * {@code GlobalExceptionHandler.handleForbidden} 走 dingoStyleError(msg, 403)，写出
 * {@code {"data":{message,status_code:403}}}（无 code 键）。
 * 来源：JWT company_id null/≤0 → 「未激活」；公司查无/被禁用（CompanysActivationService.assertShopOperatorCompanyActive）
 * → 「未激活或者被禁止登入」。AdminAuth 拦截器 writeForbidden 的真实 HTTP 403 标准 ApiResult 不走本形态。
 */
@Schema(name = "MerchantForbiddenDingoEnvelope")
public class MerchantForbiddenDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantForbiddenDingoDataDoc data;

	@Schema(name = "MerchantForbiddenDingoData")
	public static class MerchantForbiddenDingoDataDoc {

		@Schema(description = "错误文案：未激活 / 未激活或者被禁止登入", example = "未激活")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}