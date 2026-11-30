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
 * 仅 OpenAPI 文档；更新企业信息请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanysController.updateCompanyInfo}（CompanysAdminRequestMerge：query 首个非空白值 +
 * body 覆盖）→ {@code CompanysInfoUpdateService.updateCompanyInfo}（**仅读 industry 一键**，其余键忽略）。
 */
@Schema(
		name = "CompanysCompanyUpdateBody",
		description = "更新企业信息请求体（仅 industry 一键生效；缺失/null 时不写库、响应 industry=null）")
public class CompanysCompanyUpdateBodyDoc {

	@Schema(
			description = "行业标识（可选；键出现且非 null 才更新：字符串原样、其他类型 String.valueOf（空串也写入）；"
					+ "无枚举校验；缺失/null 时不写库且响应 industry=null）",
			nullable = true,
			example = "retail")
	public String industry;
}