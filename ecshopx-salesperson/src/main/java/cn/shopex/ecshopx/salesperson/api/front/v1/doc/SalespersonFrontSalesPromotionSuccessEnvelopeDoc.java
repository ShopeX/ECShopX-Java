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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导购员促销单成功信封（**标准 ApiResult**，salesperson front
 * SalespersonCartController.createSalesPromotion → SalespersonCartDataListFacade.getCartdataListForCheckout
 * （isSubmit=true）+ SalesPromotionsCreateService.createSalesPromotions）。
 *
 * <p>与「获取导购员购物车」（1978）**共用店铺桶结构**，但走**结算链路**，差异：
 * <ul>
 *   <li>**只取 is_checked=true 的购物车行**；</li>
 *   <li>空车 / SKU 全失效 / 无有效 item_id → **抛 422**（分别为「购物车为空」「商品已失效」
 *       「购物车商品已失效或不存在」），**不再返回空结构**；</li>
 *   <li>库存二次校验：store &lt; num → 422「{商品名}库存不足」；</li>
 *   <li>**首个店铺桶**若有商品，会 upsert 促销单并写入 **sales_promotion_id**。</li>
 * </ul>
 *
 * <p>**副作用（GET 但有写）**：INSERT/UPDATE sales_promotions（unique_key = 排序后 item_id 串的 MD5，幂等）；
 * 失效行批量回写 is_checked=false；num≤0 且有库存的行回写 num=1。
 */
@Schema(
		name = "SalespersonFrontSalesPromotionSuccessEnvelope",
		description = "导购员促销单成功信封（标准 ApiResult；结算链路，首个店铺桶带 sales_promotion_id）")
public class SalespersonFrontSalesPromotionSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结算态购物车（3 键）")
	public SalespersonFrontSalesPromotionDataDoc data;

	@Schema(name = "SalespersonFrontSalesPromotionData", description = "结算态购物车数据（3 键）")
	public static class SalespersonFrontSalesPromotionDataDoc {

		@Schema(description = "有效商品按店铺分组的桶数组（**仅已勾选行**；首个桶带 sales_promotion_id）")
		@ArraySchema(
				arraySchema = @Schema(description = "店铺桶（首个桶带 sales_promotion_id）"),
				schema = @Schema(
						implementation =
								SalespersonFrontCartListSuccessEnvelopeDoc.SalespersonFrontCartListShopDoc.class))
		public List<SalespersonFrontCartListSuccessEnvelopeDoc.SalespersonFrontCartListShopDoc> valid_cart;

		@Schema(description = "失效购物车行（未富化的原始行 11 键；命中者会被回写 is_checked=false）")
		@ArraySchema(
				arraySchema = @Schema(description = "失效行（原始购物车行 + shop_type）"),
				schema = @Schema(
						implementation =
								SalespersonFrontCartListSuccessEnvelopeDoc.SalespersonFrontCartListInvalidRowDoc.class))
		public List<SalespersonFrontCartListSuccessEnvelopeDoc.SalespersonFrontCartListInvalidRowDoc> invalid_cart;

		@Schema(description = "是否已校验库存（结算链路恒 true）", example = "true")
		public Boolean is_check_store;
	}
}