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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；员工校验 data（恒 2 键 total_count/list）。**list 行二态**：email 分支 6 键企业行（total_count=1）/ 非 email 分支 19 键员工行。无命中直接 422（不会出现空 list）。
 */
@Schema(name = "EmployeeCheckData")
public class EmployeeCheckDataDoc {

	@Schema(description = "命中数（email 恒 1；员工分支为 count）", example = "1")
	public Long total_count;

	@Schema(description = "行数组（email 6 键 / 员工 19 键）")
	@ArraySchema(schema = @Schema(oneOf = {EmployeeCheckEmailRowDoc.class, EmployeeCheckStaffRowDoc.class}))
	public List<Object> list;
}
