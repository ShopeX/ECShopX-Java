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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；OperatorJwtAuthenticationFilter 直接写出的 401 信封（真实 HTTP 401）。
 *
 * <p>{@code {"data":{message,status_code:401}}}，**无 code 字段**。
 * 无 Authorization / 非 Bearer / 空 token → 固定英文文案；
 * 黑名单、过期、解析失败 → 「登录验证错误」。
 */
@Schema(
		name = "ThirdPartyOperatorFilter401Envelope",
		description = "运营 JWT 过滤器 401（真实 HTTP 401；data 仅 message/status_code）")
public class ThirdPartyOperatorFilter401EnvelopeDoc {

	@Schema(description = "错误详情")
	public Data data;

	@Schema(name = "ThirdPartyOperatorFilter401Data")
	public static class Data {

		@Schema(
				description = "错误文案",
				example = "Failed to authenticate because of bad credentials or an invalid authorization header.")
		public String message;

		@Schema(description = "状态码，固定 401（**无 code 字段**）", example = "401")
		public Integer status_code;
	}
}