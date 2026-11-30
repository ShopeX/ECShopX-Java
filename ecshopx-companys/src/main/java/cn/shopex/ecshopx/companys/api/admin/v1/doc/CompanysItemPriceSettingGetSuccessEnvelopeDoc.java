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
 * 仅 OpenAPI 文档；获取商品价格显示配置成功信封，对应
 * {@code ApiResult.ok(ItemPriceSettingRedisService.getItemPriceSetting(companyId))}：
 * data 恒三页结构（cart_page/order_page/item_page，ensureFullThreePageStructure 补默认+布尔归一）；
 * Redis 无值给默认结构；读取异常/JSON 损坏分别 422 专属文案。
 */
@Schema(name = "CompanysItemPriceSettingGetSuccessEnvelope")
public class CompanysItemPriceSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "价格显示配置（恒三页，顺序 cart→order→item）")
	public CompanysItemPriceSettingGetDataDoc data;

	@Schema(name = "CompanysItemPriceSettingGetData")
	public static class CompanysItemPriceSettingGetDataDoc {

		@Schema(description = "购物车页价格显示（1 键）")
		public CompanysItemPriceCartPageDoc cart_page;

		@Schema(description = "订单页价格显示（1 键）")
		public CompanysItemPriceCartPageDoc order_page;

		@Schema(description = "商品页价格显示（3 键）")
		public CompanysItemPriceItemPageDoc item_page;
	}

	/** 证据：{@code ItemPriceSettingRedisService.mergePageDefaults}（仅 market_price，缺省 true）。 */
	@Schema(name = "CompanysItemPriceCartPage", description = "购物车/订单页价格显示（market_price 恒有布尔）")
	public static class CompanysItemPriceCartPageDoc {

		@Schema(
				description = "是否显示市场价（缺省 true；存储布尔原样，其余仅字符串 \"true\"（区分大小写）判 true）",
				example = "true")
		public Boolean market_price;
	}

	/** 证据：{@code ItemPriceSettingRedisService.mergeItemPageDefaults}（3 键；member/svip 缺省 false）。 */
	@Schema(name = "CompanysItemPriceItemPage", description = "商品页价格显示（3 键恒有布尔）")
	public static class CompanysItemPriceItemPageDoc {

		@Schema(description = "是否显示市场价（缺省 true；归一规则同 cart_page）", example = "true")
		public Boolean market_price;

		@Schema(description = "是否显示会员价（缺省 false）", example = "false")
		public Boolean member_price;

		@Schema(description = "是否显示 SVIP 价（缺省 false）", example = "false")
		public Boolean svip_price;
	}
}