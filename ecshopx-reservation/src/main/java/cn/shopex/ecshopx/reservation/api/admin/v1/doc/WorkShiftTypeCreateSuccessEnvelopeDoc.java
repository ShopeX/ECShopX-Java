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
 * 仅 OpenAPI 文档；添加排班类型成功信封（标准 ApiResult，WorkShiftTypeCreateService.createShiftType）。
 * **data 恒 1 键 status，值为服务层 5 键 Map**（type_id/type_name/company_id/begin_time/end_time，下划线键）。
 * 副作用：INSERT work_shift_type（status=valid、created=updated=now；**无 @Transactional**；ID 未回填 → IllegalStateException 真实 500）
 * + 操作员日志（失败忽略）。@Activated(routeAlias="shift.type.create")。
 */
@Schema(name = "WorkShiftTypeCreateSuccessEnvelope")
public class WorkShiftTypeCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=服务层结果 Map）")
	public WorkShiftTypeCreateDataDoc data;

	@Schema(name = "WorkShiftTypeCreateData")
	public static class WorkShiftTypeCreateDataDoc {

		@Schema(description = "新增结果（恒 5 键，下划线命名）")
		public WorkShiftTypeCreateStatusDoc status;
	}

	@Schema(name = "WorkShiftTypeCreateStatus")
	public static class WorkShiftTypeCreateStatusDoc {

		@Schema(description = "新类型 ID（insert 回填）", example = "3")
		public Long type_id;

		@Schema(description = "类型名", example = "早班")
		public String type_name;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "上班时间（原样字符串）", example = "09:00")
		public String begin_time;

		@Schema(description = "下班时间（原样字符串）", example = "18:00")
		public String end_time;
	}
}
