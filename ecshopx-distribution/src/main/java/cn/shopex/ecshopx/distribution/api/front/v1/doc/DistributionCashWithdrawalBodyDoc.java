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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现申请 JSON 请求体（@FlexibleBody required=false Map，业务读取键 money + 语言键 country_code）。证据：CashWithdrawalController.applyCashWithdrawal:83 + RequestMessageLocale.countryCode（**query country_code 优先于 body**）。money：Number.longValue 截断；字符串须纯整数正则（^[+-]?\d+$），小数/非法 → 嵌入 400 参数错误；缺省 0 → 422 最少 1 元。
 */
@Schema(name = "DistributionCashWithdrawalBody")
public class DistributionCashWithdrawalBodyDoc {

	@Schema(description = "提现金额（分；≥100 且 ≤80000；纯整数字符串或 JSON 数字；缺省 0）", example = "100")
	public String money;

	@Schema(description = "语言标签（错误文案多语言；query 同名键优先；缺省公司默认语言）", example = "zh-CN")
	public String country_code;
}
