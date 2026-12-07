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
 * 仅 OpenAPI 文档；虚拟店首页成功信封（标准 ApiResult，popularize front PromoterController.getPromoterCustompage →
 * PopularizeSettingSaveService.getPromoterCustompage）。
 *
 * <p>证据：服务恒返回 {@code {custompage_template_id: resolved}} —— **data 恒 1 键**。取值规则：
 * 配置无该键或值为 null → **空串 ""**；Number → 原样数值；String → 原样字符串；其他类型 → String.valueOf。
 * 因此该键**类型随配置而定**（缺省模板为整数 0，未配置为空串）。
 *
 * <p>配置来源 Redis {@code popularizeConfig:{companyId}}（缺失/解析失败 → buildDefaultConfig，
 * custompage_template_id=0）；{@code loadConfigBaseline} 不回写 Redis。
 * **无跨租户兜底**（区别于 /promoter/banner）。
 *
 * <p>副作用：无（只读 Redis GET）。
 */
@Schema(name = "PopularizeFrontPromoterCustompageSuccessEnvelope")
public class PopularizeFrontPromoterCustompageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "虚拟店首页配置（恒 1 键）")
	public PopularizeFrontPromoterCustompageDataDoc data;

	@Schema(name = "PopularizeFrontPromoterCustompageData")
	public static class PopularizeFrontPromoterCustompageDataDoc {

		@Schema(
				description =
						"自定义页面模板 ID（**类型随配置而定**：数值或字符串原样透传；"
								+ "配置缺该键或值为 null → **空串 \"\"**；缺省模板为整数 0）",
				example = "0")
		public Object custompage_template_id;
	}
}