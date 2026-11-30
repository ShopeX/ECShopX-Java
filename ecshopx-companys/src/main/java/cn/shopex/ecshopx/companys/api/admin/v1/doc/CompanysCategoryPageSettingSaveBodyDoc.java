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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存分类页页面风格设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveCategoryPageSetting}（CompanysAdminRequestMerge：query 首个非空白值 +
 * body 覆盖）→ {@code validateCategoryPageStyle}（仅读 style；null/空白/非枚举均报「页面风格必填」）。
 */
@Schema(
		name = "CompanysCategoryPageSettingSaveBody",
		description = "保存分类页风格请求体（仅 style 一键；JSON / form / multipart 均可，query 同名键被 body 覆盖）")
public class CompanysCategoryPageSettingSaveBodyDoc {

	@Schema(
			description = "页面风格（必填；toString 后 trim，仅 category/items 两值（区分大小写）；"
					+ "缺失/null/空白/其他值均报「页面风格必填」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"category", "items"},
			example = "items")
	public String style;
}