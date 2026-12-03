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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一物一码 admin ForbiddenException 信封（**HTTP 仍 200**）：@DingoResponse 注解存在（类级或方法级）→
 * {@code GlobalExceptionHandler.handleForbidden} 走 dingoStyleError(msg, 403)，写出
 * {@code {"data":{message,status_code:403}}}（无 code 键；与 resource 风格无关）。
 * 来源（批次列表 gate）：company_id≤0「未激活」；公司查无/禁用「未激活或者被禁止登入」；distributor 无店铺「权限信息有误」；
 * 店铺越权「您没有权限管理此店铺」；路由权限「您没有此操作的权限」；staff 无角色「帐号没有绑定角色，请联系管理员添加」。
 * AdminAuth 拦截器 writeForbidden 的真实 HTTP 403 标准 ApiResult 不走本形态。
 */
@Schema(name = "OneCodeForbiddenDingoEnvelope")
public class OneCodeForbiddenDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public OneCodeForbiddenDingoDataDoc data;

	@Schema(name = "OneCodeForbiddenDingoData")
	public static class OneCodeForbiddenDingoDataDoc {

		@Schema(
				description = "错误文案：未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加",
				example = "未激活")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}