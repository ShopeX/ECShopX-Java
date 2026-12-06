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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 确认收货成功信封（标准 ApiResult，front WxappOrderController.confirmReceipt）。
 * 证据：WxappNormalOrderConfirmReceiptService.confirmReceipt ——
 * data=确认后回读订单行（toServiceOrderData 基础 126 键；order_id 覆写 trim String、company_id 覆写 JWT Long；
 * order_status=DONE/end_time=now/order_auto_close_aftersales_time=now+latest_aftersale_time 天）。
 * 副作用（事务）：normal_orders/order_associations/供应商子单 DONE 回写 + 行 auto_close_aftersales_time；
 * afterCommit：供应商同步、流程日志「订单完成」、银联分账（chinaums+店铺）、赠送积分（bonus_points>0）、
 * 佣金结算 orderFinishBrokerage、分润计划关闭时间。
 */
@Schema(name = "OrdersFrontConfirmReceiptSuccessEnvelope")
public class OrdersFrontConfirmReceiptSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "确认后订单行（基础 126 键；order_status=DONE）")
	public OrdersFrontConfirmReceiptDataDoc data;
}