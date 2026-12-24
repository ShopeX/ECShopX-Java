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
 * 仅 OpenAPI 文档；商品标签列表行。
 * 证据：{@code ItemsTagsRowMaps.toTagRowMap}（items_tags 12 键；distributor_id null→0、front_show null→0、created/updated null→0）
 * + {@code ItemsTagsQueryService.getTagsList}：{@code ItemsTagsMultiLangApplier.applyListLangForTags}
 * 按 country_code（缺省 zh-CN）多语言分片覆盖 tag_name/description（仅非空值）；
 * total>0 时逐行附 distributor_name（distributor_id>0 且查到店铺名 → 店铺名 + is_platform=false；否则 "平台" + is_platform=true）与 goods_count（items_rel_tags 已关联商品数，无关联为 0）。
 * 排序 sort DESC、created DESC（{@code ItemsTagsRepository.selectPageByFilter}）。
 */
@Schema(name = "GoodsTagsListRow", description = "商品标签行（toTagRowMap 12 键 + 多语言覆盖 + distributor_name/is_platform/goods_count 富化）")
public class GoodsTagsListRowDoc {

	@Schema(description = "标签 ID", example = "1")
	public Long tag_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（null → 0；0 平台标签）", example = "0")
	public Long distributor_id;

	@Schema(description = "标签名（多语言分片非空值按请求语种覆盖）", example = "热销")
	public String tag_name;

	@Schema(description = "标签颜色（缺省 #ff1939）", example = "#ff1939")
	public String tag_color;

	@Schema(description = "字体颜色（缺省 #ffffff）", example = "#ffffff")
	public String font_color;

	@Schema(description = "描述（可 null；多语言分片非空值按请求语种覆盖）", nullable = true)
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

	@Schema(description = "店铺名（富化键：distributor_id>0 且查到名称 → 店铺名；否则 \"平台\"）", example = "平台")
	public String distributor_name;

	@Schema(description = "是否平台标签（富化键：查到店铺名 false；否则 true）", example = "true")
	public Boolean is_platform;

	@Schema(description = "已关联商品数量（items_rel_tags 按 company_id+tag_id 统计，无关联为 0；点击查看时调 GET /api/v1/goods/tag/{tag_id}/items）", example = "12")
	public Long goods_count;
}