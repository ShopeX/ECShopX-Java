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
 * 仅 OpenAPI 文档；更新商品标签成功行（{@code ItemsTagsRowMaps.toTagRowMap(existing)} 12 键）。
 * 证据：{@code ItemsTagsUpdateService.updateTag}——tag_name/tag_color/font_color/front_show 覆写为新值；
 * description 仅请求键存在时覆写（否则原值）；updated=当前 Unix 秒；created/distributor_id/tag_id 保留原值；
 * tag_icon 本端点不写入（返回原值，可 null）。
 * **无列表端点的 distributor_name/is_platform 富化，也无多语言覆盖**（多语言值写分片，主表行原样返回）。
 */
@Schema(name = "GoodsTagsUpdateRow", description = "更新后标签行（toTagRowMap 12 键；无列表富化键）")
public class GoodsTagsUpdateRowDoc {

	@Schema(description = "标签 ID（原值）", example = "1")
	public Long tag_id;

	@Schema(description = "公司 ID（原值）", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（原值，不更新；null → 0；0 平台标签）", example = "0")
	public Long distributor_id;

	@Schema(description = "标签名（trim 后新值）", example = "热销")
	public String tag_name;

	@Schema(description = "标签颜色（新值，原样存储）", example = "#ff1939")
	public String tag_color;

	@Schema(description = "字体颜色（新值，原样存储）", example = "#ffffff")
	public String font_color;

	@Schema(description = "描述（请求键存在 → 新值（可 null 清空）；否则原值）", nullable = true)
	public String description;

	@Schema(description = "标签图标（本端点不写入，返回原值，可 null）", nullable = true)
	public String tag_icon;

	@Schema(description = "前台显示（新值，0 否/1 是）", example = "1")
	public Integer front_show;

	@Schema(description = "排序（null → 0；越大越靠前，列表按 sort DESC, created DESC）", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒，原值）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，服务端当前时间）", example = "1700000100")
	public Integer updated;
}