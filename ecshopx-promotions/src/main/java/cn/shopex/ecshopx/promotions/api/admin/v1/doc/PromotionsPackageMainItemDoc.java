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
 * 仅 OpenAPI 文档；组合商品详情 main_items 行（PackagePromotionInfoService，恒 5 键）。
 * 来自 package_main_item rel（main_item_id ASC LIMIT 1000）+ SKU 目录行富化。
 */
@Schema(name = "PromotionsPackageMainItem")
public class PromotionsPackageMainItemDoc {

	@Schema(description = "主商品 SKU ID", example = "101")
	public Long item_id;

	@Schema(description = "商品名（SKU 目录 item_name；可 null）", example = "口罩")
	public String item_title;

	@Schema(description = "主商品价格（分；rel.main_item_price，null → 0）", example = "9900")
	public Integer item_price;

	@Schema(description = "商品类型（SKU item_type；空白 → services）", example = "normal")
	public String item_type;

	@Schema(description = "规格描述（SKU item_spec_desc；null → \"\"）", example = "红色 L")
	public String item_spec_desc;
}