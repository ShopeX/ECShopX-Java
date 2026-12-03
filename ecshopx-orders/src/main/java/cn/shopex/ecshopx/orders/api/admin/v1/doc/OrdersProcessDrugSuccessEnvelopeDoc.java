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
 * 仅 OpenAPI 文档；处方单处理成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * OrderController.processDrugOrders:1251）。data 恒 1 键 status（布尔，固定 true；同意/拒绝成功同形）。
 * 服务（AdminProcessDrugOrdersService.processDrugOrders:56-95，@Transactional）：
 * 同意 → UPDATE orders_normal_orders.ziti_status=APPROVE（receipt_type=ziti（缺省）时加 shop_id/receipt_type；
 * 0 行 → 422「订单号为{id}的订单不存在」）+ 条件 order_associations.shop_id + 条件 supplier_order 同写；
 * 拒绝 → 按 assoc.delivery_status 复用整单取消（PENDING，cancel_from=shop）或部分取消（非 PENDING）写链
 * （取消单/退款单/主单关单/库存优惠积分/发票/ERP dispatch/流程日志等，见各取消服务）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.process.drug")。
 */
@Schema(name = "OrdersProcessDrugSuccessEnvelope")
public class OrdersProcessDrugSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "处理结果（恒 1 键）")
	public OrdersProcessDrugDataDoc data;

	@Schema(name = "OrdersProcessDrugData")
	public static class OrdersProcessDrugDataDoc {

		@Schema(description = "固定布尔 true（同意/拒绝成功同形）", example = "true")
		public Boolean status;
	}
}