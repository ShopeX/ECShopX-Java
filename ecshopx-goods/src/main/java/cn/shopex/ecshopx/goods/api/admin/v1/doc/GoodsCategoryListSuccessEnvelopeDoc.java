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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分类列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(tree)}，
 * ItemsCategoryController.getCategory）。**data 为分类树数组**（非分页对象），证据：
 * {@code ItemsCategoryQueryService.getCategory} → {@code ItemsCategoryRepository.lists}（sort 倒序 + created 升序，全量）
 * → {@code ItemsCategoryRowMaps.fromListEntity}（25 平铺键，多数字符串化）→ 多语言覆盖 category_name
 * → {@code ItemsCategoryTreeService.getTree}（附加 level/children；category_level=3 节点移除 children）
 * → is_main_category=1 时三级节点附加 profit_type/profit_conf_profit/profit_conf_popularize_profit（有分润配置行才出现）
 * → 顶层附加 customize_page_name 且 sort 规范为数值 → ignore_none=true 时移除无子节点（0/1/2 级）。
 * parent_id/category_level 任一传入 → 单层模式（getSingleLevelList，树根为传入 parent_id）。
 * 树节点 children 用 ref 递归（禁止 Java 自引用类型）。
 * @Activated(routeAlias="goods.category.lists")。
 */
@Schema(name = "GoodsCategoryListSuccessEnvelope")
public class GoodsCategoryListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(ref = "#/components/schemas/GoodsCategoryListNode"),
			arraySchema = @Schema(description = "分类树数组（顶层节点；无匹配 → []）"))
	public List<Object> data;

	@Schema(name = "GoodsCategoryListNode", description = "分类树节点（25 平铺键 + level/children；顶层另有 customize_page_name、数值 sort；主类目三级节点另有分润 3 键）")
	public static class GoodsCategoryListNodeDoc {

		@Schema(description = "分类 ID（字符串化）", example = "1")
		public String category_id;

		@Schema(description = "公司 ID（字符串化）", example = "1")
		public String company_id;

		@Schema(description = "分类名称（country_code 非默认语种时被多语言覆盖）", example = "服装")
		public String category_name;

		@Schema(description = "分类编码（可空）", nullable = true)
		public String category_code;

		@Schema(description = "父分类 ID（字符串化；null → \"0\"）", example = "0")
		public String parent_id;

		@Schema(description = "分类层级（字符串化；null → \"1\"）", example = "1")
		public String category_level;

		@Schema(description = "是否主类目（字符串化 \"1\"/\"0\"）", example = "0")
		public String is_main_category;

		@Schema(description = "前台是否显示（字符串化；null → \"1\"）", example = "1")
		public String is_show_front;

		@Schema(description = "分类路径（null → \"0\"）", example = "0")
		public String path;

		@Schema(description = "门店 ID（字符串化；standard 产品模型过滤 0）", example = "0")
		public String distributor_id;

		@Schema(description = "排序（子树字符串化；**顶层节点规范为数值**；null → 0）", example = "0")
		public Object sort;

		@Schema(description = "商品参数（可空）", nullable = true)
		public String goods_params;

		@Schema(description = "商品规格（可空）", nullable = true)
		public String goods_spec;

		@Schema(description = "分类图片（可空）", nullable = true)
		public String image_url;

		@Schema(description = "跨境税率（可空）", nullable = true)
		public String crossborder_tax_rate;

		@Schema(description = "创建时间（Unix 秒，字符串化；null → \"0\"）", example = "1764500000")
		public String created;

		@Schema(description = "更新时间（Unix 秒，字符串化；null → \"0\"）", example = "1764500000")
		public String updated;

		@Schema(description = "自定义页面 ID（格式化；主类目语义见 formatCustomizePageId）", example = "0")
		public Object customize_page_id;

		@Schema(description = "佣金比例（字符串化；null → \"0\"）", example = "0")
		public String commission_ratio;

		@Schema(description = "淘宝分类 ID（字符串化，可空）", nullable = true)
		public String category_id_taobao;

		@Schema(description = "淘宝父分类 ID（字符串化，可空）", nullable = true)
		public String parent_id_taobao;

		@Schema(description = "淘宝分类信息（可空）", nullable = true)
		public String taobao_category_info;

		@Schema(description = "发票税率 ID（字符串化；null → null）", nullable = true)
		public String invoice_tax_rate_id;

		@Schema(description = "发票税率（可空）", nullable = true)
		public String invoice_tax_rate;

		@Schema(description = "区域授权 ID（字符串化）", example = "0")
		public String regionauth_id;

		@Schema(description = "树深度（getTree 附加，整数；根为 0 或 category_level-1）", example = "0")
		public Integer level;

		@ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsCategoryListNode"),
				arraySchema = @Schema(description = "子分类节点数组（**category_level=3 节点无此键**；is_show=false 且非主类目且无子节点时亦移除）"))
		public List<Object> children;

		@Schema(description = "自定义页面名称（**仅顶层节点**；无匹配空串）", example = "")
		public String customize_page_name;

		@Schema(description = "分润类型（**仅 is_main_category=1 的三级节点且有分润配置行**；整数）", example = "0")
		public Integer profit_type;

		@Schema(description = "分润配置 profit（条件键，同上；字符串，缺省空串）", example = "")
		public String profit_conf_profit;

		@Schema(description = "分润配置 popularize_profit（条件键，同上；字符串，缺省空串）", example = "")
		public String profit_conf_popularize_profit;

		@Schema(description = "是否有子分类（**仅单层模式**；字符串 \"1\"/\"0\"）", example = "0")
		public String has_children;

		@Schema(description = "是否已设置商品自定义排序（**仅单层模式**；字符串 \"1\"/\"0\"；三级销售分类在 goods_category_item_sort 有记录为 \"1\")", example = "1")
		public String has_custom_sort;
	}
}