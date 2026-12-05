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
 * 仅 OpenAPI 文档；design_works 元素（KujialeDesignerWorksByItemIdPortImpl.listByItemId，kujiale_designer_works_item_rel 直出）。
 */
@Schema(name = "GoodsFrontDesignWorkRow", description = "设计关联行（6 固定键）")
public class GoodsFrontDesignWorkRowDoc {

	@Schema(description = "关联行 id", example = "1")
	public Long id;

	@Schema(description = "商品 SKU id", example = "101")
	public Long item_id;

	@Schema(description = "酷家乐设计 id", example = "D123")
	public String design_id;

	@Schema(description = "货号（可 null）", nullable = true)
	public String goods_bn;

	@Schema(description = "创建时间（秒，可 null）", example = "1767139200", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（秒，可 null）", nullable = true)
	public Integer updated;
}
