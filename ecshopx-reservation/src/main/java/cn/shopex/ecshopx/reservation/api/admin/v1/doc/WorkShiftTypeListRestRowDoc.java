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
 * 仅 OpenAPI 文档；固定「休息」合成行（**恒列首**，恒 4 键；键序 typeName/beginTime/endTime/typeId；**typeId 为字符串 "-1"**，无 companyId/status/created/updated）。
 */
@Schema(name = "WorkShiftTypeListRestRow")
public class WorkShiftTypeListRestRowDoc {

	@Schema(description = "固定 休息", example = "休息")
	public String typeName;

	@Schema(description = "固定 00:00", example = "00:00")
	public String beginTime;

	@Schema(description = "固定 23:59", example = "23:59")
	public String endTime;

	@Schema(description = "固定 **字符串 -1**", example = "-1")
	public String typeId;
}
