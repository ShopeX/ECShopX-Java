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
 * 仅 OpenAPI 文档；wxapp 商品分类信息节点（ItemsCategoryQueryService.formatWxappCategoryInfo 白名单，9 固定键）。
 * **仅有非空子列表才输出 children**（区别列表端点恒 children）；category_level 有效值优先否则树 level（null → 字符串 0）；customize_page_id null → 字符串 0。
 * 无子分类（subtree 仅自身）→ 单条 9 键；有子 → 以本分类为根的子树（distributor_id>0 过滤子树）。children ref 递归。
 */
@Schema(name = "GoodsFrontCategoryInfoNode", description = "分类详情节点（9 固定键 + 条件 children）")
public class GoodsFrontCategoryInfoNodeDoc {

	@Schema(description = "分类 id（字符串化）", example = "1")
	public String category_id;

	@Schema(description = "分类名（country_code 多语言覆盖）", example = "服装")
	public String category_name;

	@Schema(description = "层级（category_level 有效值优先，否则树 level，null → 字符串 0）", example = "1")
	public Object category_level;

	@Schema(description = "父分类 id（字符串化；null → 0）", example = "0")
	public String parent_id;

	@Schema(description = "分类路径（null → 0）", example = "0")
	public String path;

	@Schema(description = "排序（字符串化；null → 0）", example = "0")
	public String sort;

	@Schema(description = "分类图片（可 null）", nullable = true)
	public String image_url;

	@Schema(description = "分类 SEO 标题（按 country_code 覆盖；未配置为空串）", example = "")
	public String seo_title;

	@Schema(description = "分类 SEO 描述（按 country_code 覆盖；未配置为空串）", example = "")
	public String seo_description;

	@Schema(description = "分类 SEO 关键词（按 country_code 覆盖；未配置为空串）", example = "")
	public String seo_keywords;

	@Schema(description = "分类 URL 别名（恒在；未配置为空串 \"\"）", example = "bone-conduction")
	public String url_key;

	@Schema(description = "店铺 id（字符串化）", example = "0")
	public String distributor_id;

	@Schema(description = "自定义页 id（null → 字符串 0）", example = "0")
	public Object customize_page_id;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsFrontCategoryInfoNode"))
	public java.util.List<Object> children;
}
