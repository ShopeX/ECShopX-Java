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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品标签详情行（{@code ItemsTagsRowMaps.toTagRowMap(entity)} 12 键，主表原值）。
 * 证据：{@code ItemsTagsQueryService.getTagInfoByTagId}——selectById 命中且 company_id 一致时返回主表行；
 * **无多语言覆盖，也无列表端点的 distributor_name/is_platform 富化**。
 * distributor_id null→0、front_show null→0、created/updated null→0（toTagRowMap 回落）。
 */
@Schema(name = "GoodsTagsDetailRow", description = "标签详情行（toTagRowMap 12 键，主表原值；无富化/多语言覆盖）")
public class GoodsTagsDetailRowDoc {

	@Schema(description = "标签 ID", example = "1")
	public Long tag_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（null → 0；0 平台标签）", example = "0")
	public Long distributor_id;

	@Schema(description = "标签名（主表原值）", example = "热销")
	public String tag_name;

	@Schema(description = "标签颜色", example = "#ff1939")
	public String tag_color;

	@Schema(description = "字体颜色", example = "#ffffff")
	public String font_color;

	@Schema(description = "描述（可 null）", nullable = true)
	public String description;

	@Schema(description = "标签图标（可 null）", nullable = true)
	public String tag_icon;

	@Schema(description = "前台显示（null → 0；0 否/1 是）", example = "1")
	public Integer front_show;

	@Schema(description = "排序（null → 0；越大越靠前，列表按 sort DESC, created DESC）", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒，null → 0）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，null → 0）", example = "1700000000")
	public Integer updated;
}