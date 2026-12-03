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
 * 仅 OpenAPI 文档；保存推广员身份成功信封（**标准 ApiResult**，PromoterIdentityController.savePromoteridentity）。
 * data 恒 1 键 status（Boolean true），新建/更新两分支同形。
 * 副作用（类级 @Transactional）：新建 INSERT popularize_promoter_identity（name/is_subordinates/is_default/created/updated=now）；
 * 更新 UPDATE name+updated WHERE id+company_id；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="popularize.promoter.identity.save")。
 */
@Schema(name = "PopularizePromoterIdentitySaveSuccessEnvelope")
public class PopularizePromoterIdentitySaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterIdentitySaveDataDoc data;

	@Schema(name = "PopularizePromoterIdentitySaveData")
	public static class PopularizePromoterIdentitySaveDataDoc {

		@Schema(description = "保存成功，恒 true", example = "true")
		public Boolean status;
	}
}