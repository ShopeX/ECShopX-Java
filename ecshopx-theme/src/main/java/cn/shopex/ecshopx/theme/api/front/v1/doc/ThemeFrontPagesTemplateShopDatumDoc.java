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
 * 仅 OpenAPI 文档；装修 shop/contentpart 组件的门店覆盖键
 * （DistributorBatchApiRowQueryService.loadForPagesTemplateDecoration 窄投影，**恒 5 键**，
 * 直接合并进配置行，其余键透传）。
 */
@Schema(name = "ThemeFrontPagesTemplateShopDatum", description = "装修门店元素（5 个服务端覆盖键 + 配置透传键）")
public class ThemeFrontPagesTemplateShopDatumDoc {

	@Schema(description = "门店 ID（配置透传，也是查询键）", example = "12")
	public Long distributor_id;

	@Schema(description = "门店名称（覆盖配置值）", example = "示例门店")
	public String name;

	@Schema(description = "门店 logo（覆盖配置值）", example = "https://cdn.example.com/shop/1.png")
	public String logo;

	@Schema(description = "门店名首字母（覆盖配置值）", example = "S")
	public String first_letter;

	@Schema(description = "是否自配送（覆盖配置值）", example = "0")
	public Integer is_self_delivery;
}
