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
 * 仅 OpenAPI 文档；满减满折详情的商品标签行（MarketingActivityCatalogAccessImpl.itemsTagToRow:470-493，恒 13 键）。
 * distributor_id>0 → distributor_name=店铺名/空串、is_platform=false；否则 distributor_name=平台、is_platform=true。
 */
@Schema(name = "PromotionsMarketingInfoTag")
public class PromotionsMarketingInfoTagDoc {

	@Schema(description = "标签 ID", example = "1")
	public Long tag_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "标签名", example = "热销")
	public String tag_name;

	@Schema(description = "标签色（可 null）", example = "")
	public String tag_color;

	@Schema(description = "店铺 ID（0=平台）", example = "0")
	public Long distributor_id;

	@Schema(description = "字体色（可 null）", example = "")
	public String font_color;

	@Schema(description = "描述（可 null）", example = "")
	public String description;

	@Schema(description = "图标（可 null）", example = "")
	public String tag_icon;

	@Schema(description = "前台展示（可 null）", example = "1")
	public Integer front_show;

	@Schema(description = "创建时间（可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "店铺名（平台标签恒「平台」）", example = "平台")
	public String distributor_name;

	@Schema(description = "是否平台标签", example = "true")
	public Boolean is_platform;

}
