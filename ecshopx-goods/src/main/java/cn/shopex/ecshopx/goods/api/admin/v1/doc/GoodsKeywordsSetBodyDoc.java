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
 * 仅 OpenAPI 文档；设置关键词请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setKeywords}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；validateKeywordsMerged：content 必填 String 且 trim 非空白
 * （null/空白 → 包装 422「参数必填.」+ errors{content:[validation.required]}；非 String → errors{content:[validation.string]}）；
 * distributor_id 缺省/null/空白 → 0，非数字 → errors{distributor_id:[validation.integer]}；
 * id 缺省/null/空白 → 新增，非数字 → errors{id:[validation.integer]}，<1 → errors{id:[validation.min.numeric]}；
 * company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * {@code GoodsKeywordsWriteService.addKeywords}（事务）：id 存在 → 校验本公司行（不存在/他公司 → 记录不存在）后更新
 * （distributor_id 非 0 才覆盖）；id 缺省 → 新增。
 */
@Schema(
		name = "GoodsKeywordsSetBody",
		description = "设置关键词请求体（content 必填；id 缺省新增/存在更新；JSON 时同名 query 键被 body 覆盖）")
public class GoodsKeywordsSetBodyDoc {

	@Schema(
			description = "关键词内容（必填；String 且 trim 非空白；null/空白 → 包装 422「参数必填.」+ errors.content validation.required；非 String → errors.content validation.string）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "口罩")
	public String content;

	@Schema(
			description = "店铺 ID（可选；缺省/null/空白 → 0 全店默认；整数，非数字 → 包装 422「参数必填.」+ errors.distributor_id validation.integer；更新时非 0 才覆盖原值）",
			example = "0")
	public Object distributor_id;

	@Schema(
			description = "关键词 ID（可选；缺省/null/空白 → 新增；存在 → 更新本公司行（不存在/他公司 → 包装 422「记录不存在」）；"
					+ "整数 ≥1，非数字 → 包装 422「参数必填.」+ errors.id validation.integer；<1 → errors.id validation.min.numeric）",
			example = "1")
	public Object id;
}