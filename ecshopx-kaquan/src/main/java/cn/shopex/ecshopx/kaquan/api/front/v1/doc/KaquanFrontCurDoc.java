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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公司默认币种（{@code CompanyDefaultCurrencyService.toCurResponseMap}，snake_case 8 键，null 值键省略）。
 * rate 经 wholeNumberRateForJson：整数值输出 JSON 整数（如 1），否则 Double。
 * 用于 H5 用户券详情 newGetCardDetail 的 data.cur（buildWithCur）。
 * 重建自同源 goods GoodsSalespersonListCurDoc（kaquan 无 goods Maven 依赖）。
 */
@Schema(name = "KaquanFrontCur", description = "默认货币（7 固定键 + 条件 id/use_platform；rate Double 原样）")
public class KaquanFrontCurDoc {

	@Schema(description = "货币行 id（字符串化；null 时无此键）", example = "1")
	public String id;

	@Schema(description = "公司 id（字符串化）", example = "11")
	public String company_id;

	@Schema(description = "货币缩写（可 null）", example = "CNY", nullable = true)
	public String currency;

	@Schema(description = "货币名（可 null）", example = "中国人民币", nullable = true)
	public String title;

	@Schema(description = "货币符号", example = "￥")
	public String symbol;

	@Schema(description = "汇率（**Double 原样 1.0，不做整数化**，区别 /goods/items）", example = "1.0")
	public Double rate;

	@Schema(description = "是否默认（Boolean.TRUE 严格）", example = "true")
	public Boolean is_default;

	@Schema(description = "适用端（**仅非 null 才输出**）", example = "normal")
	public String use_platform;
}
