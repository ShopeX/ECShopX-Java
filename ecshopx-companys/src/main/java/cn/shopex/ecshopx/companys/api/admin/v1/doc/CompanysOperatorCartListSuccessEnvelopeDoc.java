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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取管理员购物车成功信封，对应
 * {@code OperatorCartController.getCartDataList} → {@code ApiResult.ok(cartData)}。
 * cartData 由 {@code OperatorCartDataListFacadeImpl.getCartDataList}（isSubmit=false）产出：
 * valid_cart 为 shop 桶列表（{@code SalespersonDistributorCartFormatAndTotalService.buildAggregatedShopCarts}），
 * invalid_cart 为失效行列表（{@code OperatorCartHandleValidCartService.handle}），
 * 再经 POS 促销（{@code OperatorCartPosPromotionService}）、券预览（{@code OperatorCartPosCouponService}）、
 * 积分预览（{@code OperatorCartPointPreviewFacadeImpl}，仅第一个 shop 桶）原地覆盖。
 * 空购物车（无行/SKU 全失效）返回 {@code {invalid_cart:[],valid_cart:[]}}，无 is_check_store 键。
 */
@Schema(name = "CompanysOperatorCartListSuccessEnvelope")
public class CompanysOperatorCartListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "购物车列表数据（CompanysOperatorCartListData）")
	public CompanysOperatorCartListDataDoc data;

	@Schema(name = "CompanysOperatorCartListData")
	public static class CompanysOperatorCartListDataDoc {

		@Schema(description = "有效购物车 shop 桶列表（按行 shop_id 分桶；空购物车为 []）")
		@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListShopDoc.class))
		public List<Object> valid_cart;

		@Schema(
				description =
						"失效购物车行列表（商品缺失/店铺无效/非 onsale・offline_sale/药品类型不匹配/赠品/库存≤0 且 num≤0/"
								+ "type=1 跨境；格式化后仍失效的行会被异步清理删除）")
		@ArraySchema(schema = @Schema(implementation = CompanysOperatorCartListInvalidRowDoc.class))
		public List<Object> invalid_cart;

		@Schema(
				description =
						"库存校验标记：有行时恒 true（isSubmit=false 不做库存拦截，仅置位）；空购物车响应无本键",
				example = "true")
		public Boolean is_check_store;
	}
}