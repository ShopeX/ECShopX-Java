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
 * 仅 OpenAPI 文档；保存商品搜索同义词组请求体（{@code @FlexibleBody Map}，**body 直传，不与 query 合并**）。
 * 证据：{@code SearchSynonymController.replace}：group_key（缺省回落驼峰 groupKey）须非空白 String（否则 → group_key 必填）；
 * words：null → words 必填；List → 非 null 元素 toString；非空白 String → 单词数组；其他 → words 格式无效。
 * {@code SearchSynonymRepository.replaceGroup}：group_key trim 后 >64 → group_key 过长；
 * {@code SearchSynonymWordsCodec.normalize} trim/去重/跳空白，规范化后空 → words 不能为空；
 * 按 company_id+group_key upsert（更新行数 0 → 更新同义词失败）；提交后 ES 同义词热更新（IOException → 真实 500）。
 */
@Schema(
		name = "SearchSynonymSaveBody",
		description = "保存商品搜索同义词组请求体（group_key/words 必填；body 直传，不与 query 合并）")
public class SearchSynonymSaveBodyDoc {

	@Schema(
			description = "分组键（必填；非空白 String，否则 → 包装 422「group_key 必填」；缺省回落驼峰键 groupKey；trim 后长度 >64 → 包装 422「group_key 过长」；按 company_id+group_key upsert）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "口罩")
	public String group_key;

	@Schema(
			description =
					"同义词列表（必填；字符串数组（非 null 元素 toString）或单个非空白字符串（→ 单词数组）；null → 包装 422「words 必填」；其他类型 → 包装 422「words 格式无效」；"
							+ "trim/去重/跳空白规范化后为空 → 包装 422「words 不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"口罩\",\"面罩\"]")
	public Object words;
}