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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；满减满折详情的品牌行（MarketingActivityCatalogAccessImpl.itemsAttributeToRow:495-505，仅 attribute_type=brand，恒 7 键）。
 */
@Schema(name = "PromotionsMarketingInfoBrand")
public class PromotionsMarketingInfoBrandDoc {

	@Schema(description = "属性（品牌）ID", example = "1")
	public Long attribute_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "属性类型（brand）", example = "brand")
	public String attribute_type;

	@Schema(description = "品牌名", example = "示例品牌")
	public String attribute_name;

	@Schema(description = "备注（可 null）", example = "")
	public String attribute_memo;

	@Schema(description = "排序（可 null）", example = "0")
	public Integer attribute_sort;

	@Schema(description = "店铺 ID", example = "0")
	public Long shop_id;

}
