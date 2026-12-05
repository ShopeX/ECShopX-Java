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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；brand_list.list 元素（PointsmallFrontBrandListServiceImpl.toAttributeRow）。
 */
@Schema(name = "GoodsFrontBrandRow", description = "品牌行（6 固定键）")
public class GoodsFrontBrandRowDoc {

	@Schema(description = "品牌属性 id（字符串化；null → 空串）", example = "20")
	public String attribute_id;

	@Schema(description = "品牌名（null → 空串）", example = "示例品牌")
	public String attribute_name;

	@Schema(description = "排序", example = "0")
	public Integer attribute_sort;

	@Schema(description = "是否显示（DB 原样；null → 空串）", example = "1")
	public Object is_show;

	@Schema(description = "是否有图（DB 原样；null → 空串）", example = "0")
	public Object is_image;

	@Schema(description = "品牌图（null → 空串）", example = "")
	public String image_url;
}
