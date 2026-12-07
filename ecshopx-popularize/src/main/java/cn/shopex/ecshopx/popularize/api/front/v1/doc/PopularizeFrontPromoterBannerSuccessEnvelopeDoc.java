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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店招封面成功信封（标准 ApiResult，popularize front PromoterController.getPromoterBanner →
 * PopularizeSettingSaveService.getPromoterBanner）。
 *
 * <p>证据：服务 {@code getPromoterBanner} 恒返回 {@code Map.of("banner_img", banner)} —— **data 恒 1 键**，
 * 值为字符串（配置缺失/null → 空串，不会是 null）。配置来源 Redis {@code popularizeConfig:{companyId}}
 * （缺失/解析失败 → buildDefaultConfig，banner_img=""）；{@code loadConfigBaseline} 不回写 Redis。
 *
 * <p>**跨租户兜底**：控制器在本租户 banner_img 为 null/空白且 companyId != 1 时，
 * 再读 company_id=1 的配置并**只覆盖 banner_img**（兜底值为 null → 空串）；companyId 本身为 1 时不做第二次读取。
 *
 * <p>副作用：无写库、无异步、无第三方调用（仅 Redis GET；兜底命中时两次）。无业务 400/422 分支。
 */
@Schema(name = "PopularizeFrontPromoterBannerSuccessEnvelope")
public class PopularizeFrontPromoterBannerSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店招封面（恒 1 键）")
	public PopularizeFrontPromoterBannerDataDoc data;

	@Schema(name = "PopularizeFrontPromoterBannerData")
	public static class PopularizeFrontPromoterBannerDataDoc {

		@Schema(
				description =
						"店招封面图 URL（**恒字符串**；本租户未配置/空白时取 company_id=1 的同名配置，仍无 → 空串）",
				example = "https://cdn.example.com/promoter-banner.jpg")
		public String banner_img;
	}
}