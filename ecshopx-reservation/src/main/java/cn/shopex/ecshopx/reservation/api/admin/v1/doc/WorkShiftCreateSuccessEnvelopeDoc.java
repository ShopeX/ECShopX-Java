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
 * 仅 OpenAPI 文档；新增排班成功信封（标准 ApiResult，WorkShiftCreateService.createWorkShift）。
 * **data 恒 1 键 status，值为服务层 6 键 Map**（id/company_id/shop_id/resource_level_id/work_date/shift_type_id，下划线键）。
 * 副作用：INSERT work_shift（created=updated=now；**无 @Transactional**；ID 未回填 → IllegalStateException 真实 500）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="work.shift.create")。
 */
@Schema(name = "WorkShiftCreateSuccessEnvelope")
public class WorkShiftCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=服务层结果 Map）")
	public WorkShiftCreateDataDoc data;

	@Schema(name = "WorkShiftCreateData")
	public static class WorkShiftCreateDataDoc {

		@Schema(description = "新增结果（恒 6 键，下划线命名）")
		public WorkShiftCreateStatusDoc status;
	}

	@Schema(name = "WorkShiftCreateStatus")
	public static class WorkShiftCreateStatusDoc {

		@Schema(description = "新排班 ID（insert 回填）", example = "9")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "门店 ID", example = "5")
		public Long shop_id;

		@Schema(description = "资源位 ID", example = "3")
		public Long resource_level_id;

		@Schema(description = "排班日（当日 0 点 Unix 秒）", example = "1765296000")
		public Long work_date;

		@Schema(description = "班次类型 ID（-1=休息）", example = "2")
		public Long shift_type_id;
	}
}
