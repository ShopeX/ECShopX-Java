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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；登录参数校验失败信封（**真实 HTTP 422**，标准 ApiResult，无 data 键）。
 * 证据：{@code @Valid OperatorLoginRequest}（username/password @NotBlank）经
 * {@code FlexibleBodyMethodArgumentResolver.validate} 抛 MethodArgumentNotValidException →
 * {@code GlobalExceptionHandler.handleValidation}：HTTP 422 + {code:422, msg:"字段: 校验消息"（多字段 "; " 连接）}。
 * 文案随校验 locale（如 zh 环境「不能为空」）。
 */
@Schema(
		name = "EspierOperatorLoginValidationFailEnvelope",
		description = "参数校验失败（真实 HTTP 422，标准 ApiResult，无 data）")
public class EspierOperatorLoginValidationFailEnvelopeDoc {

	@Schema(description = "固定 422（与真实 HTTP 状态一致）", example = "422")
	public Integer code;

	@Schema(
			description = "校验消息（\"字段: 消息\"，多字段以 \"; \" 连接；文案随校验 locale）",
			example = "username: 不能为空; password: 不能为空")
	public String msg;
}