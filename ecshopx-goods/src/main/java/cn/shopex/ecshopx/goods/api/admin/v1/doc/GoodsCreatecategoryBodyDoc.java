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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；平面创建分类请求体（{@code @FlexibleBody Map}，required；JSON 或 form/query 参数通道，
 * Activated 选店 distributor_id 属性注入）。证据：{@code ItemsCategoryController.createClassification} +
 * {@code validateCreateClassificationBody} + {@code ItemsCategoryClassificationService.createClassification/buildEntityForInsert}。
 * category_name/sort 必填；parent_id 键存在 → 创建子分类（父级须存在），缺失 → 创建根分类（level=1）；
 * 同公司+同父级+同名称+同 is_main_category+同 distributor_id 重复 → 422「分类名称已存在」。
 */
@Schema(
		name = "GoodsCreatecategoryBody",
		description = "平面创建分类请求体（category_name/sort 必填；parent_id 键存在与否决定根/子分类）")
public class GoodsCreatecategoryBodyDoc {

	@Schema(description = "分类名称（必填；trim 后非空白，否则真实 422「分类名称必填」；本接口无长度上限校验）", example = "服装")
	public String category_name;

	@Schema(
			description = "排序（必填；键须存在且非 null；≥0 整数或数字字符串，否则真实 422「排序必须大于等于0」）",
			example = "0")
	public Object sort;

	@Schema(
			description =
					"父级分类 ID（可选；**键存在**即创建子分类：须 ≥0 整数（否则 422「父级ID必须大于等于0」）且父级存在"
							+ "（否则 422「父级分类不存在」）；键缺失 → 创建根分类（parent_id=0，level=1）",
			example = "0")
	public Object parent_id;

	@Schema(
			description = "是否主类目（可选；true/非 0 数字/\"1\"/\"true\" → 主类目，写库 distributor_id 恒 0；缺省 false）",
			example = "false")
	public Object is_main_category;

	@Schema(description = "分类编码（可选；trim 存储，缺省 \"\"）", example = "")
	public String category_code;

	@Schema(description = "是否前台显示（可选；仅键存在时生效；整数，null/解析失败回落 1）", example = "1")
	public Object is_show_front;

	@Schema(
			description = "商品参数（可选；JSON 值或字符串，序列化为字符串存储；序列化失败 → 真实 422「goods 参数序列化失败」）",
			example = "")
	public Object goods_params;

	@Schema(description = "商品规格（可选；JSON 值或字符串，序列化存储；失败文案同 goods_params）", example = "")
	public Object goods_spec;

	@Schema(description = "分类图片 URL（可选；非 null 时 toString 存储）", example = "")
	public String image_url;

	@Schema(description = "淘宝分类 ID（可选；long，null/解析失败 → 0）", example = "0")
	public Object category_id_taobao;

	@Schema(description = "淘宝父分类 ID（可选；long，null/解析失败 → 0）", example = "0")
	public Object parent_id_taobao;

	@Schema(description = "淘宝分类信息（可选；JSON 值或字符串，序列化存储）", example = "")
	public Object taobao_category_info;

	@Schema(description = "自定义页面 ID（可选；null/空白串归 0；long，解析失败 → 0）", example = "0")
	public Object customize_page_id;

	@Schema(description = "分类 SEO 标题（可选；仅销售分类生效，最长 255 字符，同步当前语种多语言切片）", example = "")
	public String seo_title;

	@Schema(description = "分类 SEO 描述（可选；仅销售分类生效，最长 1000 字符，同步当前语种多语言切片）", example = "")
	public String seo_description;

	@Schema(description = "分类 SEO 关键词（可选；仅销售分类生效，最长 500 字符，同步当前语种多语言切片）", example = "")
	public String seo_keywords;

	@Schema(description = "分类 URL Handle（可选；仅销售分类生效，^[a-z0-9]+(?:-[a-z0-9]+)*$ 最长 128 字符，同公司同店铺唯一）", example = "bone-conduction")
	public String url_key;

	@Schema(
			description = "语言标签（可选；**body 键优先于 query country_code**，再回落 Accept-Language/缺省 zh-CN；多语言分类名存储语种）",
			example = "zh-CN")
	public String country_code;
}