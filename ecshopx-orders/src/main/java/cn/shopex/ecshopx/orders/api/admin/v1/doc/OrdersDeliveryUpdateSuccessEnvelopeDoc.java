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
 * 仅 OpenAPI 文档；发货信息修改成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.updateDelivery）。data 恒 17 键发货单视图
 * （AdminOrderUpdateDeliveryService.toOrdersDeliveryDataMap:308-328）：
 * **merchant 自配分支返回更新前发货单**（该分支只 UPDATE orders_normal_orders，不改发货单行）；
 * **courier 分支返回更新后重读行**（UPDATE orders_delivery corp/code/corp_name/updated）。
 * 字段类型证据：OrdersDelivery 域（orders_delivery）。
 * 副作用（@Transactional）：UPDATE orders_normal_orders（merchant：状态/费用/配送员/DONE 送达时间）或
 * orders_delivery（courier）；Redis 读 kuaidiTypeOpenConfig；流程日志 publish（merchant 按状态文案 / courier「订单发货」）；
 * @ShopLog 非 GET 操作员日志；无第三方 HTTP。
 * @Activated(routeAlias="order.delivery.update")。
 */
@Schema(name = "OrdersDeliveryUpdateSuccessEnvelope")
public class OrdersDeliveryUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发货单视图（恒 17 键；merchant 分支为更新前行，courier 分支为更新后行）")
	public OrdersDeliveryUpdateDataDoc data;

	/** 发货单 17 键。证据：toOrdersDeliveryDataMap:310-326；类型见 OrdersDelivery 域。 */
	@Schema(name = "OrdersDeliveryUpdateData")
	public static class OrdersDeliveryUpdateDataDoc {

		@Schema(description = "发货单主键", example = "1")
		public Long orders_delivery_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "供应商 ID", example = "0")
		public Integer supplier_id;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "快递公司编码（courier 分支为本次修改值）", example = "SF")
		public String delivery_corp;

		@Schema(description = "快递公司名称（courier 分支按开关查表，查无 → 其他）", example = "顺丰")
		public String delivery_corp_name;

		@Schema(description = "快递单号（courier 分支为本次修改值）", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "发货时间（Unix 秒）", example = "1700000000")
		public Integer delivery_time;

		@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
		public String delivery_corp_source;

		@Schema(description = "收货人手机号（可 null）", example = "13800000000")
		public String receiver_mobile;

		@Schema(description = "包裹类型：batch 整单 / sep 拆单（可 null）", example = "batch")
		public String package_type;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；courier 分支本次刷新；可 null）", example = "1700000000")
		public Integer updated;

		@Schema(description = "自配送员 ID（发货单行值；可 null）", example = "0")
		public Long self_delivery_operator_id;

		@Schema(description = "配送备注（发货单行值；可 null）", example = "已打包")
		public String delivery_remark;

		@Schema(description = "配送图片 JSON 字符串（发货单行值；可 null）", example = "[]")
		public String delivery_pics;
	}
}