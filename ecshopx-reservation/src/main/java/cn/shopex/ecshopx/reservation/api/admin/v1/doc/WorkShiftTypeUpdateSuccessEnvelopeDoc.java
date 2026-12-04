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
 * 仅 OpenAPI 文档；编辑排班类型成功信封（标准 ApiResult，WorkShiftTypeUpdateService.updateShiftTypeName）。
 * **data 恒 1 键 status，值为服务层 5 键 Map**（type_id/type_name/company_id/begin_time/end_time，下划线键）。
 * 副作用（类级 @Transactional）：UPDATE type_name/updated=now（updateById 全列）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="shift.type.update")。
 */
@Schema(name = "WorkShiftTypeUpdateSuccessEnvelope")
public class WorkShiftTypeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=服务层结果 Map）")
	public WorkShiftTypeUpdateDataDoc data;

	@Schema(name = "WorkShiftTypeUpdateData")
	public static class WorkShiftTypeUpdateDataDoc {

		@Schema(description = "更新结果（恒 5 键，下划线命名）")
		public WorkShiftTypeUpdateStatusDoc status;
	}

	@Schema(name = "WorkShiftTypeUpdateStatus")
	public static class WorkShiftTypeUpdateStatusDoc {

		@Schema(description = "类型 ID", example = "2")
		public Long type_id;

		@Schema(description = "新类型名", example = "晚班")
		public String type_name;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "上班时间（HH:mm，不变）", example = "09:00")
		public String begin_time;

		@Schema(description = "下班时间（HH:mm，不变）", example = "18:00")
		public String end_time;
	}
}
