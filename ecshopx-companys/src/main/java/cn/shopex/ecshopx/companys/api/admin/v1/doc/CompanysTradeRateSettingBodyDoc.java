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
 * 仅 OpenAPI 文档；评价状态读写请求体（{@code @FlexibleBody(required=false) Map}，
 * 共享 GET+POST 映射，query 首个非空白值 + body 覆盖）。
 * 证据：{@code SettingController.rateSetting}（:1346-1359）+ overlayRateStatusFromParameterMap
 * （:1670-1684，parameterMap 含 rate_status 但 merge 丢弃空白值时回填原始首值或 ""）→
 * {@code TradeRateSettingRedisService.rateSetting}（:186-215）：
 * **键存在且非 null → 写分支**；归一 isLooselyEqualToLowercaseTrueString（:77-126）：
 * Boolean 原值；**数值 0 → true、非 0 → false**（NaN→false，BigDecimal/BigInteger 零→true）；
 * 字符串精确 "true" → true、空串 → false、可解析为零的数值串（"0"/"0.0"）→ true、其余 → false；
 * Map/Collection/数组 → false。其余键忽略。
 */
@Schema(
		name = "CompanysTradeRateSettingBody",
		description = "评价状态读写请求体（仅 rate_status 一键生效；键存在且非 null → 写分支，否则读分支；"
				+ "query 与 body 同名键 body 优先）")
public class CompanysTradeRateSettingBodyDoc {

	@Schema(
			description = "评价开关（可选；携带非 null → 写分支。归一：Boolean 原值；数值 0→true/非0→false；"
					+ "字符串 \"true\"→true、\"\"→false、零值数值串→true、其余→false；结构化类型→false；"
					+ "缺失/null → 读分支）",
			example = "true")
	public Object rate_status;
}