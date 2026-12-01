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
 * 仅 OpenAPI 文档；更新货币请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CurrencyController.updateData}（mergeCurrencyWriteParams：6 键白名单，
 * **query 参数非 null 优先（含空串），否则取 body**）→ {@code CurrencyExchangeRateUpdateService.updateData}
 * （currency/symbol/rate 必填；**无币种白名单/查重校验**，与新增不同）。
 */
@Schema(
		name = "CompanysCurrencyUpdateBody",
		description =
				"更新货币请求体（6 键；currency/symbol/rate 必填；query 同名键优先于 body（含空串）；"
						+ "currency 有格式校验但无查重（与新增不同））")
public class CompanysCurrencyUpdateBodyDoc {

	@Schema(
			description = "货币代码（必填：toString+trim 非空并归一为大写，格式 2-5 位大写字母；缺失/空白报「货币代码必填」、格式非法报「货币代码格式不正确」HTTP 200+422；"
					+ "**格式校验、无查重**）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "USD")
	public String currency;

	@Schema(
			description = "货币符号（必填：trim 非空且长度 ≤5；缺失/空白报「货币符号必填」，超长报「货币符号不能超过 5 个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "$")
	public String symbol;

	@Schema(
			description = "对人民币汇率（必填：Number/数字字符串 parseDouble；缺失/空白报「货币汇率必填」；"
					+ "非数字「货币汇率格式错误」；NaN「货币汇率无效」；Infinity「货币汇率超出允许范围」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "7.2345")
	public Object rate;

	@Schema(description = "货币描述（可选；trim 非空才覆盖，空串保留现值）", example = "美国美元")
	public String title;

	@Schema(description = "适用端（可选；trim 非空才覆盖，无枚举校验；空串保留现值）", example = "normal")
	public String use_platform;

	@Schema(
			description = "是否默认货币（可选；键出现即处理：null→false；Boolean 原样；字符串空串/\"false\"→false、"
					+ "其余（含 \"0\"）→true；其他类型→true；不取消其他行默认标记）",
			example = "false")
	public Object is_default;
}