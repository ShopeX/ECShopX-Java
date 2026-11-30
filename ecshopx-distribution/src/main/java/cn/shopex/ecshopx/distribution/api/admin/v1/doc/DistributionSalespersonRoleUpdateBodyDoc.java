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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；修改门店角色请求体（{@code @FlexibleBody Map}，DistributorSalespersonRoleController:283-298）。
 * role_name 必填（normalizeRoleName trim 非空；空白 → BadRequestException「门店角色不能为空」/en「Store role cannot be empty」→ 200 嵌入 422）；
 * rule_ids 可选（normalizeRuleIdsToArrayNode：数组原样，否则空数组）。路径 salesmanRoleId 无效 → BadRequestException「参数错误」→ 200 嵌入 422。
 */
@Schema(name = "DistributionSalespersonRoleUpdateBody")
public class DistributionSalespersonRoleUpdateBodyDoc {

	@Schema(
			description = "角色名称（必填，trim 后非空；空白 → 422「门店角色不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "店长")
	public String role_name;

	@ArraySchema(
			schema = @Schema(description = "规则 ID（数字或非数字 token）"),
			arraySchema = @Schema(description = "规则 ID 数组（可选；非数组 → 空数组）"))
	public List<Object> rule_ids;
}