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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 控制器包装形态：类注解 unauthorized=true，控制器 UnauthorizedException("未登录")
 * （JWT 属性非 Map / company_id 缺失或非数字）经 dingoStyleUnauthorized401 → HTTP 401
 * {"data":{"message":"Unable to authenticate user.","code":401001,"status_code":401}}（原文案不透出）。
 */
@Schema(name = "ShuyunAuthFailWrappedEnvelope")
public class ShuyunAuthFailWrappedEnvelopeDoc {

	@Schema(description = "错误详情")
	public ShuyunAuthFailWrappedDataDoc data;

	@Schema(name = "ShuyunAuthFailWrappedData")
	public static class ShuyunAuthFailWrappedDataDoc {

		@Schema(description = "错误文案，固定「Unable to authenticate user.」", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "业务状态码，固定 401（HTTP 亦 401）", example = "401")
		public Integer status_code;
	}
}
