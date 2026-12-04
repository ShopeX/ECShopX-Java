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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；默认货币 data（8 键上限，**putIfNonNull：null 字段键省略**；rate 整数化〔整值 → long，否则 double〕）。
 * **GET 但含初始化副作用**：无 is_default=true 行 → INSERT CNY/中国人民币/￥/rate 1.0 后重查（仍无 → 422 默认货币初始化失败）。
 */
@Schema(name = "CompanysDefaultCurrencyData")
public class CompanysDefaultCurrencyDataDoc {

	@Schema(description = "货币行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "货币代码（初始化 CNY）", example = "CNY")
	public String currency;

	@Schema(description = "货币名（初始化 中国人民币）", example = "中国人民币")
	public String title;

	@Schema(description = "符号（初始化 ￥）", example = "￥")
	public String symbol;

	@Schema(description = "汇率（整值 → 整数 JSON；否则小数）", example = "1")
	public Object rate;

	@Schema(description = "默认标记（本查询恒 true）", example = "true")
	public Boolean is_default;

	@Schema(description = "使用平台汇率（**条件键：非 null 才出现**）", nullable = true)
	public Object use_platform;
}
