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


package cn.shopex.ecshopx.tdkset.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；ForbiddenException 经类级 DINGO → **HTTP 200** {"data":{message,status_code:403}}（无 code 键）。
 * 来源：company_id 缺失/≤0（未激活）/ 公司不存在或禁用（未激活或者被禁止登入）/ 菜单权限（您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）。
 */
@Schema(name = "TdksetForbiddenDingoEnvelope")
public class TdksetForbiddenDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public TdksetForbiddenDingoDataDoc data;

	@Schema(name = "TdksetForbiddenDingoData")
	public static class TdksetForbiddenDingoDataDoc {

		@Schema(description = "错误文案：未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加",
				example = "您没有此操作的权限")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（**HTTP 仍为 200**）", example = "403")
		public Integer status_code;
	}
}
