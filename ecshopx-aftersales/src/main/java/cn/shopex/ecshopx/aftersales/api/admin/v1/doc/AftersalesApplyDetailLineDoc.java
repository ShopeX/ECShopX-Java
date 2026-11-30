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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建售后申请 detail 元素（{@code AftersalesApplyService.parseAndSetDetail} /
 * {@code ApplyDetailLine}）。id 为订单商品行 id（orders_normal_orders_items.id，即子订单 id），非商品 item id。
 */
@Schema(name = "AftersalesApplyDetailLine", description = "售后申请明细行（id + num）")
public class AftersalesApplyDetailLineDoc {

	@Schema(description = "订单商品行 id（子订单 id；查无报「申请售后商品的订单不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public String id;

	@Schema(
			description = "申请数量（正整数；≤0 报「{商品名} 售后的商品数量必须大于0」；超剩余可退报「{商品名} 剩余可申请售后的数量为{N}」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String num;
}