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
 * 仅 OpenAPI 文档；取消订单请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code OrderController.cancelOrder}（:990-1010）：merged = query/form 参数
 * （{@code FlexibleHttpServletParameterMap.toObjectMap}）先入，JSON body 后入（**同名键 body 覆盖 query/form**），
 * 再覆写 order_id 为 path 值；CT 非 application/json 时 body 即 form/query 参数 map
 * （{@code FlexibleBodyMethodArgumentResolver.readBody}:113-134）。
 * 服务读取键：{@code AdminOrderCancelService.cancelOrder}:85 cancel_reason（必填 1..12，
 * {@code parseCancelReasonKey}:140-153 缺失/越界/非数字 → BadRequestException「取消原因无效」→ HTTP 200 嵌入 422）；
 * {@code AdminNormalOrderFullCancelService.execute}:259-266 other_reason（仅整单已付分支读取，
 * 随流程日志 params 透传 :834；cancel_reason 1..12 恒有文案，「取消原因必选，」校验经本端点不可达）。
 * body/query 的 order_id 被 path 覆写、cancel_from 整单路径强制 shop（:97-98），均非用户输入。
 * company_id/operator_type/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersCancelBody",
		description = "取消订单请求体（cancel_reason 必填 1..12；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersCancelBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "取消原因键（必填；String.valueOf trim 后须为 1..12 整数，缺失/null/越界/非数字 → 嵌入 422「取消原因无效」）。"
					+ "1 客户现在不想购买 / 2 客户商品价格较贵 / 3 客户价格波动 / 4 客户商品缺货 / 5 客户重复下单 /"
					+ " 6 客户订单商品选择有误 / 7 客户支付方式选择有误 / 8 客户收货信息填写有误 / 9 客户发票信息填写有误 /"
					+ " 10 客户无法支付订单 / 11 客户长时间未付款 / 12 客户其他原因（OrderCancelReasonConfig.REASONS）",
			type = "integer",
			minimum = "1",
			maximum = "12",
			example = "1")
	public Object cancel_reason;

	@Schema(
			description = "其他原因文案（可选；仅整单已付取消分支读取，随订单流程日志 params 透传，不影响校验与响应）",
			example = "客户要求取消")
	public Object other_reason;
}