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
 * 仅 OpenAPI 文档；改价确认成功信封（**标准 ApiResult**，{@code ApiResult.ok(orderInfo)}，
 * OrderController.confirmMarkDown:3527 → AdminOrderMarkDownService.confirmMarkDown:72-132）。
 * data = 改价后订单信息树，结构与 {@link OrdersMarkdownDataDoc}（155 键上限）一致，另含积分重算差异：
 * user_id>0 时 applyMemberGetPoints 覆写 get_points（**BigDecimal**，stripTrailingZeros，可能科学计数法序列化；
 * 会员积分关闭/计算≤0 → 0）与 extra_points（int），items 行 get_points 覆写（关闭/≤0 → 0；order 分支按行占比 HALF_UP 取整）。
 * 副作用（persistAfterMarkdown @Transactional）：discount_info 含 mark_down 或 total_fee 变化时
 * UPDATE order_associations（total_fee/update_time）+ orders_normal_orders（total_fee 字符串/discount_fee/freight_fee/
 * get_points/extra_points/discount_info 条件/update_time）+ 改价命中行 orders_normal_orders_items +
 * 事务提交后异步流程日志（Redis 队列，remarks=订单改价，is_show=true，operator_type 空记 system）。
 * @Activated(routeAlias="order.markdown.confirm")。
 */
@Schema(name = "OrdersMarkdownConfirmSuccessEnvelope")
public class OrdersMarkdownConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"改价后订单信息（155 键上限，字段见 OrdersMarkdownData；本端点差异：get_points 为 BigDecimal"
							+ "（积分重算，关闭/≤0 → 0）、extra_points 重算、items 行 get_points 覆写）")
	public OrdersMarkdownDataDoc data;
}