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
 * 仅 OpenAPI 文档；wxapp 子分类平铺行（ItemsCategoryRowMaps.fromListEntity 25 固定键，多数字符串化）。
 * 与树节点白名单不同：本行保留全部 DB 列（含 SMTP 无关的税/淘宝/佣金字段）；无 children/level/regionauth_name。
 */
@Schema(name = "GoodsFrontCategoryFlatRow", description = "分类平铺行（fromListEntity 25 键）")
public class GoodsFrontCategoryFlatRowDoc {

	@Schema(description = "分类 id（字符串化）", example = "2")
	public String category_id;

	@Schema(description = "公司 id（字符串化）", example = "11")
	public String company_id;

	@Schema(description = "分类名（country_code 多语言覆盖）", example = "上衣")
	public String category_name;

	@Schema(description = "分类编码（可 null）", nullable = true)
	public String category_code;

	@Schema(description = "父分类 id（字符串化；null → 0）", example = "1")
	public String parent_id;

	@Schema(description = "分类层级（字符串化；null → 1）", example = "2")
	public String category_level;

	@Schema(description = "是否主类目（字符串化 1/0；**本端点不覆写 Boolean**）", example = "0")
	public String is_main_category;

	@Schema(description = "前台显示（字符串化；null → 1）", example = "1")
	public String is_show_front;

	@Schema(description = "分类路径（null → 0）", example = "0,1")
	public String path;

	@Schema(description = "店铺 id（字符串化）", example = "0")
	public String distributor_id;

	@Schema(description = "排序（字符串化；null → 0）", example = "0")
	public String sort;

	@Schema(description = "商品参数（可 null）", nullable = true)
	public String goods_params;

	@Schema(description = "商品规格（可 null）", nullable = true)
	public String goods_spec;

	@Schema(description = "分类图片（可 null）", nullable = true)
	public String image_url;

	@Schema(description = "分类 SEO 标题（未配置为空串）", example = "")
	public String seo_title;

	@Schema(description = "分类 SEO 描述（未配置为空串）", example = "")
	public String seo_description;

	@Schema(description = "分类 SEO 关键词（未配置为空串）", example = "")
	public String seo_keywords;

	@Schema(description = "分类 URL 别名（恒在；未配置为空串 \"\"）", example = "sports-headphones")
	public String url_key;

	@Schema(description = "跨境税率（可 null）", nullable = true)
	public String crossborder_tax_rate;

	@Schema(description = "创建时间（秒，字符串化；null → 0）", example = "1767139200")
	public String created;

	@Schema(description = "更新时间（秒，字符串化；null → 0）", example = "0")
	public String updated;

	@Schema(description = "自定义页 id（formatCustomizePageId；本端点不做有效性归 0）", example = "0", nullable = true)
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
}
