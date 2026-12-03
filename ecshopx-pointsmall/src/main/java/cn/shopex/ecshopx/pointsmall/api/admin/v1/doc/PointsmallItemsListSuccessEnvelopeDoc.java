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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；点商城商品列表成功信封（**标准 ApiResult**，ItemsController.getItemsList:322）。
 * data 恒 2 键 total_count（Long）/list；**行双分支**：is_sku=true（任一值 trim "true"）→ SKU 行 69 键
 * （item_id 过滤非空时转 default_item_id 且不分页全量）；否则主分支行 66 键（is_default=true 过滤，pageSize≤0 归 10，上限 2000）。
 * 排序 item_id DESC。**page/pageSize 控制器前置校验必填**（缺失/非整数/page<1 → BadRequest「获取商品列表出错.」+ fieldErrors，
 * **控制器局部 @ExceptionHandler 透出 errors 键**：{page:[validation.required|integer|min.numeric],pageSize:[...]}，
 * HTTP 200 + data.status_code=422）。
 * 过滤与导出端点同源（templates_id/regions_id/keywords/nospec/approve_status 分流/item_id/main_cat_id/category 树交集/
 * item_type 缺省 services/store_gt・lt/price_gt・lt→point/brand_id/item_bn 预查 default_item_id）；
 * **category 树空/交集空/item_bn 查无 → 空结果 {total_count:0,list:[]}**。
 * country_code：query 优先 → RequestLangTag（非 zh-CN）→ JWT country_code → zh-CN（item_name/brief/intro/类目名多语言）。
 * 副作用：只读 SELECT + 多语言查询；GET 不触发 @ShopLog。@Activated(routeAlias="pointsmall.goods.items.lists")。
 */
@Schema(name = "PointsmallItemsListSuccessEnvelope")
public class PointsmallItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PointsmallItemsListDataDoc data;

	@Schema(name = "PointsmallItemsListData")
	public static class PointsmallItemsListDataDoc {

		@Schema(description = "总条数（Long；SKU 全量分支为过滤总数）", example = "1")
		public Long total_count;

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema =
						@Schema(
								oneOf = {
									PointsmallItemsListNormalRowDoc.class,
									PointsmallItemsListSkuRowDoc.class
								}),
				arraySchema =
						@Schema(description = "商品行数组（主分支 66 键 / SKU 分支 69 键；无数据 []）"))
		public List<Object> list;
	}
}