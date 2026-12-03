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
 * 仅 OpenAPI 文档；订单物流日志成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * DeliveryController.processLogList）。data 恒 2 键（AdminDeliveryProcessLogListService.processLogList:122-125）：
 * delivery_list = AdminDeliveryListsService.lists 行数组（行恒 17 键 + 条件键 supplier_name，
 * 复用 OrdersDeliveryListsRow；supplier 会话按 supplier_id 过滤）；
 * logs = OrderDeliveryTimelineService.buildDeliveryLog:54-125 时间线数组（**按 time 升序**），节点恒 5 键
 * time/msg/level/delivery_remark/pics（node:189-197）：
 * 恒「买家已下单」（create_time，level 0）；trade time_expire 有效且 time_start 可解析 >0 → 「买家已付款」；
 * receipt_type=dada → accept_time>0「商家已接单」+ remarks=同城配送 日志（detail 解密，level 1）；
 * merchant → is_show=true 日志（remarks 解密，level 1，delivery_remark/pics 取日志值）；
 * 其余 → remarks=订单发货 日志（detail 含「信息修改」→「物流信息修改」否则「商家已发货」，level 0）；
 * end_time>0 → 「收货人确认签收」（dada 且 dada_status=10 → 「未妥投」）。
 * pics 为存储 JSON 解码数组（decodePics:166-176，空白/解码失败 → []，元素运行时决定，通常图片 URL 字符串）。
 * **只读**：SELECT orders_delivery/supplier/normal_orders/trade/normal_orders_rel_dada/order_process_log + 敏感字段解密；
 * 无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * 业务失败仅 ResourceException「订单不存在」（order_id 缺失/空白/非数字/查无）→ HTTP 200 嵌入 422。
 * @Activated(routeAlias="delivery.process.list")。
 */
@Schema(name = "OrdersDeliveryProcessListSuccessEnvelope")
public class OrdersDeliveryProcessListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "物流日志结果（恒 2 键）")
	public OrdersDeliveryProcessListDataDoc data;

	@Schema(name = "OrdersDeliveryProcessListData")
	public static class OrdersDeliveryProcessListDataDoc {

		@Schema(description = "发货单行数组（行恒 17 键 + 条件键 supplier_name，见 OrdersDeliveryListsRow；无匹配 → []）")
		public List<OrdersDeliveryListsSuccessEnvelopeDoc.OrdersDeliveryListsRowDoc> delivery_list;

		@Schema(description = "物流时间线数组（节点恒 5 键；按 time 升序；至少含「买家已下单」节点）")
		public List<OrdersDeliveryProcessLogNodeDoc> logs;
	}

	/** 时间线节点。证据：node:189-197 + merchant 分支覆写 :96-97。 */
	@Schema(name = "OrdersDeliveryProcessLogNode")
	public static class OrdersDeliveryProcessLogNodeDoc {

		@Schema(description = "节点时间（Unix 秒；日志 create_time null 按 0）", example = "1700000000")
		public Integer time;

		@Schema(description = "节点文案：买家已下单 / 买家已付款 / 商家已接单 / 商家已发货 / 物流信息修改 / 收货人确认签收 / 未妥投 / 同城配送・自配送日志解密文案", example = "买家已下单")
		public String msg;

		@Schema(description = "节点级别：0 主流程 / 1 配送日志（dada 同城配送、merchant 自配送）", example = "0")
		public Integer level;

		@Schema(description = "配送备注（缺省空串；merchant 分支取日志 delivery_remark，null → 空串）", example = "")
		public String delivery_remark;

		@Schema(
				description = "配送图片数组（缺省 []；merchant 分支取日志 pics JSON 解码，空白/解码失败 → []；元素运行时决定，通常图片 URL 字符串）",
				example = "[]")
		public List<Object> pics;
	}
}