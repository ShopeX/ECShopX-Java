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
 * 仅 OpenAPI 文档；店铺热门关键词行（GoodsKeywordsQueryService.toRow，keywords 表 id ASC）。
 */
@Schema(name = "GoodsFrontKeywordRow", description = "关键词行（4 固定键）")
public class GoodsFrontKeywordRowDoc {

	@Schema(description = "关键词行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "关键词（可 null）", example = "口罩", nullable = true)
	public String content;
}
