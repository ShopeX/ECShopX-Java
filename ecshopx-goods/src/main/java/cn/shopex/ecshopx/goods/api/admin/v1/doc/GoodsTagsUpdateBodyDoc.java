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
 * 仅 OpenAPI 文档；更新商品标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsTagsController.updateTags}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body，null → 空 map）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * distributor_id 取 JWT（null→0；非数字 → 包装 422「distributor_id 无效」），**不读请求 distributor_id**。
 * validateUpdateTagParams：tag_id null/非数字 → 包装 422「tagId不能为空」；tag_name null/空白 →「标签名称不能为空」；
 * tag_color null/空白 →「标签颜色」；font_color null/空白 →「标签字体颜色」；front_show null 或非整数 0/1・非字符串 "0"/"1" →「前台显示类型错误」。
 * {@code ItemsTagsUpdateService.updateTag}（事务）：行不存在 →「标签不存在」；他公司 →「未查询到更新数据」；
 * JWT distributor_id≠0 且行 distributor_id 不一致 →「没有权限编辑该标签」；同公司+同行店铺同名（排除自身）→「标签名称不能重复」；
 * description 仅键存在时更新（null → 清空）；front_show Number→intValue、字符串 "1"→1 其余 0；update 影响 0 行 →「未查询到更新数据」；
 * tag_name/description 键存在时按 country_code（RequestCountryCode.resolve，merged 优先，回落 query/Accept-Language，缺省 zh-CN）upsert 多语言分片。
 * tag_id/distributor_id/created 不更新；tag_icon 本端点不读取。
 */
@Schema(
		name = "GoodsTagsUpdateBody",
		description = "更新商品标签请求体（tag_id/tag_name/tag_color/font_color/front_show 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsTagsUpdateBodyDoc {

	@Schema(
			description = "标签 ID（必填；整数或数字串；null/非数字 → 包装 422「tagId不能为空」；行不存在 →「标签不存在」；他公司 →「未查询到更新数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object tag_id;

	@Schema(
			description = "标签名（必填；trim；null/空白 → 包装 422「标签名称不能为空」；同公司+同行店铺同名（排除自身）→ 包装 422「标签名称不能重复」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "热销")
	public String tag_name;

	@Schema(
			description = "标签颜色（必填；原样存储不 trim；null/空白 → 包装 422「标签颜色」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "#ff1939")
	public String tag_color;

	@Schema(
			description = "字体颜色（必填；原样存储不 trim；null/空白 → 包装 422「标签字体颜色」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "#ffffff")
	public String font_color;

	@Schema(
			description = "前台显示（必填；仅整数 0/1 或字符串 \"0\"/\"1\"；null/其他值 → 包装 422「前台显示类型错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object front_show;

	@Schema(
			description = "描述（可选；**仅键存在时更新**：null → 清空，缺省键保留原值；键存在时随 country_code 写多语言分片）",
			nullable = true)
	public String description;

	@Schema(
			description = "语言标签（可选；merged 优先，回落 query country_code/Accept-Language；非法/缺省回落 zh-CN；决定多语言分片写入语种）",
			example = "zh-CN")
	public String country_code;
}