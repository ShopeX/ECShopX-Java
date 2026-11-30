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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；App 短信验证码成功信封：
 * {@code ApiResult.ok(Map.of("status", true))}，data 恒 {status:true}。
 * **注意**：发送通道返回 false（如 Shopex 网关失败/无主通道 fallback）时控制器忽略返回值，
 * 仍响应 {status:true}（静默发送失败）；通道抛出的异常才走失败信封。
 */
@Schema(name = "CompanysOperatorAppSmsCodeSuccessEnvelope")
public class CompanysOperatorAppSmsCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送受理结果（恒 {status:true}；通道返回 false 时亦同形）")
	public CompanysOperatorAppSmsCodeDataDoc data;

	@Schema(name = "CompanysOperatorAppSmsCodeData")
	public static class CompanysOperatorAppSmsCodeDataDoc {

		@Schema(description = "受理标记（布尔 true）", example = "true")
		public Boolean status;
	}
}