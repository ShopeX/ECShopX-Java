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
 * 仅 OpenAPI 文档；H5 购物车数量成功信封（标准 ApiResult，front CartController.getCartItemCount）。
 * 证据：WxappCartListPortImpl.getCartItemCount → WxappH5CartListService.getCartItemCount ——
 * 外层聚合 SQL（CartMapper.selectAggregateCount：COUNT(*) cart_count / COALESCE(SUM(num),0) item_count），
 * 排除按店铺校验后的失效行（approve_status 非 onsale/offline_sale；cart_type=cart 查 DB、fastbuy 读 Redis、其他值不校验）。
 * data 恒 2 键 {cart_count,item_count}（Long）。
 * **GET 写副作用**：失效行回写 cart.is_checked=false（collectInvalidCartIdsAfterItemCountValidation）。
 * 注意：promoter_user_id/buy_user_id 虽被控制器读取并透传，applyOuterCartListFilter **未使用**（不影响过滤）。
 */
@Schema(name = "OrdersFrontCartCountSuccessEnvelope")
public class OrdersFrontCartCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "数量聚合（恒 2 键）")
	public OrdersFrontCartCountDataDoc data;

	@Schema(name = "OrdersFrontCartCountData")
	public static class OrdersFrontCartCountDataDoc {

		@Schema(description = "有效购物车行数（COUNT(*)，排除失效行）", example = "1")
		public Long cart_count;

		@Schema(description = "有效行数量合计（SUM(num)，无行 0）", example = "2")
		public Long item_count;
	}
}