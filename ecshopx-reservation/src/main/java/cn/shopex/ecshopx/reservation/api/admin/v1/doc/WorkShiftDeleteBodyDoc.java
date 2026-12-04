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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除排班请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。仅读取 id 键。
 */
@Schema(name = "WorkShiftDeleteBody")
public class WorkShiftDeleteBodyDoc {

	@Schema(description = "排班 ID（**键必填**（缺失 → 422「缺少必填字段: id」）；**值空白/非数字 → 按 id IS NULL 查询（主键非空恒查无 → status=false）**；"
			+ "查无 → status=false；命中且 work_date≤now/null → 422「历史排班不可删除」）",
			example = "8", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object id;
}
