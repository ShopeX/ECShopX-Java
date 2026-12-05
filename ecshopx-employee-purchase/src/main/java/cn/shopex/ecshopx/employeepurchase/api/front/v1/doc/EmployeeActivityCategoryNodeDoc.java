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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购活动商品分类树节点（Redis 缓存 employee_purchase_category:companyId_activityId）。
 * 证据：EmployeePurchaseActivityItemsCategoryRedisService.store → ItemsCategoryRowMaps.fromListEntity（25 平铺键，多数字符串化）
 * → ItemsCategoryTreeService.getTree(flat,0,0,true)（附加 level/children；category_level=3 节点移除 children）。
 * **本 store 路径不做**多语言覆盖 / 分润 3 键 / customize_page_name / 顶层 sort 数值化（与 admin 分类列表不同）；sort 恒字符串。
 * children 用 ref 递归（禁 Java 自引用类型）；isShowChildren=true → 非三级节点恒有 children（可为空数组）。
 */
@Schema(name = "EmployeeActivityCategoryNode", description = "活动分类树节点（25 平铺键 + level/children）")
public class EmployeeActivityCategoryNodeDoc {

		@Schema(description = "分类 id（字符串化）", example = "1")
		public String category_id;

		@Schema(description = "公司 id（字符串化）", example = "11")
		public String company_id;

		@Schema(description = "分类名（DB 原样，无多语言覆盖）", example = "服装")
		public String category_name;

		@Schema(description = "分类编码（可 null）", nullable = true)
		public String category_code;

		@Schema(description = "父分类 id（字符串化；null → 0）", example = "0")
		public String parent_id;

		@Schema(description = "分类层级（字符串化；null → 1）", example = "1")
		public String category_level;

		@Schema(description = "是否主类目（字符串化 1/0）", example = "1")
		public String is_main_category;

		@Schema(description = "前台显示（字符串化；null → 1）", example = "1")
		public String is_show_front;

		@Schema(description = "分类路径（null → 0）", example = "0")
		public String path;

		@Schema(description = "店铺 id（字符串化）", example = "0")
		public String distributor_id;

		@Schema(description = "排序（字符串化；null → 0；**本端点不数值化**）", example = "0")
		public String sort;

		@Schema(description = "商品参数（可 null）", nullable = true)
		public String goods_params;

		@Schema(description = "商品规格（可 null）", nullable = true)
		public String goods_spec;

		@Schema(description = "分类图片（可 null）", nullable = true)
		public String image_url;

		@Schema(description = "跨境税率（可 null）", nullable = true)
		public String crossborder_tax_rate;

		@Schema(description = "创建时间（秒，字符串化；null → 0）", example = "1767139200")
		public String created;

		@Schema(description = "更新时间（秒，字符串化；null → 0）", example = "0")
		public String updated;

		@Schema(description = "自定义页面 id（null→null；0 主类目→字符串 0，0 非主→null；否则字符串化）", example = "0", nullable = true)
		public Object customize_page_id;

		@Schema(description = "佣金比例（字符串化；null → 0）", example = "0")
		public String commission_ratio;

		@Schema(description = "淘宝分类 id（字符串化，可 null）", nullable = true)
		public String category_id_taobao;

		@Schema(description = "淘宝父分类 id（字符串化，可 null）", nullable = true)
		public String parent_id_taobao;

		@Schema(description = "淘宝分类信息（可 null）", nullable = true)
		public String taobao_category_info;

		@Schema(description = "发票税率 id（字符串化；null → null）", nullable = true)
		public String invoice_tax_rate_id;

		@Schema(description = "发票税率（可 null）", nullable = true)
		public String invoice_tax_rate;

		@Schema(description = "区域授权 id（字符串化）", example = "0")
		public String regionauth_id;

	@Schema(description = "树深度（getTree 附加，整数；根 0，逐级 +1）", example = "0")
	public Integer level;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/EmployeeActivityCategoryNode"))
	public java.util.List<Object> children;
}
