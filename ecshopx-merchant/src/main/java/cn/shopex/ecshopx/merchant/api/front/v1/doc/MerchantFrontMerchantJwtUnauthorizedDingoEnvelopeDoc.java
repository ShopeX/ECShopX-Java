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
 * 仅 OpenAPI 文档；merchant front **商户 JWT** 真实 401 Dingo 信封。
 * 证据：{@code MerchantWxappJwtAuthenticationFilter} / {@code FrontMerchantAuthInterceptor}——
 * Bearer 缺失/非法/签名/issuer/exp/nbf/company_id/account_id claims/申请行缺失或跨公司 →
 * 直写 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。
 * 适用：type/list（过滤器强制，@FrontNoAuth 不豁免）与 @FrontMerchantAuth 端点。
 */
@Schema(name = "MerchantFrontMerchantJwtUnauthorizedDingoEnvelope")
public class MerchantFrontMerchantJwtUnauthorizedDingoEnvelopeDoc {

	@Schema(description = "Dingo 401 data")
	public MerchantFrontMerchantJwtUnauthorizedDataDoc data;

	@Schema(name = "MerchantFrontMerchantJwtUnauthorizedData")
	public static class MerchantFrontMerchantJwtUnauthorizedDataDoc {

		@Schema(description = "固定文案", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "HTTP 状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
