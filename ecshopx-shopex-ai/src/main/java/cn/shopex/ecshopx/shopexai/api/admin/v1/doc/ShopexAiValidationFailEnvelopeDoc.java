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


package cn.shopex.ecshopx.shopexai.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；@Valid 校验失败（MethodArgumentNotValidException）→ **真实 HTTP 422** 标准 ApiResult {code:422,msg}。
 * msg 为「{field}: {defaultMessage}」多字段分号拼接（字段名为 camelCase DTO 属性名）。
 */
@Schema(name = "ShopexAiValidationFailEnvelope")
public class ShopexAiValidationFailEnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "校验错误拼接文案", example = "memberId: 不能为null")
	public String msg;
}
