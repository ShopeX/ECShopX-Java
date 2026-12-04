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


package cn.shopex.ecshopx.youshu.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；真实 HTTP 403（AdminAuth writeForbidden）：标准 ApiResult {code:403,msg}（NON_NULL，data 省略；空文案时「未登录」）。
 */
@Schema(name = "YoushuForbiddenPlainEnvelope")
public class YoushuForbiddenPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 403", example = "403")
	public Integer code;

	@Schema(description = "checkUserAuth 异常文案", example = "用户信息错误，checkUserAuth")
	public String msg;
}
