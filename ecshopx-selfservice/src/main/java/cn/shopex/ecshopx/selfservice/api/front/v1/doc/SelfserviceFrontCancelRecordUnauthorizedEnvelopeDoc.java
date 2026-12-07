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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；取消报名记录**未登录**信封（**真实 HTTP 401**，Dingo 形态）。
 *
 * <p>证据：claims 无有效 user_id → {@code UnauthorizedException(i18n「请登录后再取消」)}；
 * 类级 {@code unauthorized=true} 且 {@code unauthorizedPassMessage} 默认 false →
 * {@code GlobalExceptionHandler} 用**固定英文文案**覆盖，返回
 * {@code {data:{message:"Unable to authenticate user.",code:401001,status_code:401}}}。
 *
 * <p>**「请登录后再取消」不会出现在响应中**（被固定文案覆盖）。
 */
@Schema(
		name = "SelfserviceFrontCancelRecordUnauthorizedEnvelope",
		description = "取消报名记录未登录（真实 HTTP 401，Dingo 401001，固定英文文案）")
public class SelfserviceFrontCancelRecordUnauthorizedEnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public SelfserviceFrontCancelRecordUnauthorizedData data;

	@Schema(name = "SelfserviceFrontCancelRecordUnauthorizedData")
	public static class SelfserviceFrontCancelRecordUnauthorizedData {

		@Schema(description = "错误文案（固定英文，覆盖 i18n 原文）", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}