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
 * 仅 OpenAPI 文档；货币信息新增请求体（{@code @FlexibleBody Map}，required=true，**仅 body 无 query 合并**）。
 * 证据：{@code CurrencyController.createData} → {@code CurrencyExchangeRateCreateService.create}
 * （currency/symbol/rate 必填；currency 自 ECX-11510 起为格式校验 2-5 位大写字母，不再限预设白名单；
 * title/use_platform/is_default 可选）。
 */
@Schema(
		name = "CompanysCurrencyCreateBody",
		description =
				"货币新增请求体（6 键；currency/rate 必填，symbol 在字典未命中时必填；company_id 由 JWT 注入不可传；"
						+ "同公司同币种唯一）")
public class CompanysCurrencyCreateBodyDoc {

	@Schema(
			description = "货币代码（必填：trim 非空后归一为大写，格式 2-5 位大写字母，如 KRW/CNY/USDT；"
					+ "缺失/空白报「货币代码必填」、格式非法报「货币代码格式不正确」、已存在报「该币种已存在」，均 HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "KRW")
	public String currency;

	@Schema(
			description = "货币符号（toString+trim；字典命中时可缺省，自动取字典符号；字典未命中必填，缺失报「货币符号必填」；长度 ≤5，超长报「货币符号不能超过 5 个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "$")
	public String symbol;

	@Schema(
			description = "对人民币汇率（必填：Number/数字字符串 parseDouble；缺失/空白报「货币汇率必填」；"
					+ "非数字报「货币汇率格式错误」；NaN 报「货币汇率无效」；Infinity 报「货币汇率超出允许范围」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "7.2345")
	public Object rate;

	@Schema(
			description = "货币全称（可选；字典命中时缺省自动取字典全称；trim 后长度 ≤20，超长报「货币全称不能超过 20 个字符」；空且字典未命中则不写，响应补 null）",
			example = "韩元")
	public String title;

	@Schema(
			description = "适用端（可选；trim 非空才写，**无枚举校验**（库注释 service/normal）；缺省 normal）",
			example = "normal")
	public String use_platform;

	@Schema(
			description = "是否默认货币（可选；null→false；Boolean 原样；字符串空串/\"false\"（忽略大小写）→false、"
					+ "**其余（含 \"0\"）→true**；其他类型→true；缺省 false。**不取消其他行默认标记**）",
			example = "false")
	public Object is_default;
}