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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；HTTP 400 参数类型错误平铺信封，对应
 * {@code GlobalExceptionHandler.handleTypeMismatch}（MethodArgumentTypeMismatchException →
 * {@code ResponseEntity.badRequest().body(ApiResult.fail(400, "参数类型错误: " + name))}，
 * NON_NULL 序列化 data 省略；**不受 DingoResponse 注解影响**）。
 */
@Schema(name = "CompanysParamTypeMismatchEnvelope")
public class CompanysParamTypeMismatchEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数名回填）", example = "参数类型错误: pageSize")
	public String msg;
}