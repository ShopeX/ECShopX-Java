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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；酷家乐渲染图关联商品详情行（{@code GoodsItemsDetailFacadeService.getDetailForH5Kujiale}）。
 * 与 goods 详情同源载荷：allOf 复用 {@link GoodsItemsDetailRowDoc}（基础 116 键 + 详情 46 键，kujiale 依赖 goods 可直接引用）；
 * **本路径无 wxapp 后置 16-28 步**（无活动/cur/promoter_price 等前台覆盖键）。
 * 分支：合成 jwt 仅 company_id（operator_type 空 → **branchA 店铺 merge 恒不触发**）；
 * operate_source=supplier 且 page_from 空 → supplier 核心（本类补 cross_border_tax）；否则 platform 核心。
 * attribute_ids（CSV/多值）→ item_params_list/item_spec_list；platform 分支 → tagList；spec 展示 → item_spec_desc；多语言/intro JSON 解析同 goods。
 */
@Schema(
		name = "KujialeFrontProductDetailRow",
		description = "渲染图关联商品详情（goods 详情同源；无 wxapp 前台覆盖键）",
		allOf = {GoodsItemsDetailRowDoc.class})
public class KujialeFrontProductDetailRowDoc {

	@Schema(description = "跨境税费（**supplier 分支恒 0**；platform 分支无本键）", example = "0")
	public Integer cross_border_tax;
}