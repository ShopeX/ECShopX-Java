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
 * 仅 OpenAPI 文档；H5 订单权益统计非 service 形态信封（**data 恒 2 键 {orderTotal,couponTotal}**）。
 * 证据：WxappOrderCountOrderAndRightsLogService —— order_type 键存在且值≠service 时
 * rightsLogTotal/rightsTotal 两键不输出（空白/"0" 值仍走 2 键形态但不加订单类型过滤）。
 */
@Schema(name = "OrdersFrontOrdersCountTwoKeyEnvelope", description = "订单权益统计非 service 信封（data 恒 2 键）")
public class OrdersFrontOrdersCountTwoKeyEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计结果（恒 2 键）")
	public OrdersFrontOrdersCountTwoKeyDataDoc data;

	@Schema(name = "OrdersFrontOrdersCountTwoKeyData")
	public static class OrdersFrontOrdersCountTwoKeyDataDoc {

		@Schema(description = "已完成订单数（order_type 非空白非 \"0\" 时加类型过滤）", example = "5")
		public Long orderTotal;

		@Schema(description = "有效卡券数", example = "1")
		public Long couponTotal;
	}
}