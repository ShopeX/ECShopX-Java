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
 * 仅 OpenAPI 文档；编辑排班类型请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。**仅可改名**（beginTime/endTime 不接受修改）。
 */
@Schema(name = "WorkShiftTypeUpdateBody")
public class WorkShiftTypeUpdateBodyDoc {

	@Schema(description = "类型 ID（**必填非空**；缺失 → 批内「类型ID必填」；非数字 → 422「类型ID格式错误」；id+company 查无 → 422「排班类型不存在」）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object typeId;

	@Schema(description = "类型名称（**必填非空**（trim 落库）；缺失 → 批内「类型名称必填」；无长度上限）",
			example = "晚班", requiredMode = Schema.RequiredMode.REQUIRED)
	public String typeName;
}
