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
import java.util.List;

/**
 * 仅 OpenAPI 文档；权益核销详情成功信封（**标准 ApiResult**，{@code ApiResult.ok({logs:...})}，
 * RightsController.getRightsInfo:320-324）。data 恒 1 键 logs；logs 恒 2 键 total_count/list。
 * 证据：{@code RightsAdminGetRightsInfoService.getRightsInfo:42-62}——SELECT rights_operate_logs
 * WHERE rights_id 条件（**键缺失 → IS NULL**；纯数字串/Number → eq；非数字串 → 原串字符串匹配），
 * created DESC，**固定前 100 条**（无分页参数）；total_count 超 int 截断。
 * **无 company_id 过滤（跨公司可读，仅 JWT 鉴权）**。行恒 11 键（toRowMap:89-103，与权益延期返回同构）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="rights.info")。
 */
@Schema(name = "OrdersRightsInfoSuccessEnvelope")
public class OrdersRightsInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "核销详情（恒 1 键）")
	public OrdersRightsInfoDataDoc data;

	@Schema(name = "OrdersRightsInfoData")
	public static class OrdersRightsInfoDataDoc {

		@Schema(description = "操作日志包（恒 2 键）")
		public OrdersRightsInfoLogsDoc logs;
	}

	@Schema(name = "OrdersRightsInfoLogs")
	public static class OrdersRightsInfoLogsDoc {

		@Schema(description = "总条数（int；超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer total_count;

		@Schema(description = "操作日志行数组（created 降序，**固定前 100 条**；每行 11 键；无 → []）")
		public List<OrdersRightsInfoRowDoc> list;
	}

	/** 操作日志行。证据：toRowMap:89-103 + RightsOperateLogs 域（与 rights/delay 返回同构）。 */
	@Schema(name = "OrdersRightsInfoRow")
	public static class OrdersRightsInfoRowDoc {

		@Schema(description = "日志自增 ID", example = "1")
		public Long id;

		@Schema(description = "权益 ID（可 null）", example = "1")
		public Long rights_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "操作备注（可 null）", example = "客户申请延期")
		public String remark;

		@Schema(description = "操作员 ID（可 null）", example = "1")
		public Long operator_id;

		@Schema(description = "操作员名（可 null）", example = "null")
		public String operator;

		@Schema(description = "原结束时间（Unix 秒；可 null）", example = "1700000000")
		public Integer original_date;

		@Schema(description = "延期后结束时间（Unix 秒；可 null）", example = "1735660800")
		public Integer delay_date;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "null")
		public Integer updated;
	}
}