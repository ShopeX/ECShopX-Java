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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存商品价格显示配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveItemPriceSetting}（query 首个非空白值 + body 覆盖）→
 * {@code ItemPriceSettingRedisService.saveItemPriceSetting}（3 页键；页值须为对象；
 * cart/order 仅 market_price 非 null 才 patch；item 3 键非 null 才 patch；未传键保留现值）。
 */
@Schema(
		name = "CompanysItemPriceSettingSaveBody",
		description =
				"价格显示配置保存请求体（3 页键均可选；页值须为 JSON 对象否则忽略；"
						+ "键非 null 才覆盖（布尔原样，其余仅字符串 \"true\" 判 true），未传键保留现值；"
						+ "全部缺失等价现值回写）")
public class CompanysItemPriceSettingSaveBodyDoc {

	@Schema(description = "购物车页 patch（对象；仅 market_price 非 null 生效）")
	public CompanysItemPriceCartPatchDoc cart_page;

	@Schema(description = "订单页 patch（对象；仅 market_price 非 null 生效）")
	public CompanysItemPriceCartPatchDoc order_page;

	@Schema(description = "商品页 patch（对象；market_price/member_price/svip_price 非 null 才生效）")
	public CompanysItemPriceItemPatchDoc item_page;

	@Schema(name = "CompanysItemPriceCartPatch", description = "购物车/订单页 patch（1 键）")
	public static class CompanysItemPriceCartPatchDoc {

		@Schema(description = "是否显示市场价（布尔原样；字符串仅 \"true\"（区分大小写）判 true，\"1\"/1 均 false）", example = "true")
		public Object market_price;
	}

	@Schema(name = "CompanysItemPriceItemPatch", description = "商品页 patch（3 键）")
	public static class CompanysItemPriceItemPatchDoc {

		@Schema(description = "是否显示市场价（判定同 cart_page）", example = "true")
		public Object market_price;

		@Schema(description = "是否显示会员价（判定同上）", example = "false")
		public Object member_price;

		@Schema(description = "是否显示 SVIP 价（判定同上）", example = "false")
		public Object svip_price;
	}
}