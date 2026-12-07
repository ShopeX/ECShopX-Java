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
 * 仅 OpenAPI 文档；selfservice front **数值 query 参数类型错误**信封（**真实 HTTP 400**，标准 ApiResult）。
 *
 * <p>证据：数值型 {@code @RequestParam}（如 joinActivity 的 activity_id/record_id/distributor_id 为 long）
 * 传非数字时 Spring 抛 {@code MethodArgumentTypeMismatchException} →
 * {@code GlobalExceptionHandler.handleTypeMismatch} →
 * {@code ApiResult.fail(400, "参数类型错误: " + name)}（**不走 Dingo 包装**）。
 */
@Schema(
		name = "SelfserviceFrontParamTypeMismatch400Envelope",
		description = "数值 query 参数类型错误（真实 HTTP 400，标准 ApiResult）")
public class SelfserviceFrontParamTypeMismatch400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数类型错误: {参数名}）", example = "参数类型错误: activity_id")
	public String msg;
}