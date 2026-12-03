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
 * 仅 OpenAPI 文档；线下转账详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，
 * OfflinePaymentController.getInfo:95）。data 26 键（24 行键〔voucher_pic 数组化〕+ order_info + tradeInfo，
 * 见 OrdersOfflinePaymentGetInfoData）。
 * 副作用：无（只读 SELECT offline_payment/assoc/订单 bundle + Redis offlinePay 设置读 + 店铺信息读）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="order.offline_payment.get_info")。
 */
@Schema(name = "OrdersOfflinePaymentGetInfoSuccessEnvelope")
public class OrdersOfflinePaymentGetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "线下转账详情（26 键，见 OrdersOfflinePaymentGetInfoData）")
	public OrdersOfflinePaymentGetInfoDataDoc data;
}