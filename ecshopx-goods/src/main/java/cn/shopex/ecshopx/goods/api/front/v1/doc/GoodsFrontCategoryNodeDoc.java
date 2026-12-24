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
 * 仅 OpenAPI 文档；wxapp 商品分类树节点（ItemsCategoryQueryService.whitelistWxappCategoryNode 白名单裁剪）。
 * 恒有键：category_id/category_name/category_level/parent_id/is_main_category（Boolean 覆写）/level/children（白名单后恒在，可空数组）；
 * 条件键：image_url/customize_page_id（源行有才拷贝）；has_children（仅单层 only_top 源行有）；profit 3 键（主类目 + 三级节点有分润配置行）。
 * 源行 fromListEntity 字符串标量；children ref 递归（Java List<Object> 防自引用）。
 */
@Schema(name = "GoodsFrontCategoryNode", description = "wxapp 分类树节点（白名单 8 键 + 条件分润 3 键 + children）")
public class GoodsFrontCategoryNodeDoc {

	@Schema(description = "分类 id（fromListEntity 字符串化）", example = "1")
	public String category_id;

	@Schema(description = "分类名（country_code 多语言覆盖）", example = "服装")
	public String category_name;

	@Schema(description = "分类层级（字符串化；null → 1）", example = "1")
	public String category_level;

	@Schema(description = "父分类 id（字符串化；null → 0）", example = "0")
	public String parent_id;

	@Schema(description = "分类图片（DB 原样，可 null）", nullable = true)
	public String image_url;

	@Schema(description = "分类 URL 别名（恒在；未配置为空串 \"\"）", example = "sports-headphones")
	public String url_key;

	@Schema(description = "自定义页 id（顶层无效 id 归 0；formatCustomizePageId 语义）", example = "0", nullable = true)
	public Object customize_page_id;

	@Schema(description = "是否主类目（**覆写为 Boolean**：injectFrontCategoryListIsMainCategoryFlag 全树统一注入）", example = "false")
	public Boolean is_main_category;

	@Schema(description = "树深度（getTree 附加；根 0 逐级 +1）", example = "0")
	public Integer level;

	@Schema(description = "分润类型（**条件键**：主类目且三级节点有分润配置行）", example = "0")
	public Integer profit_type;

	@Schema(description = "分润配置 profit（条件键同上；缺省空串）", example = "")
	public String profit_conf_profit;

	@Schema(description = "分润配置推广分润（条件键同上；缺省空串）", example = "")
	public String profit_conf_popularize_profit;

	@Schema(description = "有无子分类（**条件键**：仅 only_top 单层源行携带；字符串 0/1）", example = "1")
	public String has_children;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsFrontCategoryNode"))
	public java.util.List<Object> children;
}
