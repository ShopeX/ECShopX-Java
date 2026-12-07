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
 * 仅 OpenAPI 文档；提醒开关请求体格式错误（**真实 HTTP 400**，标准 ApiResult，data 被 NON_NULL 省略）。
 *
 * <p>证据：{@code @FlexibleBody}（required 默认 true）在 Content-Type 含 application/json 且
 * body 非法 JSON 时抛出 {@code JsonProcessingException} →
 * {@code GlobalExceptionHandler.handleNotReadable} → {@code ApiResult.fail(400, "请求体格式错误")}
 * （该 handler 不走 Dingo 包装）。
 */
@Schema(
		name = "PromotionsFrontSignInReminderSaveBody400Envelope",
		description = "提醒开关请求体格式错误（真实 HTTP 400，标准 ApiResult）")
public class PromotionsFrontSignInReminderSaveBody400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案，固定「请求体格式错误」", example = "请求体格式错误")
	public String msg;
}