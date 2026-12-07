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
 * 仅 OpenAPI 文档；data_type=pointsmall_items 分支的积分商城行
 * （PointsmallItemsAdminListService.toListRowMap，与后管积分商城列表行同源）+ **goods_store 汇总**。
 *
 * <p>该分支筛选：approve_status ∈ {onsale, only_show}、audit_status=approved，按 sort → item_id 倒序分页。
 */
@Schema(
		name = "ThemeFrontWidgetItemsPointsmallRow",
		allOf = {cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListNormalRowDoc.class},
		description = "积分商城商品行（后管列表行 + goods_store）")
public class ThemeFrontWidgetItemsPointsmallRowDoc {

	@Schema(
			description = "关联主商品库存合计（按 default_item_id 汇总 SUM(store)，无 → 0）",
			example = "100")
	public Integer goods_store;
}
