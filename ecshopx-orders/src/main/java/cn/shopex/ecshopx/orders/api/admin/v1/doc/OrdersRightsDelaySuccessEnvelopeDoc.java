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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；权益延期成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，RightsController.delayRights:377）。
 * data 恒 11 键 = 新插入 rights_operate_logs 行回显（RightsAdminDelayRightsService.delayRights:94-106）。
 * 副作用（@Transactional）：UPDATE rights SET end_time=延期秒/status=valid/updated（公司匹配 0 行 → 422「权益不存在」，
 * ≠1 行 → 422「更新权益结束日期失败」）+ INSERT rights_operate_logs（original_date=原 end_time，operator 恒 null）。
 * @Activated(routeAlias="rights.delay")。
 */
@Schema(name = "OrdersRightsDelaySuccessEnvelope")
public class OrdersRightsDelaySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "延期操作日志行（恒 11 键）")
	public OrdersRightsDelayDataDoc data;

	@Schema(name = "OrdersRightsDelayData")
	public static class OrdersRightsDelayDataDoc {

		@Schema(description = "操作日志自增 ID", example = "1")
		public Long id;

		@Schema(description = "权益 ID", example = "1")
		public Long rights_id;

		@Schema(description = "权益归属用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "操作备注（入参 remark）", example = "客户申请延期")
		public String remark;

		@Schema(description = "操作员 ID（JWT 宽松读；缺失/非法 → null）", example = "1")
		public Long operator_id;

		@Schema(description = "操作员名（**恒 null**）", example = "null")
		public String operator;

		@Schema(description = "原结束时间（Unix 秒；延期前 end_time）", example = "1700000000")
		public Integer original_date;

		@Schema(description = "延期后结束时间（Unix 秒；解析失败 → 0）", example = "1735660800")
		public Integer delay_date;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（**恒 null**，新插入行）", example = "null")
		public Integer updated;
	}
}