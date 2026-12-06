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
 * 仅 OpenAPI 文档；H5 商家登录业务失败信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) →
 * GlobalExceptionHandler → {"data":{message,status_code:422}}，无 code/msg 键；merchant front 无专属 Advice）。
 * 固定文案（证据 MerchantWxappLoginService）：
 * 企业 ID 不能为空（company_id 空值形态且 Origin 解析失败/非正整数）；手机号不能为空；请输入正确的手机号；
 * 短信验证码不能为空；短信验证码错误；平台不支持商户入驻（新申请且平台 status=false）；提交失败，请重试（插入失败）。
 * JWT 密钥缺失/签发异常 → 500。
 */
@Schema(
		name = "MerchantFrontLoginBizFailEnvelope",
		description = "商家登录业务失败信封（HTTP 200，data.status_code=422）")
public class MerchantFrontLoginBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontLoginBizFailDataDoc data;

	@Schema(name = "MerchantFrontLoginBizFailData")
	public static class MerchantFrontLoginBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 7 条）", example = "短信验证码错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
