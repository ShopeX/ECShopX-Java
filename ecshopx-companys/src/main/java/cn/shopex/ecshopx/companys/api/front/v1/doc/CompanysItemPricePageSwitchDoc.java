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
 * 仅 OpenAPI 文档；页面价格开关（cart_page/order_page 仅 market_price；item_page 另有 member_price/svip_price；存储对象透传，默认结构见 envelope）。
 */
@Schema(name = "CompanysItemPricePageSwitch")
public class CompanysItemPricePageSwitchDoc {

	@Schema(description = "市场价显示", example = "true")
	public Object market_price;

	@Schema(description = "会员价显示（**item_page 才有**）", example = "false")
	public Object member_price;

	@Schema(description = "SVIP 价显示（**item_page 才有**）", example = "false")
	public Object svip_price;
}
