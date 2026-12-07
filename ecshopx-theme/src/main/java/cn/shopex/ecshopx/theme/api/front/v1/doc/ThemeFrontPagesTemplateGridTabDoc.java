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
 * 仅 OpenAPI 文档；goodsGridTab 组件的单个 tab（applyGoodsGridTabSlice：
 * **more/goodsList 为服务端写入键**，tab 其余键（如标题）配置透传）。
 *
 * <p>more = (page-1)*page_size + 本页条数 &lt; 全量条数；goodsList 为分页切片后富化的商品数组。
 */
@Schema(name = "ThemeFrontPagesTemplateGridTab", description = "goodsGridTab 单 tab（more/goodsList + 配置透传键）")
public class ThemeFrontPagesTemplateGridTabDoc {

	@Schema(description = "是否还有更多（分页切片后计算）", example = "true")
	public Boolean more;

	@Schema(description = "本 tab 商品（分页切片 + 富化；查无商品数据的元素被剔除）")
	@ArraySchema(
			arraySchema = @Schema(description = "商品元素"),
			schema = @Schema(ref = "#/components/schemas/ThemeFrontPagesTemplateGoodsDatum"))
	public List<Object> goodsList;
}
