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
 * 仅 OpenAPI 文档；H5 订单权益统计成功信封（标准 ApiResult，front WxappOrderController.countOrderAndRightsLog）。
 * 证据：WxappOrderCountOrderAndRightsLogService.countOrderAndRightsLog ——
 * **data 键数随 order_type 变化**：order_type=service（**键缺省即 service**）→ 4 键
 * {rightsLogTotal,rightsTotal,orderTotal,couponTotal}；其余值 → **2 键 {orderTotal,couponTotal}**。
 * orderTotal=order_associations DONE 计数（order_type 非空白且非 "0" 时加类型过滤）；
 * couponTotal=有效卡券计数（countValidForWxappOrderStats，按当前时间）；
 * rightsLogTotal/rightsTotal=权益日志/权益计数（仅 service）。
 * **user_id falsy**（null/false/空白/"0"/≤0）→ 4 键全 0。
 * 副作用：无（只读 SELECT 计数）。
 */
@Schema(name = "OrdersFrontOrdersCountSuccessEnvelope")
public class OrdersFrontOrdersCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计结果（service 4 键；其余 order_type 2 键——rightsLogTotal/rightsTotal 省略）")
	public OrdersFrontOrdersCountDataDoc data;

	@Schema(name = "OrdersFrontOrdersCountData")
	public static class OrdersFrontOrdersCountDataDoc {

		@Schema(description = "权益日志总数（**仅 order_type=service 或 falsy 早退时出现**）", example = "3")
		public Long rightsLogTotal;

		@Schema(description = "权益总数（**仅 order_type=service 或 falsy 早退时出现**）", example = "2")
		public Long rightsTotal;

		@Schema(description = "已完成订单数（order_associations DONE；order_type 非空白非 \"0\" 时加类型过滤）", example = "5")
		public Long orderTotal;

		@Schema(description = "有效卡券数（按当前时间计数）", example = "1")
		public Long couponTotal;
	}
}