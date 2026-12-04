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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；复制模板请求体（**类型化 @FlexibleBody PagesTemplateCopyRequest DTO，仅 pages_template_id 一键**，未知键忽略）。
 * 宽松解析：整数/整值浮点/数字字符串；小数/非法/空 → null → 422「复制失败，无效的模板信息」。
 * 源模板须属当前公司且未删除。**header country-code 决定装修配置译文语言（缺省 zh-CN）**。company_id 取 Operator JWT。
 */
@Schema(name = "ThemePagesTemplateCopyBody")
public class ThemePagesTemplateCopyBodyDoc {

	@Schema(description = "源模板ID（**必填**；宽松解析（整数/整值浮点/数字字符串），非法 → null → 422「复制失败，无效的模板信息」；须属当前公司且未删除）",
			example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long pages_template_id;
}
