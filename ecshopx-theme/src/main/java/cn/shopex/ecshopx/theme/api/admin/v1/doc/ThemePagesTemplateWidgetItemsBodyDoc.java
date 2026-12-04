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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板组件商品响应（**非 ApiResult：控制器直接返回 {data,filter,goodsSort}，无 code/msg 包装**）。
 * data=商品行数组：**复用 goods 模块 GoodsItemsListRowDoc（GoodsItemsListRowMapper.toRow 全量键+驼峰镜像）**，
 * 叠加富化：多语言 item_name/brief/intro、type_labels、药品数据、店铺库存/展示、促销 enrichment、
 * e_activity_id>0 时企业购活动价覆盖、seckill 分支每行追加 activity_start_time/activity_end_time、company_id 兜底；
 * pointsmall_items 分支为积分商城行（PointsmallItemsAdminListService.toListRowMap + goods_store 汇总）。
 * filter：sales/空结果 → []；否则回显对象（main_category/category_id/goods_id/seckill_id/group_id/pointsmall_item_id 等按分支）；
 * goodsSort：sales → 1，其余 null。
 * data_type 未知或非 sales 且 data_value 空/0 → 空结果 {data:[],filter:[],goodsSort:null}。
 * @Activated(routeAlias="pagestemplate.widget.items")；类级 @ShopLog。
 */
@Schema(name = "ThemePagesTemplateWidgetItemsBody")
public class ThemePagesTemplateWidgetItemsBodyDoc {

	@Schema(description = "商品行数组（goods 标准行全量键+富化，见类说明；空结果 []）")
	public java.util.List<cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsListRowDoc> data;

	@Schema(description = "过滤回显（sales/空结果 []；否则对象，键按 data_type 分支）",
			example = "{\"goods_id\":[\"3001\"]}")
	public Object filter;

	@Schema(description = "排序标记（sales=1；其余 null）", example = "1", nullable = true)
	public Integer goodsSort;
}
