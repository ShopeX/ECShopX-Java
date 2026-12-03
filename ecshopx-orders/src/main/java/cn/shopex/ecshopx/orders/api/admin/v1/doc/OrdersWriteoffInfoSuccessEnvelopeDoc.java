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
import java.util.List;

/**
 * 仅 OpenAPI 文档；自提核销信息成功信封（**标准 ApiResult**，OrderController.getOrderWriteoffInfo:3785）。
 * data 恒 3 键 order_id/items/pickupcode_status（AdminOrderWriteoffService.getOrderWriteoffInfo:219-223）。
 * order_id 恒字符串：service 族（service/service_groups/groups/service_seckill）→ String.valueOf(path id)；
 * normal 族 → orderInfo.order_id（trim 非空非 "null" 才用，否则回退 path id）。
 * items：service 族 → **恒 null**（仅校验 service_orders 行存在）；normal 族 → buildOrderBundle(checkaftersales=false)
 * 的 orderInfo.items（**非 parity 原始行 79 键上限**，见 OrdersWriteoffInfoItem；无 supplier 会话过滤/DataPass 遮罩）。
 * pickupcode_status 恒 Boolean：Redis pickupcode 设置 pickupcode_status（Boolean 原样或字符串 "true" 忽略大小写）；
 * **order_class=community 强制 false**。
 * 失败（嵌入 422）：path 空白/非数字/≤0、assoc 查无、service 行查无、normal bundle BadRequest →「此订单不存在！」；
 * effectiveOrderType 空/supplier_order/membercard →「无此类型订单！」。
 * 副作用：无（只读 + Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="order.writeoff.info.get")。
 */
@Schema(name = "OrdersWriteoffInfoSuccessEnvelope")
public class OrdersWriteoffInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "核销信息（恒 3 键）")
	public OrdersWriteoffInfoDataDoc data;

	@Schema(name = "OrdersWriteoffInfoData")
	public static class OrdersWriteoffInfoDataDoc {

		@Schema(description = "订单号（恒字符串；service 族=path id；normal 族=orderInfo.order_id 有效值，否则 path id）",
				example = "202311010001")
		public String order_id;

		@Schema(description = "商品行数组（normal 族：非 parity 原始行 79 键上限，见 OrdersWriteoffInfoItem；**service 族恒 null**）",
				example = "null")
		public List<OrdersWriteoffInfoItemDoc> items;

		@Schema(description = "提货码开关（Boolean；Redis pickupcode_status 真值；order_class=community 强制 false）",
				example = "true")
		public Boolean pickupcode_status;
	}
}