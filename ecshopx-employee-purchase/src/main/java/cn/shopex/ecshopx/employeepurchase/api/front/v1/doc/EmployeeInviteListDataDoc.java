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
 * 仅 OpenAPI 文档；邀请列表 data（恒 2 键 total_count Long/list）。查询固定 company+enterprise+employee_user_id（JWT）+activity，created DESC；**pageSize≤0 → 不分页全量**。
 */
@Schema(name = "EmployeeInviteListData")
public class EmployeeInviteListDataDoc {

	@Schema(description = "总条数", example = "1")
	public Long total_count;

	@Schema(description = "亲友行数组（11 或 16 键）")
	@ArraySchema(schema = @Schema(implementation = EmployeeInviteListRowDoc.class))
	public List<Object> list;
}
