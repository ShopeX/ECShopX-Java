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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；签到记录列表参数类型错误信封（**真实 HTTP 400**）：
 * user_id/page/pageSize 为强类型 Long/Integer，非数字 → MethodArgumentTypeMismatchException →
 * GlobalExceptionHandler.handleTypeMismatch → {"code":400,"msg":"参数类型错误: {name}"}（NON_NULL data 省略）。
 */
@Schema(name = "PromotionsCheckInListParamTypeFailEnvelope")
public class PromotionsCheckInListParamTypeFailEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数名回填）：参数类型错误: user_id / page / pageSize", example = "参数类型错误: user_id")
	public String msg;
}
