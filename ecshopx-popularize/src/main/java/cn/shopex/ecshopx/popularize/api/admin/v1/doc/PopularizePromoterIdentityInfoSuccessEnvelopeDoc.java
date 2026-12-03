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
 * 仅 OpenAPI 文档；获取推广员身份详情成功信封（**标准 ApiResult**，PromoterIdentityController.getPromoteridentityInfo:107-130）。
 * data 双形态：查有 → 对象恒 7 键（PopularizePromoterIdentityInfoRow）；
 * **查无（company_id+id LIMIT 1 无行）→ 空数组 []**（controller 将 service null 转 Collections.emptyList()）。
 * 副作用：无（只读）；GET 不触发 @ShopLog；方法有 @DataPass 但本方法不做响应掩码。
 * @Activated(routeAlias="popularize.promoter.identity.info")。
 */
@Schema(name = "PopularizePromoterIdentityInfoSuccessEnvelope")
public class PopularizePromoterIdentityInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "身份详情：查有为对象（恒 7 键，见 PopularizePromoterIdentityInfoRow）；**查无为空数组 []**",
			oneOf = {PopularizePromoterIdentityInfoRowDoc.class})
	public Object data;
}