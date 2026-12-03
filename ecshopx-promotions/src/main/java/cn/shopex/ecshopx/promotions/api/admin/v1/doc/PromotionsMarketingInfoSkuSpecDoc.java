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
 * 仅 OpenAPI 文档；SKU 行 item_spec 元素（ItemsRelAttrValuesQueryService:143-152，恒 8 键）。
 */
@Schema(name = "PromotionsMarketingInfoSkuSpec")
public class PromotionsMarketingInfoSkuSpecDoc {

	@Schema(description = "SKU ID", example = "101")
	public Long item_id;

	@Schema(description = "规格属性 ID", example = "1")
	public Long spec_id;

	@Schema(description = "规格值 ID", example = "1")
	public Long spec_value_id;

	@Schema(description = "规格名（缺省空串）", example = "颜色")
	public String spec_name;

	@Schema(description = "自定义值名（可 null）", example = "null")
	public String spec_custom_value_name;

	@Schema(description = "规格值名", example = "红")
	public String spec_value_name;

	@Schema(description = "商品图数组", example = "")
	public java.util.List<Object> item_image_url;

	@Schema(description = "规格图（数组或字符串）", example = "")
	public Object spec_image_url;

}
