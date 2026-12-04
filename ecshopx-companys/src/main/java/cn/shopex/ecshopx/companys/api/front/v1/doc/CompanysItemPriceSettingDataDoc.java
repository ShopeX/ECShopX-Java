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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品价格显示设置 data（默认 3 页面键：cart_page/order_page {market_price:true}；item_page {market_price:true,member_price:false,svip_price:false}；存储 JSON 对象全量透传）。
 */
@Schema(name = "CompanysItemPriceSettingData")
public class CompanysItemPriceSettingDataDoc {

	@Schema(description = "购物车页开关")
	public CompanysItemPricePageSwitchDoc cart_page;

	@Schema(description = "订单页开关")
	public CompanysItemPricePageSwitchDoc order_page;

	@Schema(description = "商品页开关")
	public CompanysItemPricePageSwitchDoc item_page;
}
