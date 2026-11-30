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

package cn.shopex.ecshopx.ali.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；403 失败 Dingo 信封（HTTP 200），对应
 * {@code GlobalExceptionHandler.handleForbidden}（类注解存在 → dingoStyleError(msg, 403)：
 * HTTP 200 + data.status_code=403）。来源：未激活/公司禁用、菜单权限不足等 ForbiddenException。
 * 拦截器自身的 writeForbidden 则为 HTTP 403 ApiResult 形态（见 AliMiniAppForbiddenPlainEnvelope）。
 */
@Schema(name = "AliMiniAppForbiddenDingoEnvelope")
public class AliMiniAppForbiddenDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public AliMiniAppForbiddenDingoDataDoc data;

	@Schema(name = "AliMiniAppForbiddenDingoData")
	public static class AliMiniAppForbiddenDingoDataDoc {

		@Schema(
				description = "错误文案：「未激活」/「未激活或者被禁止登入」/「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」",
				example = "您没有此操作的权限")
		public String message;

		@Schema(description = "业务状态码（HTTP 仍为 200），固定 403", example = "403")
		public Integer status_code;
	}
}