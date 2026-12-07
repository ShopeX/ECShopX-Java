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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；模板详情 data 对象（list/config 恒在；tab_bar/tab_bar_lang 条件键）。
 * 顶层独立类：便于被 data 的 oneOf 引用并注册子 schema。
 */
@Schema(
		name = "ThemeFrontPagesTemplateDetailData",
		description = "模板装修数据（list/config 恒在；tab_bar/tab_bar_lang 条件键）")
public class ThemeFrontPagesTemplateDetailDataDoc {

	@Schema(
			description = "**条件键**：底部导航配置 JSON 字符串（非默认语种命中语言分表时为分表值；可 null）",
			example = "{\"list\":[{\"text\":\"首页\",\"pagePath\":\"/pages/index\"}]}")
	public String tab_bar;

	@Schema(
			description = "**条件键**：底部导航语言映射 {规范化语言标签: 分表值}（仅非默认语种且分表值非宽松空时出现）",
			example = "{\"en-US\":\"{\\\"list\\\":[]}\"}")
	public Map<String, Object> tab_bar_lang;

	@Schema(description = "装修组件行（sort_by → id 升序；无组件 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "组件行数组"),
			schema = @Schema(implementation = ThemeFrontPagesTemplateComponentDoc.class))
	public List<ThemeFrontPagesTemplateComponentDoc> list;

	@Schema(
			description = "组件 params 深拷贝数组（**仅 params 同时含 name 与 base 的组件**；经 templateFilter 处理）")
	@ArraySchema(
			arraySchema = @Schema(description = "params 副本"),
			schema = @Schema(implementation = ThemeFrontPagesTemplateParamsDoc.class))
	public List<ThemeFrontPagesTemplateParamsDoc> config;

	@Schema(description = "**形状占位，实际响应不含此键**：params.list 引用的 tab 形状", implementation = ThemeFrontPagesTemplateGridTabDoc.class)
	public ThemeFrontPagesTemplateGridTabDoc _gridTabShape;

	@Schema(description = "**形状占位，实际响应不含此键**：nearbyShop 的 seletedTags 元素形状", implementation = ThemeFrontPagesTemplateDistributorTagDoc.class)
	public ThemeFrontPagesTemplateDistributorTagDoc _distributorTagShape;

	@Schema(description = "**形状占位，实际响应不含此键**：shop/contentpart 门店行形状", implementation = ThemeFrontPagesTemplateShopDatumDoc.class)
	public ThemeFrontPagesTemplateShopDatumDoc _shopDatumShape;

	@Schema(description = "**形状占位，实际响应不含此键**：store 组件行形状", implementation = ThemeFrontPagesTemplateStoreDatumDoc.class)
	public ThemeFrontPagesTemplateStoreDatumDoc _storeDatumShape;

	@Schema(description = "**形状占位，实际响应不含此键**：store 的 seletedTags 元素形状", implementation = ThemeFrontPagesTemplateItemsTagDoc.class)
	public ThemeFrontPagesTemplateItemsTagDoc _itemsTagShape;
}
