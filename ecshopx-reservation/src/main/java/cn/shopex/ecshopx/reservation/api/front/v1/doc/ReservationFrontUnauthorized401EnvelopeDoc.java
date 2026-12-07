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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；reservation wxapp 端点**真实 HTTP 401 标准 ApiResult**信封。
 *
 * <p>证据：类级 {@code @DingoResponse} **未设 unauthorized**（默认 false）→
 * {@code GlobalExceptionHandler.handleUnauthorized} 走 else 分支：
 * {@code ResponseEntity.status(401).body(ApiResult.fail(401, ex.getMessage()))}，
 * data 为 null 被 NON_NULL 省略 → **{code:401,msg:"未登录"}**（**非 Dingo 形态**）。
 *
 * <p>本端点触发路径：session 过滤器已放行但请求属性不是 Map（防御分支）→
 * {@code UnauthorizedException("未登录")}。
 */
@Schema(
		name = "ReservationFrontUnauthorized401Envelope",
		description = "真实 HTTP 401 标准 ApiResult（类级 unauthorized 默认 false）")
public class ReservationFrontUnauthorized401EnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（本端点为「未登录」）", example = "未登录")
	public String msg;
}