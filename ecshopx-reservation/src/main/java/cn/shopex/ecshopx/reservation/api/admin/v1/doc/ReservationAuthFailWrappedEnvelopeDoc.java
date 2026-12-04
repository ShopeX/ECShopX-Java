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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；排班方法内 UnauthorizedException（JWT 属性缺失/非 Map →「未登录」）→ 真实 HTTP 401：
 * 类级 @DingoResponse unauthorized 缺省 false → handleUnauthorizedByAnnotation → dingoStyleUnauthorized401() 固定文案
 * {"data":{message:"Unable to authenticate user.",code:401001,status_code:401}}（**原始「未登录」不外露**）。
 */
@Schema(name = "ReservationAuthFailWrappedEnvelope")
public class ReservationAuthFailWrappedEnvelopeDoc {

	@Schema(description = "错误详情")
	public ReservationAuthFailWrappedDataDoc data;

	@Schema(name = "ReservationAuthFailWrappedData")
	public static class ReservationAuthFailWrappedDataDoc {

		@Schema(description = "固定文案", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
