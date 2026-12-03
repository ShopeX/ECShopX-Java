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
 * 仅 OpenAPI 文档；下单支付成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，NormalOrderController.payment:475）。
 * data 为多通道形态并集（见 OrdersPaymentData）：恒 pay_type/order_id/team_id（恒 null）/order_info（延迟单已恢复路径除外）
 * + 通道条件键（pay_status/trade_info/微信 JSAPI 或 APP 拉起参数/支付宝表单或订单串/通道二维码等）。
 * 副作用：UPDATE orders_normal_orders.pay_type（pay_channel 条件）；INSERT/复用 NOTPAY trade；本地完结/条码成功 CAS trade→SUCCESS
 * （trade_no=MMdd-序号，共享 Redis 计数）+ trade-finish 发布（同步监听含商城 pay-success 桥接）；point 扣积分、deposit 储值消费；
 * 外部通道 SDK/HTTP（微信 V2/支付宝/斗拱/汇付/AdaPay/斗门）；payment_params 缓存回写；
 * 延迟单路径：快照落单（INSERT 订单族）+ 供应商拆单 + normal-order-add 发布，业务失败自动退款。
 * @Activated(routeAlias="order.payment")。
 */
@Schema(name = "OrdersPaymentSuccessEnvelope")
public class OrdersPaymentSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付结果（多通道形态并集，见 OrdersPaymentData）")
	public OrdersPaymentDataDoc data;
}