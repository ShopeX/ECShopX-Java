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
 * 仅 OpenAPI 文档；改价确认请求体（OrderController.confirmMarkDown:3505-3528，merged=query/form+body，body 覆盖）。
 * 键集合与校验与 {@link OrdersMarkdownBodyDoc}（预览）完全一致（AdminOrderMarkDownService.validateMarkdownParams:220-270
 * 为两入口共用）；差异在应用后：confirm 额外校验 total_fee>0（否则 422「订单支付金额必须大于0」）并持久化。
 */
@Schema(name = "OrdersMarkdownConfirmBody")
public class OrdersMarkdownConfirmBodyDoc {

	@Schema(
			description = "订单号（**必填**；缺失/null/空白/\"0\" → 422「订单号必填」；非数字 → 422「参数错误」；query/form 同名等价，body 覆盖）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			description = "改价方式（**可选**：键缺失 → 仅运费调整；total 整单 / items 按件；键存在但其他值（含 null）→ 422「确认整单还是按件改价」）",
			example = "total")
	public Object down_type;

	@Schema(
			description = "整单改价目标商品总额（分；total 模式**必填**且可 parseLong，否则 422「整单改价金额必填」；负数忽略整单改价；超原价 → 422「改价金额不能超过商品原价」；应用后订单 total_fee≤0 → 422「订单支付金额必须大于0」）",
			example = "9900")
	public Object total_fee;

	@Schema(description = "按件改价行数组（items 模式**必填**非空；须 JSON body 传数组）")
	public List<OrdersMarkdownBodyDoc.OrdersMarkdownItemDoc> items;

	@Schema(description = "现金运费覆盖（分；可选，非 null 才生效；<0 → 422「运费不能为负」）", example = "0")
	public Object freight_fee;
}