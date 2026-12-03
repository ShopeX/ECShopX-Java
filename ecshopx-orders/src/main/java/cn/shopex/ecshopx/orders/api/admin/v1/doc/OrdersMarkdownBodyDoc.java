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
 * 仅 OpenAPI 文档；订单改价（预览）请求体（OrderController.markDown:3480-3495，merged=query/form+body，body 覆盖）。
 * order_id：firstNonBlankOrderId（缺失/null/trim 空白/"0" → 422「订单号必填」；Long.parseLong 失败 → 422「参数错误」）。
 * down_type **可选**（AdminOrderMarkDownService.validateMarkdownParams:220-270：**键缺失 → 跳过校验，仅运费预览**；
 * 键存在但非 total/items（含 null）→ 422「确认整单还是按件改价」）——与结算 markdown（必填）不同。
 * total 模式 total_fee 必填可 parseLong（否则 422「整单改价金额必填」；负数解析通过但应用时忽略整单改价）；
 * items 模式 items 须非空数组且每 Map 行 item_id 非空（否则 422「按件改价商品ID必填」），
 * 每行 total_fee/discount 至少一个有效值（ValuePresence：null/false/0/"0"/空串/空集合无效；否则 422「按件改价商品总价和折扣必须设置一个」）。
 * freight_fee 可选（非 null 才生效；<0 → 422「运费不能为负」）。应用差异见 NormalOrderMarkdownApplyService。
 */
@Schema(name = "OrdersMarkdownBody")
public class OrdersMarkdownBodyDoc {

	@Schema(
			description = "订单号（**必填**；缺失/null/空白/\"0\" → 422「订单号必填」；非数字 → 422「参数错误」；query/form 同名等价，body 覆盖）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			description = "改价方式（**可选**：键缺失 → 不改价仅运费预览；total 整单 / items 按件；键存在但其他值（含 null）→ 422「确认整单还是按件改价」）",
			example = "total")
	public Object down_type;

	@Schema(
			description = "整单改价目标商品总额（分；total 模式**必填**且可 parseLong，否则 422「整单改价金额必填」；按行占比分摊、末行兜底；负数忽略整单改价；超原价 → 422「改价金额不能超过商品原价」）",
			example = "9900")
	public Object total_fee;

	@Schema(description = "按件改价行数组（items 模式**必填**非空；须 JSON body 传数组，form 字符串不满足 List 判定）")
	public List<OrdersMarkdownItemDoc> items;

	@Schema(description = "现金运费覆盖（分；可选，非 null 才生效；<0 → 422「运费不能为负」；total_fee/freight_fee 同步重算）", example = "0")
	public Object freight_fee;

	/** 按件改价行。证据：validateMarkdownParams:242-269 + applyItemsMarkdown:142-201。 */
	@Schema(name = "OrdersMarkdownItem")
	public static class OrdersMarkdownItemDoc {

		@Schema(description = "商品 ID（**必填**非空，否则 422「按件改价商品ID必填」；应用时须 >0 且匹配订单行）", example = "1")
		public Object item_id;

		@Schema(
				description = "行目标总额（分；与 discount 至少一个有效值〔0/\"0\"/null/false/空串无效〕，否则 422「按件改价商品总价和折扣必须设置一个」；无 discount 时直设）",
				example = "9900")
		public Object total_fee;

		@Schema(
				description = "行折扣百分比（0-100；与 total_fee 至少一个有效值；**非 null 时优先于 total_fee**，新行价=round(旧行价×discount/100, HALF_UP)）",
				example = "90")
		public Object discount;
	}
}