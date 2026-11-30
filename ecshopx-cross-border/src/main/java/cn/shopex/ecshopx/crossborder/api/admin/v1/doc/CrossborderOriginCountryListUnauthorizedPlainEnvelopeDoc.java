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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取产地国列表控制器 UnauthorizedException 形态（真实 HTTP 401）。
 * 证据：{@code OriginCountryController.getList}（:99-102，JWT 属性非 Map → UnauthorizedException「未登录」）；
 * 类级 @DingoResponse **unauthorized 缺省 false** → {@code GlobalExceptionHandler.handleUnauthorized}
 * 走默认分支：真实 HTTP 401 {@code ApiResult.fail(401, "未登录")}（NON_NULL，data 省略；
 * **非 Dingo 信封、非 401001 包装**，与 companys 控制器不同）。
 */
@Schema(name = "CrossborderOriginCountryListUnauthorizedPlainEnvelope")
public class CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（控制器原文透出：未登录）", example = "未登录")
	public String msg;
}