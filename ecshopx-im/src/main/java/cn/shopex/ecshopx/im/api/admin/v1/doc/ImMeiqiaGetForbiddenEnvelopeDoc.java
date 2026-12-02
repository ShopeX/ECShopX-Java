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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取 im 配置公司未激活包装信封（**HTTP 仍 200**）。
 * 证据：{@code ImController.requireCompanyId}——JWT company_id null 或 ≤0 → ForbiddenException「未激活」；
 * **ecshopx-im 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler.handleForbidden} 检测到类级 @DingoResponse 存在
 * → dingoStyleError(message, 403) → HTTP 200 {"data":{"message":"未激活","status_code":403}}（无 code 键）。
 */
@Schema(
		name = "ImMeiqiaGetForbiddenEnvelope",
		description = "公司未激活包装信封（HTTP 200，data.status_code=403；ForbiddenException + 类级 Dingo 存在）")
public class ImMeiqiaGetForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public ImMeiqiaGetForbiddenDataDoc data;

	@Schema(name = "ImMeiqiaGetForbiddenData")
	public static class ImMeiqiaGetForbiddenDataDoc {

		@Schema(description = "错误文案：未激活", example = "未激活")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}