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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺推广分类树节点（whitelistPromoterCategoryNode）。
 * **区别 /category**：无 customize_page_id、无 is_main_category Boolean 覆写（白名单不含该键）；children 恒在（可空数组）。
 * 源行 fromListEntity 字符串标量；children ref 递归。
 */
@Schema(name = "GoodsFrontPromoterCategoryNode", description = "推广分类树节点（白名单 7 键 + 条件分润 3 键 + children）")
public class GoodsFrontPromoterCategoryNodeDoc {

	@Schema(description = "分类 id（字符串化）", example = "1")
	public String category_id;

	@Schema(description = "分类名（多语言覆盖）", example = "服装")
	public String category_name;

	@Schema(description = "分类层级（字符串化；null → 1）", example = "1")
	public String category_level;

	@Schema(description = "父分类 id（字符串化；null → 0）", example = "0")
	public String parent_id;

	@Schema(description = "分类图片（可 null）", nullable = true)
	public String image_url;

	@Schema(description = "树深度（根 0 逐级 +1）", example = "0")
	public Integer level;

	@Schema(description = "有无子分类（**条件**：仅单层源行携带；字符串 0/1）", example = "1")
	public String has_children;

	@Schema(description = "分润类型（**条件**：主类目三级有配置）", example = "0")
	public Integer profit_type;

	@Schema(description = "分润配置 profit（条件同上）", example = "")
	public String profit_conf_profit;

	@Schema(description = "分润配置推广分润（条件同上）", example = "")
	public String profit_conf_popularize_profit;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsFrontPromoterCategoryNode"))
	public java.util.List<Object> children;
}
