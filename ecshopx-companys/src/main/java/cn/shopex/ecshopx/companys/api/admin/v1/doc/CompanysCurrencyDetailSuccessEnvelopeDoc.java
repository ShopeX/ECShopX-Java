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
 * 仅 OpenAPI 文档；获取货币详情成功信封，对应
 * {@code ApiResult.ok(CurrencyExchangeRateGetInfoService.getDataInfo(companyId, id))}：
 * data=货币行 8 键（rate 经 wholeNumberRateForJson 整数输出）；
 * **id 空白/非数字/≤0/查无（含跨公司）时 data 为空数组 []（HTTP 200 成功信封）**。
 */
@Schema(name = "CompanysCurrencyDetailSuccessEnvelope")
public class CompanysCurrencyDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "货币详情（8 键；id 非法/查无时整个 data 为 []）")
	public CompanysCurrencyDetailDataDoc data;

	@Schema(name = "CompanysCurrencyDetailData")
	public static class CompanysCurrencyDetailDataDoc {

		@Schema(description = "货币记录 id", example = "2")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "货币英文缩写", nullable = true, example = "USD")
		public String currency;

		@Schema(description = "货币描述", nullable = true, example = "美国美元")
		public String title;

		@Schema(description = "货币符号", nullable = true, example = "$")
		public String symbol;

		@Schema(description = "对人民币汇率（整数值输出整数，否则小数；null 时键值 null）", nullable = true, example = "7.2345")
		public Number rate;

		@Schema(description = "是否默认货币", nullable = true, example = "false")
		public Boolean is_default;

		@Schema(description = "适用端（service/normal）", nullable = true, example = "normal")
		public String use_platform;
	}
}