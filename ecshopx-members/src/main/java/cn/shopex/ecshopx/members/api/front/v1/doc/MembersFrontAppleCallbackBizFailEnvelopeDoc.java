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
 * 仅 OpenAPI 文档；Apple OAuth 回调业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}）。
 * 唯一文案（SocialTrustLoginService.buildAppleH5LandingUrl）：缺少 H5 域名配置——
 * 重定向构建时 host 与 common.h5_base_url 不一致/为空（resolve 已先行校验，此分支为二次防线）。
 * 另有**真实 500/400 纯文本响应**（非 JSON，见 @Operation.description 与对应 @ApiResponse）。
 */
@Schema(
		name = "MembersFrontAppleCallbackBizFailEnvelope",
		description = "Apple 回调业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontAppleCallbackBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontAppleCallbackBizFailDataDoc data;

	@Schema(name = "MembersFrontAppleCallbackBizFailData")
	public static class MembersFrontAppleCallbackBizFailDataDoc {

		@Schema(description = "错误文案，固定 缺少 H5 域名配置", example = "缺少 H5 域名配置")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
