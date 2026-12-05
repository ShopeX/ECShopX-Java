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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；顶层 tagList 行（listFrontShowTagRows，front_show=1 标签 6 键；Redis 缓存透传）。
 */
@Schema(name = "DistributionShopListTopTagRow")
public class DistributionShopListTopTagRowDoc {

	@Schema(description = "标签 id")
	public Long tag_id;

	@Schema(description = "标签名")
	public String tag_name;

	@Schema(description = "标签颜色")
	public String tag_color;

	@Schema(description = "字体颜色")
	public String font_color;

	@Schema(description = "描述")
	public String description;

	@Schema(description = "图标")
	public String tag_icon;
}
