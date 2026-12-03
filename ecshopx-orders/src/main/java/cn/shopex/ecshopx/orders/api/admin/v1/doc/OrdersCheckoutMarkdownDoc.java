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
 * 仅 OpenAPI 文档；购物车结算改价参数（markdown）。
 * 校验（ShopadminNormalOrderMarkdownValidator.validate）：非 Map → 422「改价参数格式错误」；
 * down_type 须 total/items 否则 422「确认整单还是按件改价」；total 模式 total_fee 必填非空否则 422「整单改价金额必填」；
 * items 模式 items 非空列表且每行 item_id 必填否则 422「按件改价商品ID必填」，每行 total_fee/discount 至少一个否则 422「按件改价商品总价和折扣必须设置一个」。
 * 应用（NormalOrderMarkdownApplyService）：freight_fee 可选覆盖现金运费（<0 → 422「运费不能为负」）；
 * 整单按行占比分摊（末行兜底），按件 discount 为百分比（/100 HALF_UP）或 total_fee 直设；
 * 改价超原价 → 422「改价金额不能超过商品原价」；写 discount_info.mark_down 条目（type=mark_down/info=订单改价/rule=订单改价优惠/discount_fee）。
 */
@Schema(name = "OrdersCheckoutMarkdown")
public class OrdersCheckoutMarkdownDoc {

	@Schema(description = "改价方式（**必填**；total 整单 / items 按件；其他 → 422「确认整单还是按件改价」）", example = "total")
	public Object down_type;

	@Schema(description = "整单改价目标总额（分；total 模式**必填**非空，否则 422「整单改价金额必填」；按行占比分摊，末行兜底）", example = "9900")
	public Object total_fee;

	@Schema(description = "按件改价行数组（items 模式**必填**非空；每行 item_id 必填，total_fee/discount 至少一个）")
	public List<OrdersCheckoutMarkdownItemDoc> items;

	@Schema(description = "现金运费覆盖（可选；分；<0 → 422「运费不能为负」；覆盖后 total_fee 同步调整）", example = "0")
	public Object freight_fee;

	/** 按件改价行。证据：ShopadminNormalOrderMarkdownValidator.validate:62-74 + NormalOrderMarkdownApplyService.applyItemsMarkdown。 */
	@Schema(name = "OrdersCheckoutMarkdownItem")
	public static class OrdersCheckoutMarkdownItemDoc {

		@Schema(description = "商品 ID（**必填**非空，否则 422「按件改价商品ID必填」）", example = "1")
		public Object item_id;

		@Schema(description = "行目标总额（分；与 discount 至少一个，否则 422「按件改价商品总价和折扣必须设置一个」）", example = "9900")
		public Object total_fee;

		@Schema(description = "行折扣百分比（0-100；与 total_fee 至少一个；优先于 total_fee，/100 HALF_UP）", example = "90")
		public Object discount;
	}
}