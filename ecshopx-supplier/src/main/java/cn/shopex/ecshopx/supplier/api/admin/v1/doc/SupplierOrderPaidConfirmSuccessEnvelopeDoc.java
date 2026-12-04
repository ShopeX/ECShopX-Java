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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；确认付款成功信封（标准 ApiResult，**data 恒 {} 空对象**）。
 * 副作用（@Transactional）：① UPDATE supplier_order 本供应商行 WAIT_PAID_CONFIRM→PAYED（条件更新 0 行 → 422「订单不是待确认状态」）；
 * ② 按同订单全部供应商行聚合状态（全 PAYED → PAYED；混合 → PART_PAYMENT；存在其他状态 → 取该状态）UPDATE normal_orders；
 * ③ 创建线下交易单并标记成功（trades INSERT；wxpay/alipay 且汇率>0 时按汇率折算；店铺单需 dealer 信息，缺失 → 422「未查询到店铺信息」；
 * 金额/优惠解析失败等各 422 文案）；④ AFTER_COMMIT 发布订单进程日志事件（确认收款）+ PaySuccessSpringEvent（后续支付成功链路）。
 * 类级无 @ShopLog。@Activated(routeAlias="order.supplier.order_paid_confirm")。
 */
@Schema(name = "SupplierOrderPaidConfirmSuccessEnvelope")
public class SupplierOrderPaidConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 {} 空对象", example = "{}")
	public java.util.Map<String, Object> data;
}
