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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 解密手机业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice / GlobalExceptionHandler）。
 * **双形态**：
 * 400001 带业务码——ResourceException(msg,400,400001) → Advice 写 {"data":{message,code:400001,status_code:400}}：
 * appid/encryptedData/iv 缺失（MemberNoAuthDecryptPhoneService）、code 缺失/无效、secret 未配置、微信 code2Session 失败/无 session_key/openid
 * （WxOpenPlatformClient DECRYPT_PHONE_PARITY 策略，文案恒 当前公众号或小程序未绑定或已解绑，请重新授权）。
 * 无业务码——BadRequestException（解密失败/payload JSON 解析失败/null → 授权手机号失败）→ DINGO_400 →
 * {"data":{message,status_code:400}}。
 * **本端点无 401 面**（拦截器对 decryptPhone 特判：租户解析失败置 company_id=0 放行）。
 */
@Schema(
		name = "MembersFrontDecryptPhoneBizFailEnvelope",
		description = "解密手机业务失败信封（HTTP 200，data.status_code=400；未绑定形态含 code=400001）")
public class MembersFrontDecryptPhoneBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontDecryptPhoneBizFailDataDoc data;

	@Schema(name = "MembersFrontDecryptPhoneBizFailData")
	public static class MembersFrontDecryptPhoneBizFailDataDoc {

		@Schema(description = "错误文案：当前公众号或小程序未绑定或已解绑，请重新授权（400001 形态）/ 授权手机号失败（解密/解析失败）",
				example = "当前公众号或小程序未绑定或已解绑，请重新授权")
		public String message;

		@Schema(description = "业务码（**条件键**：仅未绑定/参数缺失/code2Session 失败形态出现，固定 400001）", example = "400001")
		public Integer code;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
