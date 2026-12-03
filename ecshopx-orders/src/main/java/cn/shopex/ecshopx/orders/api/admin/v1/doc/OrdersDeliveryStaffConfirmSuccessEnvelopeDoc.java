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
 * 仅 OpenAPI 文档；自配送员确认成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.confirmDeliveryStaff:3729-3731）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（AdminConfirmDeliveryStaffService.confirmDeliveryStaff:54-172，@Transactional）：
 * assoc 查无/非数字 → 422「订单不存在」；effectiveOrderType supplier_order/service/service_ 前缀/bargain/normal_bargain/
 * 非 normal 实体族 → 422「不支持该订单类型」；主单查无 → 422「订单号为{原入参}的订单不存在」；
 * receipt_type≠merchant → 422「普通快递和到店自提订单不能分配配送员」；order_status NOTPAY/CANCEL/DONE → 422「订单当前不可以分配配送员」；
 * 已分配配送员（重读双检）→ 422「订单已经分配配送员，不可重新分配」；
 * 配送费计算（AdminSelfDeliveryStaffFeeService.computeFeeFen:37-69）：账号查无 → 422「选择的配送员不存在，请确认」；
 * payment_method=order 固定 payment_fee 分 / amount 按 payment_fee*total_fee/10000 百分比 HALF_UP 取整分 /
 * 其他 → 422「配送员结算方式无效」；
 * UPDATE orders_normal_orders SET self_delivery_operator_id/self_delivery_fee/update_time
 * （非 DELIVERING 时加 self_delivery_status=RECEIVEORDER），非 1 行 → 422「订单不存在」；
 * 流程日志 publish（商家已接单，is_show=true，operator_type 空 → system）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.deliverystaff.confirm")。
 */
@Schema(name = "OrdersDeliveryStaffConfirmSuccessEnvelope")
public class OrdersDeliveryStaffConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分配配送员结果（恒 1 键）")
	public OrdersDeliveryStaffConfirmDataDoc data;

	@Schema(name = "OrdersDeliveryStaffConfirmData")
	public static class OrdersDeliveryStaffConfirmDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}