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
 * 仅 OpenAPI 文档；更新分类请求体（{@code @FlexibleBody Map} required；JSON body 或 form 双通道）。
 * 证据：{@code ItemsCategoryController.updateCategory}：payload=body（resolver 非 JSON 时取 form 映射）；
 * country_code query 优先、body 兜底（resolveCountryCode）。
 * {@code ItemsCategoryUpdateService.updateCategory} 白名单差量（applyFlatFieldsToWrapper + goods 字段）：
 * category_name（trim + 当前语种切片 upsert）、sort（非数字 → 422「排序必须大于等于0」）、image_url（非 null 才写）、
 * is_show_front（非数字缺省 1）、category_code（空白 → ""）、is_main_category（Boolean 归一）、
 * parent_id（null/非数字/<0 → 422「父级ID必须大于等于0」）、taobao_category_info（JSON 串化）、
 * category_id_taobao/parent_id_taobao/customize_page_id（非数字 → 0）、
 * goods_spec/goods_params（truthy 才处理：JSON 字符串/结构解码，移除已关联商品的属性 → 422「分类下存在商品已关联拟移除的属性」；
 * JSON 非法 → 400「JSON 格式错误」/「{field} JSON 无法解析」/「{field} 序列化失败」）。
 * 行不存在 → 422「更新的分类不存在」。本 Controller 无类级 @DingoResponse：BadRequest → 真实 400、Resource → 真实 422。
 */
@Schema(
		name = "GoodsCategoryUpdateBody",
		description = "更新分类请求体（白名单差量：键存在才更新；goods_spec/goods_params truthy 才处理）")
public class GoodsCategoryUpdateBodyDoc {

	@Schema(description = "分类名称（可选差量；trim；同时 upsert 当前语种多语言切片）", example = "服装")
	public String category_name;

	@Schema(description = "排序（可选差量；须可解析为 long，非数字 → 真实 422「排序必须大于等于0」）", example = "0")
	public Object sort;

	@Schema(description = "分类图片（可选差量；null 不写入）", example = "")
	public String image_url;

	@Schema(description = "前台是否显示（可选差量；整数，非数字缺省 1）", example = "1")
	public Object is_show_front;

	@Schema(description = "分类编码（可选差量；空白 → 空串）", example = "")
	public String category_code;

	@Schema(description = "是否主类目（可选差量；Boolean 归一，null → false）", example = "false")
	public Object is_main_category;

	@Schema(description = "父分类 ID（可选差量；null/非数字/<0 → 真实 422「父级ID必须大于等于0」）", example = "0")
	public Object parent_id;

	@Schema(description = "淘宝分类信息（可选差量；任意 JSON，串化存储）")
	public Object taobao_category_info;

	@Schema(description = "淘宝分类 ID（可选差量；非数字 → 0）", example = "0")
	public Object category_id_taobao;

	@Schema(description = "淘宝父分类 ID（可选差量；非数字 → 0）", example = "0")
	public Object parent_id_taobao;

	@Schema(description = "自定义页面 ID（可选差量；非数字 → 0）", example = "0")
	public Object customize_page_id;

	@Schema(
			description = "商品规格（可选；truthy 才处理：JSON 字符串或数组/结构；与旧值差量移除属性时若已关联商品 → "
					+ "真实 422「分类下存在商品已关联拟移除的属性」；JSON 非法 → 真实 400）")
	public Object goods_spec;

	@Schema(description = "商品参数（可选；语义同 goods_spec）")
	public Object goods_params;

	@Schema(description = "分类 SEO 标题（可选差量；仅销售分类生效，最长 255 字符；同步当前语种多语言切片，空串清空）", example = "")
	public String seo_title;

	@Schema(description = "分类 SEO 描述（可选差量；仅销售分类生效，最长 1000 字符；同步当前语种多语言切片，空串清空）", example = "")
	public String seo_description;

	@Schema(description = "分类 SEO 关键词（可选差量；仅销售分类生效，最长 500 字符；同步当前语种多语言切片，空串清空）", example = "")
	public String seo_keywords;

	@Schema(description = "分类 URL Handle（可选差量；仅销售分类生效，^[a-z0-9]+(?:-[a-z0-9]+)*$ 最长 128 字符，同公司同店铺唯一，空串清空为 NULL）", example = "bone-conduction")
	public String url_key;

	@Schema(description = "语言标签（可选；query country_code 优先，本键兜底；多语言切片语种）", example = "zh-CN")
	public String country_code;
}