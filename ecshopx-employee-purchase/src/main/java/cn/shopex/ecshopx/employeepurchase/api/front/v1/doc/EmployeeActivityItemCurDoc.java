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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；cur 默认货币（currencyToMap）。CompanyDefaultCurrencyService.getCur：无默认货币时自动插入 CNY/中国人民币/￥/rate 1.0 行（写库副作用），再查不到 → 嵌入 422 默认货币初始化失败。
 * rate 为 Double 原样（本端点不走 wholeNumberRateForJson 整数化）；use_platform 仅非 null 时出现。
 */
@Schema(name = "EmployeeActivityItemCur", description = "公司默认货币（5 固定键 + 条件 use_platform）")
public class EmployeeActivityItemCurDoc {

	@Schema(description = "货币英文缩写（可 null）", example = "CNY", nullable = true)
	public String currency;

	@Schema(description = "货币描述（可 null）", example = "中国人民币", nullable = true)
	public String title;

	@Schema(description = "货币符号", example = "￥")
	public String symbol;

	@Schema(description = "汇率（与人民币；Double 原样，1.0 不转整数）", example = "1.0", nullable = true)
	public Double rate;

	@Schema(description = "是否默认货币（Boolean.TRUE 严格判定）", example = "true")
	public Boolean is_default;

	@Schema(description = "适用端（service/normal；**仅非 null 才输出该键**）", example = "normal")
	public String use_platform;
}
