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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；403 拦截器失败信封，对应运行时 {@code ApiResult.fail(403, msg)}
 * （{@code AdminAuthInterceptor.writeForbidden}：激活/权限校验失败，NON_NULL 序列化，data 省略）。
 * 业务层 ForbiddenException 在导出方法（有 Dingo 注解）走 HTTP 200 + 403；
 * 在无注解的列表方法走 HTTP 403 plain（本形态，msg 为业务文案）。
 */
@Schema(name = "ChinaumsForbiddenPlainEnvelope")
public class ChinaumsForbiddenPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 403", example = "403")
	public Integer code;

	@Schema(
			description = "错误文案（如「您没有操作权限【division.detail.exportdata】」「未激活或者被禁止登入」）",
			example = "您没有操作权限【division.detail.exportdata】")
	public String msg;
}