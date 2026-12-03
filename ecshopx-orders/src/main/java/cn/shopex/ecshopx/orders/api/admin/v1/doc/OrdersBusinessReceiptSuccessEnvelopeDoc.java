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
 * 仅 OpenAPI 文档；达达商家接单成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.businessReceipt:1039）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（LocalDeliveryBusinessReceiptService.businessReceipt:68-138）：driver 配置 common.local-delivery-dirver（缺省 dada，仅 dada/shansong）；
 * NormalOrdersRelDada 公司范围 + CAST(order_id AS CHAR) 字符串匹配（**path orderId 无数值校验**）；dada_status 须 0；
 * dada：超 175 秒刷新窗口重新询价（queryDeliverFee）+ 发单（addAfterQuery），窗口内用既有运单号发单；shansong：orderPlaceApi；
 * UPDATE rel_dada SET dada_status=1/accept_time/update_time（+新运单号）0 行 → 422「未查询到更新数据」；订单流程日志 publish（商家接单）。
 * 失败（HTTP 200 Dingo 422）：同城配仅支持达达和闪送 / 未查询到达达相关数据 / 未查询到闪送订单 / 订单状态不正确，无需此操作 /
 * 闪送订单状态不正确，无需此操作 / 达达询价・发单・闪送发单链路文案（含动态 msg）/ 未查询到更新数据。
 * 副作用：第三方达达/闪送 API + UPDATE rel_dada + 订单流程日志。@Activated(routeAlias="order.businessreceipt")。
 */
@Schema(name = "OrdersBusinessReceiptSuccessEnvelope")
public class OrdersBusinessReceiptSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "接单结果（恒 1 键）")
	public OrdersBusinessReceiptDataDoc data;

	@Schema(name = "OrdersBusinessReceiptData")
	public static class OrdersBusinessReceiptDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}