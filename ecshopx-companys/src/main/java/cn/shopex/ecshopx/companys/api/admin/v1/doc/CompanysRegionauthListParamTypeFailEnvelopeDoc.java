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
 * 仅 OpenAPI 文档；地区权限列表 HTTP 400 参数类型错误信封：
 * page/pageSize 声明为 Integer，非数值 query 触发 Spring MethodArgumentTypeMismatchException，
 * {@code GlobalExceptionHandler.handleTypeMismatch} → 真实 HTTP 400
 * {@code ApiResult.fail(400, "参数类型错误: " + 参数名)}（NON_NULL，data 省略）。
 */
@Schema(name = "CompanysRegionauthListParamTypeFailEnvelope")
public class CompanysRegionauthListParamTypeFailEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数类型错误: page / 参数类型错误: pageSize）", example = "参数类型错误: page")
	public String msg;
}