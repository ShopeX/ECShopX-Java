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
 * 仅 OpenAPI 文档；删除排班成功信封（标准 ApiResult，WorkShiftDeleteService.deleteWorkShift）。
 * data 恒 1 键 status（Boolean）：true=已物理删除（affected==1）；false=查无（含 id 空白/非数字转 IS NULL）。
 * 守卫：work_date null 或 ≤now → 422「历史排班不可删除」（仅未来排班可删）。
 * 副作用（@Transactional）：DELETE work_shift 单行 + 操作员日志（失败忽略）。@Activated(routeAlias="work.shift.delete")。
 */
@Schema(name = "WorkShiftDeleteSuccessEnvelope")
public class WorkShiftDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public WorkShiftDeleteDataDoc data;

	@Schema(name = "WorkShiftDeleteData")
	public static class WorkShiftDeleteDataDoc {

		@Schema(description = "true=已删除；false=查无（不报错）", example = "true")
		public Boolean status;
	}
}
