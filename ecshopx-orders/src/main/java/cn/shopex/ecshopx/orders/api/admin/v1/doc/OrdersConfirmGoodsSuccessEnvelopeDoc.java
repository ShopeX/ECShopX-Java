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
 * 仅 OpenAPI 文档；达达确认退回成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",true))} 形态，
 * OrderController.confirmGoods:1209-1211）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（LocalDeliveryConfirmGoodsService.confirmGoods:48-91）：driver 配置 common.local-delivery-dirver（缺省 dada）；
 * SELECT normal_orders_rel_dada（company_id + CAST(order_id AS CHAR)）LIMIT 1，dada_status 须 9；
 * dada → DadaLocalDeliveryConfirmGoodsPort.confirmGoods（http-enabled=true 时 POST /api/order/confirm/goods，
 * NoOp 缺省 → 422「达达接口未启用」）；shansong → 运单号非空后 ShansongLocalDeliveryConfirmGoodsPort.confirmGoodsReturn
 * （http-enabled=true 时 POST /openapi/merchants/v5/confirmGoodsReturn，NoOp 缺省 → 422「闪送接口未启用」）。
 * **无 DB 写**；副作用为条件第三方达达/闪送 API + @ShopLog 非 GET 操作员日志（尽力而为）。
 * 全部业务失败为无嵌入码 ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * @Activated(routeAlias="order.confirm.goods")。
 */
@Schema(name = "OrdersConfirmGoodsSuccessEnvelope")
public class OrdersConfirmGoodsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "确认退回结果（恒 1 键）")
	public OrdersConfirmGoodsDataDoc data;

	@Schema(name = "OrdersConfirmGoodsData")
	public static class OrdersConfirmGoodsDataDoc {

		@Schema(description = "确认退回成功标记，固定 true", example = "true")
		public Boolean status;
	}
}