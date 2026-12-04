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
 * 仅 OpenAPI 文档；删除排班类型成功信封（标准 ApiResult，WorkShiftTypeDeleteService.deleteShiftType）。
 * data 恒 1 键 status（Boolean）：true=已处理；**false=有未来排班但类型查无（不报错）**；无未来排班且类型查无 → 422「排班类型删除失败」。
 * 分支（@Transactional）：存在 work_date≥now 的排班 → **物理删除这些未来排班 + 物理删除类型**；
 * 否则存在 work_date≤now 的排班 → 类型软删（status=invalid、updated=now）；无任何排班 → 物理删除类型。
 * 另写操作员日志（失败忽略）。@Activated(routeAlias="shift.type.delete")。
 */
@Schema(name = "WorkShiftTypeDeleteSuccessEnvelope")
public class WorkShiftTypeDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public WorkShiftTypeDeleteDataDoc data;

	@Schema(name = "WorkShiftTypeDeleteData")
	public static class WorkShiftTypeDeleteDataDoc {

		@Schema(description = "true=已删除/软删；false=有未来排班但类型查无", example = "true")
		public Boolean status;
	}
}
