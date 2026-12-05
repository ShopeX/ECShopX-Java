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
 * 仅 OpenAPI 文档；item_params/item_spec 聚合组（WxappGoodsItemsFilterServiceImpl.flattenAttrMap；facet SQL attribute_type 分桶）。
 */
@Schema(name = "GoodsFrontFilterAttrGroup", description = "属性聚合组（3 固定键）")
public class GoodsFrontFilterAttrGroupDoc {

	@Schema(description = "属性 id", example = "20")
	public Long attribute_id;

	@Schema(description = "属性名（null → 空串）", example = "颜色")
	public String attribute_name;

	@Schema(description = "属性值行（attribute_value_id Long + attribute_value_name 字符串；按值 id 去重）")
	public java.util.List<GoodsFrontFilterAttrValueDoc> values;

	@Schema(name = "GoodsFrontFilterAttrValue", description = "属性值行（2 固定键）")
	public static class GoodsFrontFilterAttrValueDoc {

		@Schema(description = "属性值 id", example = "30")
		public Long attribute_value_id;

		@Schema(description = "属性值名（null → 空串）", example = "红色")
		public String attribute_value_name;
	}
}
