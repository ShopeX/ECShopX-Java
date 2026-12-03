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
 * 仅 OpenAPI 文档；订单备注成功信封（**标准 ApiResult**，{@code ApiResult.ok(toAssociationDataMap(reloaded))}，
 * AdminOrderUpdateRemarksService:129）。data 恒 35 键订单关联视图（**复用 OrdersDeliveryData**，
 * OrderAssociationAssociationDataAssembler:36-80，更新后重读 assoc 行；**不含 remark/distributor_remark 键**——备注写入主单）。
 * 副作用：UPDATE orders_normal_orders.remark 或 distributor_remark（无 @Transactional，单条 UPDATE）+
 * 流程日志「订单备注」（operator_type=admin，**无 is_show 键**，提交后异步 Redis 队列）。
 * @Activated(routeAlias="order.remarks.update")。
 */
@Schema(name = "OrdersRemarksUpdateSuccessEnvelope")
public class OrdersRemarksUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单关联视图（恒 35 键；更新后重读 assoc 行，不含备注键）")
	public OrdersDeliverySuccessEnvelopeDoc.OrdersDeliveryDataDoc data;
}