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
 * 仅 OpenAPI 文档；获取可选货币列表成功信封，对应
 * {@code ApiResult.ok(CurrencyOptionsService.getOptions())}：data={list:[预置行 4 键]}，
 * 恒 7 条（{@code CurrencyPresetCatalog.PRESETS} 固定顺序 CNY/HKD/USD/TWD/JPY/RUB/EGP）。
 */
@Schema(name = "CompanysCurrencyOptionsSuccessEnvelope")
public class CompanysCurrencyOptionsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "可选货币（仅 list 一键）")
	public CompanysCurrencyOptionsDataDoc data;

	@Schema(name = "CompanysCurrencyOptionsData")
	public static class CompanysCurrencyOptionsDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = CompanysCurrencyOptionRowDoc.class),
				arraySchema = @Schema(description = "预置货币行（恒 7 条，固定顺序 CNY/HKD/USD/TWD/JPY/RUB/EGP）"))
		public List<CompanysCurrencyOptionRowDoc> list;
	}

	@Schema(name = "CompanysCurrencyOptionRow", description = "预置货币行（4 键）")
	public static class CompanysCurrencyOptionRowDoc {

		@Schema(description = "货币英文缩写", allowableValues = {"CNY", "HKD", "USD", "TWD", "JPY", "RUB", "EGP"}, example = "CNY")
		public String currency;

		@Schema(description = "货币描述（如 中国人民币）", example = "中国人民币")
		public String title;

		@Schema(description = "短标签（如 人民币）", example = "人民币")
		public String label;

		@Schema(description = "货币符号", example = "￥")
		public String symbol;
	}
}