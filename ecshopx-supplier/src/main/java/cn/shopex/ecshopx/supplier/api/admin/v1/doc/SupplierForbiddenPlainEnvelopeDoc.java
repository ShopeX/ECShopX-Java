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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；403 双来源：AdminAuth 拦截器 checkUserAuth 失败 → HTTP 403 标准 ApiResult {code:403,msg}（空文案「未登录」）；
 * 控制器/服务 ForbiddenException（类级 DINGO）→ HTTP 200 {"data":{message,status_code:403}}（本批端点不涉及）。
 */
@Schema(name = "SupplierForbiddenPlainEnvelope")
public class SupplierForbiddenPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 403", example = "403")
	public Integer code;

	@Schema(description = "错误文案（checkUserAuth 异常文案；空时「未登录」）", example = "用户信息错误，checkUserAuth")
	public String msg;
}
