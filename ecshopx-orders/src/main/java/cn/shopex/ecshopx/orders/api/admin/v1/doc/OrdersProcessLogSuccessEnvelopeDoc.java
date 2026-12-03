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
 * 仅 OpenAPI 文档；订单操作详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(rows)}，
 * OrderController.getOrderProcessLog:442）。data 为行数组（create_time DESC, id DESC；无记录 → []）。
 * 证据：{@code AdminOrderProcessLogListService.getOrderProcessLog:54-122}——SELECT orders_process_log
 * WHERE order_id=trim 后 path 原串（字符串匹配 bigint 列）+ company_id；operator_type=supplier 会话仅
 * supplier_id ∈ {0, JWT operator_id}；行恒 15 键；operator_name 解密存储值，admin 且 operator_id>0 时覆写为操作员 mobile；
 * DataPass 遮罩（x-datapass-block 真值）时 CN 手机号脱敏；pics 存储 JSON 解码（null/空/失败 → null）。
 * 副作用：无（只读 + 操作员信息 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="order.process.log.get")。
 */
@Schema(name = "OrdersProcessLogSuccessEnvelope")
public class OrdersProcessLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作记录行数组（create_time/id 降序；每行 15 键；无记录 []）")
	public List<OrdersProcessLogRowDoc> data;

	/** 操作记录行。证据：getOrderProcessLog:77-119 + OrderProcessLog 域。 */
	@Schema(name = "OrdersProcessLogRow")
	public static class OrdersProcessLogRowDoc {

		@Schema(description = "记录 ID", example = "1")
		public Long id;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "供应商 ID（缺省 0=平台记录）", example = "0")
		public Integer supplier_id;

		@Schema(description = "操作类型：user 用户 / salesperson 导购 / admin 管理员 / system 系统（supplier 等写入值透传）", example = "admin")
		public String operator_type;

		@Schema(description = "操作员 ID（可 null，缺省 0）", example = "1")
		public Long operator_id;

		@Schema(description = "操作员名（存储值解密；admin 且 operator_id>0 → 操作员 mobile 覆写；DataPass 遮罩时 CN 手机号脱敏 138****0000；可 null）", example = "13800000000")
		public String operator_name;

		@Schema(description = "操作备注（如 线下转账审核通过/订单改价/交易支付成功）", example = "订单改价")
		public String remarks;

		@Schema(description = "操作详情文案", example = "订单号：202311010001，手动改价")
		public String detail;

		@Schema(description = "提交参数（**存储 JSON 字符串原样透传**，键名运行时决定；证实键见流程日志发布方〔如改价 check_status/offline_payment_id/order_id/pay_fee 等〕；可 null）", example = "{\"order_id\":202311010001,\"down_type\":\"total\",\"total_fee\":9900}")
		public String params;

		@Schema(description = "C 端是否可见（可 null，缺省 false）", example = "true")
		public Boolean is_show;

		@Schema(description = "图片记录（存储 JSON 解码为任意 JSON；null/空串/解码失败 → null）", example = "[\"https://cdn.example.com/pic.jpg\"]")
		public Object pics;

		@Schema(description = "发货备注（可 null）", example = "")
		public String delivery_remark;

		@Schema(description = "操作时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer update_time;
	}
}