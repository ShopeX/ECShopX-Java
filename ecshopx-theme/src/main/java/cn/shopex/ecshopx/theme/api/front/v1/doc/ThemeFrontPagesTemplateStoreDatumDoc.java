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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；装修 store 组件元素（applyStore：**name/logo 由门店行覆写**，
 * items 内商品按 mergeGoodsPresentation 富化并剔除查无者；其余键配置透传）。
 */
@Schema(name = "ThemeFrontPagesTemplateStoreDatum", description = "装修 store 元素（id/name/logo/items + 配置透传键）")
public class ThemeFrontPagesTemplateStoreDatumDoc {

	@Schema(description = "门店 ID（**配置里的 id 即 distributor_id**，查询键）", example = "12")
	public Long id;

	@Schema(description = "门店名（门店行 name，回落 distributorName；查无门店时保留配置原值）", example = "示例门店")
	public String name;

	@Schema(description = "门店 logo（门店行 logo，回落 distributorLogo；查无时保留原值）", example = "https://cdn.example.com/shop/1.png")
	public String logo;

	@Schema(description = "门店商品（**查无商品数据的元素被剔除**；非数组时保留配置原值）")
	@ArraySchema(
			arraySchema = @Schema(description = "商品元素"),
			schema = @Schema(ref = "#/components/schemas/ThemeFrontPagesTemplateGoodsDatum"))
	public List<Object> items;
}
