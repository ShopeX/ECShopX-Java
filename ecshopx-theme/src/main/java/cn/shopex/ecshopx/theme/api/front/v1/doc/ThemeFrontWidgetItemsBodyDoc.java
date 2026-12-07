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
 * 仅 OpenAPI 文档；模板组件商品响应（**非 ApiResult：控制器直接返回 {data,filter,goodsSort}，无 code/msg**，
 * theme front PagesTemplateController.getWidgetItems → PagesTemplateWidgetItemsService.getWidgetItems）。
 *
 * <p>data：goods 分支为商品行数组（见 ThemeFrontWidgetItemsGoodsRow）；
 * **pointsmall_items 分支为积分商城行数组**（见 ThemeFrontWidgetItemsPointsmallRow）。
 *
 * <p>filter：sales 与所有空结果分支恒 **[]**；否则为回显对象（键按分支，见 ThemeFrontWidgetItemsFilter）。
 * goodsSort：**sales → 1，其余恒 null**。
 *
 * <p>空结果分支：data_type 未知；非 sales 且 data_value 空/全 0；seckill 活动查无/已结束/无关联商品；
 * pointsmall 无有效 ID。
 *
 * <p>**分页**：page_size 生效值 = pageSize 覆盖值否则 num；**goods 分支上限截断 50**（facade 层），
 * pointsmall 分支不截断。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ThemeFrontWidgetItemsBody",
		description = "模板组件商品响应（裸 {data,filter,goodsSort}，无 code/msg）")
public class ThemeFrontWidgetItemsBodyDoc {

	@Schema(description = "商品行数组（goods 分支或 pointsmall 分支；空结果 []）")
	@ArraySchema(
			arraySchema = @Schema(description = "商品行（两种分支形状见描述）"),
			schema = @Schema(implementation = ThemeFrontWidgetItemsGoodsRowDoc.class))
	public List<Object> data;

	@Schema(
			description = "过滤回显（**sales 与空结果恒 []**；否则对象，键按 data_type 分支）",
			oneOf = {ThemeFrontWidgetItemsFilterDoc.class, List.class})
	public Object filter;

	@Schema(description = "排序标记（**sales=1，其余 null**）", example = "1", nullable = true)
	public Integer goodsSort;

	@Schema(description = "**形状占位，实际响应不含此键**：pointsmall_items 分支的行形状", implementation = ThemeFrontWidgetItemsPointsmallRowDoc.class)
	public ThemeFrontWidgetItemsPointsmallRowDoc _pointsmallRowShape;
}
