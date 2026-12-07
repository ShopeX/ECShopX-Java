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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；砍价列表分页参数类型错误信封（**真实 HTTP 400**，标准 ApiResult，data 被 NON_NULL 省略）。
 *
 * <p>证据：{@code page}/{@code pageSize} 声明为 {@code Integer} 且无 defaultValue，
 * 传入非整数时 Spring 抛 {@code MethodArgumentTypeMismatchException} →
 * {@code GlobalExceptionHandler.handleTypeMismatch} → {@code ApiResult.fail(400, "参数类型错误: " + name)}
 * （该 handler 不走 Dingo 包装，故为**真实 400 + 标准信封**）。
 */
@Schema(
		name = "PromotionsFrontBargainListParam400Envelope",
		description = "砍价列表分页参数类型错误（真实 HTTP 400，标准 ApiResult）")
public class PromotionsFrontBargainListParam400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数类型错误: page / 参数类型错误: pageSize）", example = "参数类型错误: page")
	public String msg;
}