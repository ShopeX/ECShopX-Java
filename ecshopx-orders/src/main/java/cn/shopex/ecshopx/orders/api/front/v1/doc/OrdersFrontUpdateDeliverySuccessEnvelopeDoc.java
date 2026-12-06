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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新自配送成功信封（标准 ApiResult，front WxappOrderController.updateDelivery）。
 * 证据：WxappFrontSelfDeliveryMutationService.updateDelivery → AdminOrderUpdateDeliveryService.updateMerchantBranch ——
 * data=**更新前发货单 17 键视图**（toOrdersDeliveryDataMap，与后台 OrdersDeliveryUpdateData 同构；
 * merchant 分支只 UPDATE orders_normal_orders，不改发货单行，故返回更新前行）。
 * 副作用（@Transactional）：UPDATE orders_normal_orders.self_delivery_status/update_time
 * （CONFIRMING 清零 operator/fee；fee=0 且配送员>0 计费回写；DONE 写 self_delivery_end_time；非 1 行 → 422 未查询到更新数据）；
 * 流程日志 publish（按状态文案：已打包/配送中/商品已送达/取消配送，operator_type=admin/operator_id=claims.user_id）；
 * Redis 读 kuaidiTypeOpenConfig（计费/corp_name 解析路径）。
 */
@Schema(name = "OrdersFrontUpdateDeliverySuccessEnvelope")
public class OrdersFrontUpdateDeliverySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发货单视图（恒 17 键；merchant 分支为**更新前**行）")
	public OrdersDeliveryUpdateSuccessEnvelopeDoc.OrdersDeliveryUpdateDataDoc data;
}