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
 * 仅 OpenAPI 文档；自配送取消成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.cancelDeliveryStaff:3652-3654）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（AdminCancelDeliveryStaffService.cancelDeliveryStaff:52-143，@Transactional）：
 * assoc 查无/非数字 → 422「订单不存在」；effectiveOrderType（order_type/order_class 小写组合）
 * supplier_order/service/service_ 前缀/bargain/normal_bargain/非 normal 实体族 → 422「不支持该订单类型」；
 * 主单查无 → 422「订单号为{原入参}的订单不存在」；self_delivery_status CONFIRMING/DONE → 422「当前状态不可以取消配送」；
 * UPDATE orders_normal_orders SET self_delivery_operator_id=0/self_delivery_fee=0/
 * self_delivery_status（RECEIVEORDER → CONFIRMING，其余保持原值）/update_time，非 1 行 → 422「订单不存在」；
 * 流程日志 publish（配送取消，is_show=true，operator_type 空 → system）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.deliverystaff.cancel")。
 */
@Schema(name = "OrdersCancelDeliveryStaffSuccessEnvelope")
public class OrdersCancelDeliveryStaffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消结果（恒 1 键）")
	public OrdersCancelDeliveryStaffDataDoc data;

	@Schema(name = "OrdersCancelDeliveryStaffData")
	public static class OrdersCancelDeliveryStaffDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}