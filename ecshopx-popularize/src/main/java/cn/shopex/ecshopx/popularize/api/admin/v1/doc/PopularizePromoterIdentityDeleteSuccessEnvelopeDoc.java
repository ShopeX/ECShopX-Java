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
 * 仅 OpenAPI 文档；删除推广员身份成功信封（**标准 ApiResult**，PromoterIdentityController.deletePromoteridentity:148）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PromoterIdentitySaveService 类级 @Transactional）：先 COUNT 本公司引用该身份的推广员
 * （>0 → 422「不能删除」）；通过后 DELETE popularize_promoter_identity WHERE id+company_id
 * （**影响 0 行也返回成功**，不校验存在性）；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="popularize.promoter.identity.delete")。
 */
@Schema(name = "PopularizePromoterIdentityDeleteSuccessEnvelope")
public class PopularizePromoterIdentityDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterIdentityDeleteDataDoc data;

	@Schema(name = "PopularizePromoterIdentityDeleteData")
	public static class PopularizePromoterIdentityDeleteDataDoc {

		@Schema(description = "删除成功，恒 true（DELETE 影响 0 行同样成功）", example = "true")
		public Boolean status;
	}
}