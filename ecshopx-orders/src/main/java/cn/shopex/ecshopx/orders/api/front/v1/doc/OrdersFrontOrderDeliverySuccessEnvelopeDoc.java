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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliverySuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 自配送发货成功信封（标准 ApiResult，WxappOrderController.delivery → ApiResult.ok(data)）。
 * 证据：WxappOrderDeliveryService.delivery ——
 * **两种成功形态**：
 * 1) normal 实体族（normal/normal_shopadmin/normal_groups/normal_drug/其余 normal_ 前缀，isNormalPhysicalFamily）
 *    → 核心发货后重读 order_associations → data=35 键订单关联视图
 *    （OrderAssociationAssociationDataAssembler.toAssociationDataMap，与后台订单发货共用 OrdersDeliveryData；
 *    delivery_status=DONE/PARTAIL，DONE 时 order_status=WAIT_BUYER_CONFIRM、delivery_time/update_time 本次写入）；
 * 2) service 及 service_ 前缀/bargain/normal_bargain/非 normal 族（membercard 等）→ 服务返回 null →
 *    ApiResult NON_NULL → **data 省略**，仅 {code:200,msg:"success"}（无副作用；但门禁已先行校验 merchant+配送员权限）。
 * supplier_order 类型不走成功：嵌入 422「当前订单类型不支持发货」。
 * 副作用（normal 实体族，@Transactional，AdminNormalOrderDeliveryCoreService.deliveryNormalPhysical）：
 * INSERT orders_delivery/orders_delivery_items；UPDATE normal_orders_items/normal_orders/order_associations
 * （left_aftersales_num 累加、auto_finish_time=now+order_finish_time 天）；Redis 读 kuaidiTypeOpenConfig +
 * merchant 自动单号 DeliveryNo 自增；流程日志「订单发货」（operator_type=user）；afterCommit 异步：
 * 微信发货信息、normal-order-delivery 营销中心 fan-out（两键 order_id/company_id）、SaasErp 同步（有 SUCCESS trade）、
 * 第三方 trade 更新；发货成功通知（sep 逐商品，含 logi_name）。
 */
@Schema(name = "OrdersFrontOrderDeliverySuccessEnvelope")
public class OrdersFrontOrderDeliverySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发货后订单关联视图（恒 35 键；**非 normal 实体族成功时本键省略**，仅 {code,msg}）")
	public OrdersDeliverySuccessEnvelopeDoc.OrdersDeliveryDataDoc data;
}