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
 * 仅 OpenAPI 文档；select_tags_list 元素（buildSelectTagsListForFront：本页商品关联标签 front_show=1 去重）。
 */
@Schema(name = "GoodsFrontSelectTagRow", description = "列表命中标签行（12 固定键；按 tag_id 去重）")
public class GoodsFrontSelectTagRowDoc {

	@Schema(description = "关联商品 id", example = "101")
	public Long item_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "标签 id", example = "5")
	public Long tag_id;

	@Schema(description = "标签名（null → 空串）", example = "新品")
	public String tag_name;

	@Schema(description = "标签色（null → 空串）", example = "#FF0000")
	public String tag_color;

	@Schema(description = "字体色（null → 空串）", example = "#FFFFFF")
	public String font_color;

	@Schema(description = "描述（可 null）", nullable = true)
	public String description;

	@Schema(description = "店铺 id（null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "前台显示（**恒 1**：非 1 被过滤）", example = "1")
	public Integer front_show;

	@Schema(description = "标签排序（越大越靠前，null → 0）", example = "10")
	public Integer sort;

	@Schema(description = "标签图标（可 null）", nullable = true)
	public String tag_icon;

	@Schema(description = "创建时间（秒，可 null）", example = "1767139200", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（秒，可 null）", nullable = true)
	public Integer updated;
}
