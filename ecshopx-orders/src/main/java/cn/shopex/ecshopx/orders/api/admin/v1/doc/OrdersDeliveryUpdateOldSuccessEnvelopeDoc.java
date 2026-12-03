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
 * 仅 OpenAPI 文档；发货信息修改旧成功信封（**标准 ApiResult**，
 * {@code ApiResult.ok(toAssociationDataMap(reloaded))}，AdminOrderUpdateDeliveryOldService:290）。
 * data 恒 35 键订单关联视图（**复用 OrdersDeliveryData**，OrderAssociationAssociationDataAssembler:36-80，更新后重读行；
 * 本端点非 normal 实体族直接 422「当前订单类型不支持发货」，成功必有 data，无省略形态）。
 * delivery_corp/delivery_code 为本次写入值（sep 分支取顶层键，可 null/""）；sep 有未覆盖子订单时 delivery_status=PARTAIL；
 * update_time 本次刷新。
 * 副作用（@Transactional）：UPDATE orders_normal_orders_items（batch 全部子行 / sep 逐元素）+ orders_normal_orders +
 * order_associations（=1 行校验）；流程日志 publish（remarks 订单发货）；提交后异步 normalOrderDeliveryDispatchPublisher
 * （{order_id,company_id}）；无 @ShopLog；无第三方 HTTP。
 * 业务失败均无嵌入码 ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * @Activated(routeAlias="order.delivery.update"，与新版发货信息修改共用)。
 */
@Schema(name = "OrdersDeliveryUpdateOldSuccessEnvelope")
public class OrdersDeliveryUpdateOldSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单关联视图（恒 35 键；更新后重读行）")
	public OrdersDeliverySuccessEnvelopeDoc.OrdersDeliveryDataDoc data;
}
