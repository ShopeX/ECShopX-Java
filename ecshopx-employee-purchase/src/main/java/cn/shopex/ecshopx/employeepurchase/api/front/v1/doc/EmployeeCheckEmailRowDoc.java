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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；email 分支命中行（恒 6 键；total_count 恒 1）。
 */
@Schema(name = "EmployeeCheckEmailRow")
public class EmployeeCheckEmailRowDoc {

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "企业名", example = "示例企业")
	public String enterprise_name;

	@Schema(description = "企业编号", example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "企业认证方式", example = "email")
	public String auth_type;

	@Schema(description = "店铺 id（null → 0）", example = "1")
	public Integer distributor_id;

	@Schema(description = "操作员 id（null → 0）", example = "0")
	public Integer operator_id;
}
