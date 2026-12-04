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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺导购员权限请求体（@FlexibleBody(required=false) Map；query/form 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。仅读取 role 键。
 */
@Schema(name = "SalespersonRoleUpdateBody")
public class SalespersonRoleUpdateBodyDoc {

	@Schema(description = "权限值（可选；**缺省/null → 字符串 0（清空权限）**；否则 String.valueOf **原样落库不校验**（任意字符串均可）；"
			+ "业务取值见权限集合端点 1..4）", example = "1")
	public Object role;
}
