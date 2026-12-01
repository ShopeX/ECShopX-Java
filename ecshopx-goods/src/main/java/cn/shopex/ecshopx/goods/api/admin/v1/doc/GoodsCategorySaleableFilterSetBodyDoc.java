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
 * 仅 OpenAPI 文档；设置分类可售过滤开关请求体（{@code @FlexibleBody Map} required；enabled 亦可以 query 传递，query 优先）。
 * 证据：{@code ItemsCategoryController.setSaleableCategoryFilterStatus}：enabledParam 为 null 时取 body.enabled；
 * 均 null → ResourceException「enabled必填」（无 DingoResponse → 真实 422）；
 * parseSaleableFilterEnabled：Boolean 原值；Number intValue==1；字符串 "1"/"true"（忽略大小写）→ true；其余（含 false/0）→ false。
 * {@code ItemsCategorySaleableFilterService.setEnabled}：Redis SET goods:category:saleable_filter:{companyId} = "1"/"0"。
 */
@Schema(
		name = "GoodsCategorySaleableFilterSetBody",
		description = "设置分类可售过滤开关请求体（enabled 必填；query 同名参数优先）")
public class GoodsCategorySaleableFilterSetBodyDoc {

	@Schema(
			description = "开关值（必填；query enabled 优先，本键兜底；均缺失 → 真实 422「enabled必填」；"
					+ "Boolean 原值 / Number==1 / 字符串 \"1\"/\"true\"（忽略大小写）→ 开启，其余含 false/0 → 关闭）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public Object enabled;
}