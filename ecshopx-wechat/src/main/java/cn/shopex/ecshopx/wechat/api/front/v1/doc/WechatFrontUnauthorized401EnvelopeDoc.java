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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；wechat front **company 上下文缺失**信封（**真实 HTTP 401**，Dingo 形态）。
 *
 * <p>证据：WxappController.requireCompanyId 依次尝试 H5_COMPANY_ID 属性 → claims.company_id →
 * **请求参数 company_id**（FlexibleHttpServletParameterMap），三者都取不到正整数时抛
 * {@code UnauthorizedException("无权访问该API,非法访问！")}；类级 unauthorized=true 且未开 passMessage
 * → **固定英文文案覆盖** + code 401001。方法级 @FrontNoAuth，不校验会员 JWT。
 */
@Schema(
		name = "WechatFrontUnauthorized401Envelope",
		description = "company 上下文缺失（真实 HTTP 401，Dingo 401001，固定英文文案）")
public class WechatFrontUnauthorized401EnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public WechatFrontUnauthorized401DataDoc data;

	@Schema(name = "WechatFrontUnauthorized401Data")
	public static class WechatFrontUnauthorized401DataDoc {

		@Schema(description = "错误文案（固定英文，覆盖原文）", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}
