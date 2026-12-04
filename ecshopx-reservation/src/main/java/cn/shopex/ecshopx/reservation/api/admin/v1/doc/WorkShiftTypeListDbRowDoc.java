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
 * 仅 OpenAPI 文档；排班类型 DB 行（toListRowMap，恒 8 键，驼峰；status 查询限定 valid；type_id DESC）。
 */
@Schema(name = "WorkShiftTypeListDbRow")
public class WorkShiftTypeListDbRowDoc {

	@Schema(description = "类型 ID", example = "2")
	public Long typeId;

	@Schema(description = "公司 ID", example = "1")
	public Long companyId;

	@Schema(description = "类型名", example = "早班")
	public String typeName;

	@Schema(description = "上班时间（HH:mm）", example = "09:00")
	public String beginTime;

	@Schema(description = "下班时间（HH:mm）", example = "18:00")
	public String endTime;

	@Schema(description = "状态（查询限定 valid）", example = "valid")
	public String status;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
