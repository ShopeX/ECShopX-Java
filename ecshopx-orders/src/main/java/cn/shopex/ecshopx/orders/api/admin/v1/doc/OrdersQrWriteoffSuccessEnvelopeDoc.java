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
 * 仅 OpenAPI 文档；扫码核销成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，OrderController.orderWriteoffQR:3713）。
 * data = 核销后重查订单 toServiceOrderData（基础 126 键；**order_id 为 Long、company_id 为存储值**，无字符串覆写——
 * 与确认送达端点不同；字段建模引用 OrdersConfirmReceiptData 同源，核销后 ziti_status/order_status/delivery_status=DONE）。
 * 副作用（orderZitiWriteoffForAdmin @Transactional）：UPDATE 主单（DONE 族/left_aftersales_num=Σnum/自动关闭售后时间=now+latest_aftersale_time 天）
 * + 商品行 DONE/自动关闭时间 + assoc DONE + 分销结算/会员消费 + 流程日志（is_show=false，提交后异步）+
 * chinaums 店铺订单分账关系 + 微信发货信息上报（提交后异步）+ ERP trade 同步发布（有成功 trade 时）。
 * **不删除 Redis 核销码映射**（同码重复请求被「该订单已完成自提」拦截）。@Activated(routeAlias="order.writeoff.qr.set")。
 */
@Schema(name = "OrdersQrWriteoffSuccessEnvelope")
public class OrdersQrWriteoffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "核销后订单视图（126 键，字段与 OrdersConfirmReceiptData 同源〔toServiceOrderData〕；"
					+ "本端点 order_id 为 **Long**、company_id 为存储值〔无字符串覆写〕；ziti_status/order_status/delivery_status=DONE）")
	public OrdersConfirmReceiptSuccessEnvelopeDoc.OrdersConfirmReceiptDataDoc data;
}