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
 * 仅 OpenAPI 文档；模板组件商品的 filter 回显（**键集随 data_type 分支**；sales 与空结果恒 []）。
 *
 * <p>各分支写入键（证据 PagesTemplateWidgetItemsService）：
 * main_category → main_category（叶子类目 ID，long）；category → category_id（**字符串**）；
 * items → goods_id（**字符串数组**）；items_group → goods_id（字符串数组，**按数值排序**；组内无商品 → []）；
 * distributor → distributor_id（long）；seckill → seckill_id（long）；group → group_id（原样字符串）；
 * price → start_price / end_price（**分**，条件键，取决于 data_value 数组长度）；
 * pointsmall_items → pointsmall_item_id（long 数组）。
 */
@Schema(name = "ThemeFrontWidgetItemsFilter", description = "filter 回显（条件键，按 data_type 分支；sales/空结果为 []）")
public class ThemeFrontWidgetItemsFilterDoc {

	@Schema(description = "**main_category 分支**：叶子主类目 ID", example = "12")
	public Long main_category;

	@Schema(description = "**category 分支**：叶子销售类目 ID（**字符串**）", example = "34")
	public String category_id;

	@Schema(description = "**items / items_group 分支**：商品 ID 字符串数组（items_group 按数值排序）", example = "[\"3001\"]")
	public List<String> goods_id;

	@Schema(description = "**distributor 分支**：门店 ID", example = "12")
	public Long distributor_id;

	@Schema(description = "**seckill 分支**：秒杀活动 ID", example = "8")
	public Long seckill_id;

	@Schema(description = "**group 分支**：拼团活动 ID（原样字符串回显）", example = "9")
	public String group_id;

	@Schema(description = "**price 分支条件键**：价格下限（**分**）", example = "1000")
	public Integer start_price;

	@Schema(description = "**price 分支条件键**：价格上限（**分**）", example = "5000")
	public Integer end_price;

	@Schema(description = "**pointsmall_items 分支**：积分商品 ID 数组", example = "[403]")
	public List<Long> pointsmall_item_id;
}
