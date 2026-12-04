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
 * 仅 OpenAPI 文档；添加排班类型请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。仅非空批校验——**时间无格式/先后校验，原样字符串落库**。
 */
@Schema(name = "WorkShiftTypeCreateBody")
public class WorkShiftTypeCreateBodyDoc {

	@Schema(description = "类型名称（**必填非空**（trim 落库）；缺失 → 批内「类型名称必填」；无长度/重名校验）",
			example = "早班", requiredMode = Schema.RequiredMode.REQUIRED)
	public String typeName;

	@Schema(description = "上班时间（**必填非空**（trim）；缺失 → 批内「开始时间必填」；**无 HH:mm 格式校验，原样落库**）",
			example = "09:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public String beginTime;

	@Schema(description = "下班时间（**必填非空**（trim）；缺失 → 批内「结束时间必填」；无格式/先后校验）",
			example = "18:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public String endTime;
}
