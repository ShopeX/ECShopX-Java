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
 * 仅 OpenAPI 文档；打包确认成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.confirmDeliveryPackag:3552-3554）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（AdminConfirmDeliveryPackagService.confirmDeliveryPackag:51-135，@Transactional）：
 * assoc 查无/非数字 → 422「订单不存在」；effectiveOrderType（order_type/order_class 小写组合）
 * supplier_order/service/service_ 前缀/bargain/normal_bargain/非 normal 实体族 → 422「不支持该订单类型」；
 * 主单查无 → 422「订单号为{原入参}的订单不存在」；self_delivery_status DELIVERING/DONE → 422「当前状态不可以确认打包」；
 * UPDATE orders_normal_orders SET self_delivery_status=PACKAGED/update_time，非 1 行 → 422「订单不存在」；
 * 流程日志 publish（商家已打包，is_show=true，operator_type 空 → system）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.deliverypackag.confirm")。
 */
@Schema(name = "OrdersDeliveryPackagConfirmSuccessEnvelope")
public class OrdersDeliveryPackagConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "打包确认结果（恒 1 键）")
	public OrdersDeliveryPackagConfirmDataDoc data;

	@Schema(name = "OrdersDeliveryPackagConfirmData")
	public static class OrdersDeliveryPackagConfirmDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}