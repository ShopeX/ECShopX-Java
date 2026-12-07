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
 * 仅 OpenAPI 文档；模板组件商品的商品行（**复用 goods 前台列表行契约** GoodsFrontItemsListRow
 * = allOf GoodsItemsListRow 全量键 + 前台覆盖/条件键）。
 *
 * <p>本端点在基础行上再叠加：**company_id 兜底**、会员价（claims user_id）、促销 enrichment、
 * e_activity_id&gt;0 时企业购活动价覆盖、**seckill 分支追加 activity_start_time / activity_end_time**。
 *
 * <p>与 /wxapp/items/list 的差异：本端点**不写 cart_num / is_fav / distributor_info**（未走那条链），
 * 这些键是否出现取决于基础行与 enrichment。
 */
@Schema(
		name = "ThemeFrontWidgetItemsGoodsRow",
		allOf = {cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontItemsListRowDoc.class},
		description = "组件商品行（goods 前台列表行 + 本端点追加键）")
public class ThemeFrontWidgetItemsGoodsRowDoc {

	@Schema(description = "公司 ID（**行内缺失或 null 时兜底为当前公司**）", example = "38")
	public Long company_id;

	@Schema(
			description = "**条件键（data_type=seckill 且有命中）**：秒杀活动开始时间（Unix 秒；活动列为 null → 0）",
			example = "1765296000")
	public Integer activity_start_time;

	@Schema(
			description = "**条件键（data_type=seckill 且有命中）**：秒杀活动结束时间（Unix 秒；活动列为 null → 0）",
			example = "1765555200")
	public Integer activity_end_time;
}
