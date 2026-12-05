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
 * 仅 OpenAPI 文档；活动列表 data（恒 2 键 total_count/list）。**enterprise_id≤0 → {total_count:\"0\"（字符串！）,list:[]}**；正常 total_count Long。status 过滤（逗号多值，白名单六态，非法 → 422 status 参数不合法）→ 全量取回内存过滤再分页（total=过滤后数）。
 */
@Schema(name = "EmployeeActivityListData")
public class EmployeeActivityListDataDoc {

	@Schema(description = "总条数（正常 Long；enterprise_id≤0 时字符串 0）", example = "1")
	public Object total_count;

	@Schema(description = "活动行数组（35 键 + 条件 fee）")
	@ArraySchema(schema = @Schema(implementation = EmployeeActivityListRowDoc.class))
	public List<Object> list;
}
