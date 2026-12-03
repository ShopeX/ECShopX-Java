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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一物一码 admin 401 双形态信封（均真实 HTTP 401）：
 * ① AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 {data:{message,status_code:401}}（无 code 键；
 * message 为固定英文句或「登录验证错误」，AdminAuthInterceptor.writeUnauthorized）；
 * ② 方法内 Operator JWT 属性缺失/非 Map 抛 UnauthorizedException——类级 @DingoResponse **unauthorized=false（缺省）** →
 * {@code GlobalExceptionHandler.handleUnauthorized} 标准 ApiResult {code:401,msg:"未登录"}（data 省略）。
 */
@Schema(name = "OneCodeAuthFailEnvelope")
public class OneCodeAuthFailEnvelopeDoc {

	@Schema(description = "标准 ApiResult 业务码（形态②固定 401；形态① Dingo 无此键）", example = "401")
	public Integer code;

	@Schema(description = "标准 ApiResult 错误文案（形态②，如「未登录」；NON_NULL，Dingo 形态省略）", example = "未登录")
	public String msg;

	@Schema(description = "Dingo 错误详情（形态①；标准 ApiResult 形态无此键）")
	public OneCodeAuthFailDingoDataDoc data;

	@Schema(name = "OneCodeAuthFailDingoData")
	public static class OneCodeAuthFailDingoDataDoc {

		@Schema(
				description = "拦截器拒绝文案：固定英文句（缺失/非法 Authorization）或「登录验证错误」（token 过期/解析失败）",
				example = "Failed to authenticate because of bad credentials or an invalid authorization header.")
		public String message;

		@Schema(description = "固定 401", example = "401")
		public Integer status_code;
	}
}