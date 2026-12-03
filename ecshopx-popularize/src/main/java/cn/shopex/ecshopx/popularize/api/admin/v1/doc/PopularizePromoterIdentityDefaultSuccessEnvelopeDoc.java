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
 * 仅 OpenAPI 文档；默认推广员身份成功信封（**标准 ApiResult**，PromoterIdentityController.defaultPromoteridentity）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PromoterIdentitySaveService 类级 @Transactional，defaultPromoteridentity:58-76）：
 * 先查 id+company_id（查无 → 422「未查询到信息」；is_subordinates==1 → 422「不能设置默认」）；
 * 通过后 UPDATE 全公司 is_default=0，再 UPDATE 目标行 is_default=1（两步同事务）。
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="popularize.promoter.identity.default")。
 */
@Schema(name = "PopularizePromoterIdentityDefaultSuccessEnvelope")
public class PopularizePromoterIdentityDefaultSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterIdentityDefaultDataDoc data;

	@Schema(name = "PopularizePromoterIdentityDefaultData")
	public static class PopularizePromoterIdentityDefaultDataDoc {

		@Schema(description = "设默认成功，恒 true", example = "true")
		public Boolean status;
	}
}