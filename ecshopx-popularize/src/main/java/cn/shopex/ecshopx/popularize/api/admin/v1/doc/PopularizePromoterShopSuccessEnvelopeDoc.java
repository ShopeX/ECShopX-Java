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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新推广员店铺状态成功信封（**标准 ApiResult**，PromoterController.updatePromoterShop）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PromoterShopStatusUpdateService @Transactional）：UPDATE popularize_promoter SET shop_status
 * （reason 非空白时一并 SET）WHERE id；**status==2 且当前 shop_status==1 → 直接成功不写库**（已开店不可回到申请中）；
 * UPDATE 影响行数不校验；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="popularize.promoter.shop.update")。
 */
@Schema(name = "PopularizePromoterShopSuccessEnvelope")
public class PopularizePromoterShopSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterShopDataDoc data;

	@Schema(name = "PopularizePromoterShopData")
	public static class PopularizePromoterShopDataDoc {

		@Schema(description = "更新成功，恒 true（status=2 且已开店时为无操作成功）", example = "true")
		public Boolean status;
	}
}