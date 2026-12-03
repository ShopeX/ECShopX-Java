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
 * 仅 OpenAPI 文档；退款单状态成功信封（**标准 ApiResult&lt;Object&gt;**，{@code ApiResult.ok(data)}，
 * OrderStateInfoController.getRefundOrderInfo:75）。data 五形态（见 OrdersRefundOrderInfoData 与 @Operation examples）。
 * 副作用：无 DB 写（只读 aftersales_refund + 通道查询 HTTP/SDK）。@Activated(routeAlias="order.info.get")。
 */
@Schema(name = "OrdersRefundOrderInfoSuccessEnvelope")
public class OrdersRefundOrderInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "退款单状态（多形态；本 schema 建模微信 refundquery 扁平 Map，其余形态见 examples）")
	public OrdersRefundOrderInfoDataDoc data;
}