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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加/更新图片分类请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.editImageCat}（:324-348）merged(query+body，body 覆盖) 后 remove("company_id")；
 * {@code UploadImagesService.editImageCat}（:253-394）：image_cat_name 必填 ≤20 字符；
 * parent_id 键存在且 null → null（更新过滤 IS NULL / 新建归 0），空白 → 422「父级分类格式不正确」，有限整数（禁小数）；
 * sort 键存在非 null → 严格整数（422「排序必须是整数」），仅非 0 时生效（新建缺省 0）；
 * image_cat_id 非 0 long → **更新模式**（非法 → 422「分类ID格式不正确」；0/空白/缺失 → 新建）；
 * image_type 仅新建时读取（trim 非空白入库）。
 * supplier_id/merchant_id 由 JWT operator_type 决定；distributor_id 新建固定 0。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierImageCatEditBody",
		description = "添加/更新图片分类请求体（image_cat_name 必填；image_cat_id 非 0 走更新，否则新建）")
public class EspierImageCatEditBodyDoc {

	@Schema(
			description = "分类名称（必填；trim 后非空白且 ≤20 字符，否则 422「文件夹名称必填」/「文件夹名称不能超过20个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "商品图")
	public String image_cat_name;

	@Schema(
			description = "分类 ID（可选；非 0 long → 更新模式，行按 id+company_id+parent_id 过滤匹配，不存在 → 422「分类Id为{id}不存在」；"
					+ "非法 → 422「分类ID格式不正确」；0/空白/缺失 → 新建）",
			example = "1")
	public Long image_cat_id;

	@Schema(
			description = "父分类 ID（可选；键存在且 null → 更新时按 parent_id IS NULL 过滤、新建归 0；空白 → 422「父级分类格式不正确」；"
					+ "有限整数禁小数；新建非 0 时父分类必须存在，否则 422「父分类id为{id}不存在」；键缺失 → 更新不改父级且按 IS NULL 过滤）",
			example = "0")
	public Long parent_id;

	@Schema(
			description = "排序（可选；键存在非 null 时须为严格整数，否则 422「排序必须是整数」；仅非 0 值生效，新建缺省 0）",
			example = "1")
	public Long sort;

	@Schema(
			description = "图片类型（可选；仅新建时读取，trim 非空白入库；如 item 商品）",
			example = "item")
	public String image_type;
}