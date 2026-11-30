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
 * 仅 OpenAPI 文档；供应商商品起订量读写请求体（{@code @FlexibleBody(required=false) Map}，
 * 共享 GET+POST 映射，query 首个非空白值 + body 覆盖）。
 * 证据：{@code SettingController.supplirItemStartNumSetting}（:5208-5233）：
 * 仅读 supplier_item_start_num 一键；**键存在且非 null → 写分支**（含 query 空白特例：
 * parameterMap 含键但 merge 丢弃空白值时回填原始参数值或 ""，仍触发写分支）；否则读分支。
 * 写归一（{@code SupplierItemStartNumSettingRedisService.setSupplierItemStartNumSetting}:86-106 +
 * {@code FalseStringLooseEqualityHelper.looselyEqualsFalseString}:55-76，flag = !eq，缺省 MODERN）：
 * Boolean → flag = !v（true→false，false→true）；字符串仅精确 "false" → false，其余（含 "true"/"0"/空串）→ true；
 * Number MODERN 一律 true（LEGACY 0→false、非 0→true；NaN/Inf→true）；其他类型 → true。
 */
@Schema(
		name = "CompanysSupplierItemStartNumSettingBody",
		description = "供应商商品起订量读写请求体（仅 supplier_item_start_num 一键生效；"
				+ "键存在且非 null → 写分支，否则读分支；query 与 body 同名键 body 优先）")
public class CompanysSupplierItemStartNumSettingBodyDoc {

	@Schema(
			description = "起订量开关（可选；携带非 null → 写分支。归一 flag=!looselyEqualsFalseString："
					+ "Boolean 取反（true→false/false→true）；字符串仅精确 \"false\" → false，其余 → true；"
					+ "数值 MODERN 一律 true（LEGACY 0→false）；缺失/null → 读分支）",
			example = "false")
	public Object supplier_item_start_num;
}