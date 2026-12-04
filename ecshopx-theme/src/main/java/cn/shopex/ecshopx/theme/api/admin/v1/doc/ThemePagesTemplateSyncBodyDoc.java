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
 * 仅 OpenAPI 文档；模板同步请求体（**类型化 @FlexibleBody PagesTemplateSyncRequest DTO，4 键**，未知键忽略）。
 * pages_template_id 必填>0（body null/缺失/≤0 → 422「pages_template_id 无效」）；
 * is_all_distributor 仅整数 1 判全部店铺，其余（含缺省）→ 2；distributor_ids 为**字符串原值**（JSON 数组文本，非空才入任务 payload）；
 * country_code 决定任务 locale_tag（body 优先，query 兜底，clamp 支持语言）。company_id 取 Operator JWT。
 */
@Schema(name = "ThemePagesTemplateSyncBody")
public class ThemePagesTemplateSyncBodyDoc {

	@Schema(description = "源模板ID（**必填>0**；否则 422「pages_template_id 无效」）",
			example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long pages_template_id;

	@Schema(description = "是否同步全部店铺（仅 1=全部；其余含缺省 → 2=指定店铺）", example = "2")
	public Integer is_all_distributor;

	@Schema(description = "指定店铺ID列表（**JSON 数组文本字符串**，如 \"[12,15]\"；原样入任务 payload；null 不入）", example = "[12,15]")
	public String distributor_ids;

	@Schema(description = "语言标签（任务 locale_tag；body 优先 query 兜底；clamp 支持语言）", example = "zh-CN")
	public String country_code;
}
