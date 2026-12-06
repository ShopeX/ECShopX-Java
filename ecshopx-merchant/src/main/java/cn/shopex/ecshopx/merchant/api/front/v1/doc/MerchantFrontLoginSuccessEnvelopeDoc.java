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
 * 仅 OpenAPI 文档；H5 商家登录成功信封（**非标准 ApiResult：恒仅 {data:{token}}，无 code/msg 键**，
 * front MerchantController.login 直接返回服务 Map）。
 * 证据：{@code MerchantWxappLoginService.loginWxapp}——短信码消费 → 入驻申请行复用或新建
 * （平台关闭 → 422 平台不支持商户入驻；新建 audit_status=1/disabled=true/source=h5）→
 * {@code MerchantWxappJwtIssuer.issueToken}（HS256；sub=merchantaccount_{id}，claims account_id/company_id/mobile/operator_type=user）。
 * 副作用：merchant_settlement_apply 插入（首次）；短信码消费；签发商户 JWT。
 */
@Schema(name = "MerchantFrontLoginSuccessEnvelope", description = "商家登录成功（恒 {data:{token}}，无 code/msg）")
public class MerchantFrontLoginSuccessEnvelopeDoc {

	@Schema(description = "登录结果（恒 1 键 token）")
	public MerchantFrontLoginDataDoc data;

	@Schema(name = "MerchantFrontLoginData")
	public static class MerchantFrontLoginDataDoc {

		@Schema(description = "商户 HS256 JWT（sub=merchantaccount_{account_id}；claims account_id/company_id/mobile/operator_type=user）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtZXJjaGFudGFjY291bnRfMSJ9.sig")
		public String token;
	}
}
