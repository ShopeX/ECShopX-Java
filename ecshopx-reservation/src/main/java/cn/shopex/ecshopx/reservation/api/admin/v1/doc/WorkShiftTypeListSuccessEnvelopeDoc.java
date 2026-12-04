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
 * 仅 OpenAPI 文档；排班类型列表成功信封（标准 ApiResult，WorkShiftTypeListService.listValidShiftTypes）。
 * data 恒 2 键：list（**首行固定「休息」4 键合成行** + DB valid 行 8 键，**固定前 10 条** type_id DESC）
 * + total_count（**=list.size()（含休息行，页内计数 ≤11），非全量 COUNT**）。只读。@Activated(routeAlias="shift.type.getlist")。
 */
@Schema(name = "WorkShiftTypeListSuccessEnvelope")
public class WorkShiftTypeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public WorkShiftTypeListDataDoc data;

	@Schema(name = "WorkShiftTypeListData")
	public static class WorkShiftTypeListDataDoc {

		@Schema(description = "行数组（首行休息 4 键 + DB 行 8 键，≤11 行）")
		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema = @Schema(oneOf = {WorkShiftTypeListRestRowDoc.class, WorkShiftTypeListDbRowDoc.class}))
		public java.util.List<Object> list;

		@Schema(description = "**=list.size()（含休息行）**，非全量 COUNT", example = "3")
		public Integer total_count;
	}
}
