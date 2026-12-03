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
 * 仅 OpenAPI 文档；发票日志列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceController.getInvoiceLogList:461-466）。data 恒 2 键 {list,total_count}
 * （OrderInvoiceLogListService.getInvoiceLogList:48-105）：
 * invoice_id 缺失/空白/非数字/发票查无（id+company_id）→ **空载荷 {list:[],total_count:0}**（emptyPayload:127-132，不报错）；
 * 命中 → total_count=selectCount（该发票日志全局总数），list 元素恒 8 键（toRowMap:107-118，
 * 类型证据 OrderInvoiceLog 域 orders_invoice_log；operator_content JSON 文本，null/空白 → null），ORDER BY id DESC。
 * 副作用：无（只读 SELECT；GET 不触发 @ShopLog；无异步/第三方）。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceLogListSuccessEnvelope")
public class OrdersInvoiceLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public OrdersInvoiceLogListDataDoc data;

	@Schema(name = "OrdersInvoiceLogListData")
	public static class OrdersInvoiceLogListDataDoc {

		@Schema(description = "当前页日志行（每行恒 8 键；invoice_id 无效/发票查无/空页为 []）")
		public List<OrdersInvoiceLogListRowDoc> list;

		@Schema(description = "该发票日志全局总数（selectCount；invoice_id 无效/发票查无 → 0）", example = "1")
		public Long total_count;
	}

	/** 日志行 8 键。证据：toRowMap:107-118；类型见 OrderInvoiceLog 域。 */
	@Schema(name = "OrdersInvoiceLogListRow")
	public static class OrdersInvoiceLogListRowDoc {

		@Schema(description = "日志自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "关联发票 ID（数字）", example = "1")
		public Long invoice_id;

		@Schema(description = "操作类型", example = "user")
		public String operator_type;

		@Schema(description = "用户 ID（数字；可 null）", nullable = true, example = "1")
		public Long user_id;

		@Schema(description = "操作人 ID（数字；可 null）", nullable = true, example = "1")
		public Long operator_id;

		@Schema(description = "操作内容（JSON 文本原样透传；null/空白 → null）", nullable = true)
		public String operator_content;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer update_time;
	}
}