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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；nearbyShop 组件 seletedTags 覆写后的门店标签行
 * （DistributorTagsListByIdsFieldOrderService.listOrdered，**恒 10 键**，front_show=1，按传入 tag_id 顺序）。
 */
@Schema(name = "ThemeFrontPagesTemplateDistributorTag", description = "门店标签行（10 键）")
public class ThemeFrontPagesTemplateDistributorTagDoc {

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "标签 ID", example = "5")
	public Long tag_id;

	@Schema(description = "标签名", example = "附近好店")
	public String tag_name;

	@Schema(description = "标签底色", example = "#FF6600")
	public String tag_color;

	@Schema(description = "字体色", example = "#FFFFFF")
	public String font_color;

	@Schema(description = "标签描述", example = "")
	public String description;

	@Schema(description = "标签图标", example = "")
	public String tag_icon;

	@Schema(description = "前台展示（**本端点只取 1**）", example = "1")
	public Integer front_show;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;
}
