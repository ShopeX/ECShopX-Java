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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新货币成功信封，对应
 * {@code ApiResult.ok(CurrencyExchangeRateUpdateService.updateData(...))}：
 * **data 为数组**（按 company_id+id 主键定位，恒 1 元素）；元素=更新后行 8 键
 * （toCurResponseMap + title 补 null；rate 整数输出）。
 */
@Schema(name = "CompanysCurrencyUpdateSuccessEnvelope")
public class CompanysCurrencyUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = CompanysCurrencyUpdateRowDoc.class),
			arraySchema = @Schema(description = "更新后货币行数组（主键定位恒 1 元素）"))
	public List<CompanysCurrencyUpdateRowDoc> data;

	@Schema(name = "CompanysCurrencyUpdateRow", description = "更新后货币行（8 键）")
	public static class CompanysCurrencyUpdateRowDoc {

		@Schema(description = "货币记录 id", example = "2")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "货币英文缩写（本次写入值）", example = "USD")
		public String currency;

		@Schema(description = "货币描述（未覆盖时现值；null 时显式 null）", nullable = true, example = "美国美元")
		public String title;

		@Schema(description = "货币符号（本次写入值）", example = "$")
		public String symbol;

		@Schema(description = "对人民币汇率（整数值输出整数）", example = "7.2345")
		public Number rate;

		@Schema(description = "是否默认货币", example = "false")
		public Boolean is_default;

		@Schema(description = "适用端", example = "normal")
		public String use_platform;
	}
}