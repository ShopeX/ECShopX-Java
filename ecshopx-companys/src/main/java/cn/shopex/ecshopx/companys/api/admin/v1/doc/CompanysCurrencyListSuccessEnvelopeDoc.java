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
 * 仅 OpenAPI 文档；获取货币列表成功信封，对应
 * {@code ApiResult.ok(CurrencyExchangeRateListService.getDataList(...))}：
 * data={total_count,list:[行 8 键]}；currency 升序；**固定第 1 页、每页 100 条（无分页参数）**，
 * total_count 为全量匹配数（可大于 list 长度）。
 */
@Schema(name = "CompanysCurrencyListSuccessEnvelope")
public class CompanysCurrencyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（total_count + list 两键）")
	public CompanysCurrencyListDataDoc data;

	@Schema(name = "CompanysCurrencyListData")
	public static class CompanysCurrencyListDataDoc {

		@Schema(description = "匹配总数（全量 COUNT；list 固定最多 100 条，总数可更大）", example = "3")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysCurrencyListRowDoc.class),
				arraySchema = @Schema(description = "货币行（8 键；currency 升序；最多 100 条；无匹配为 []）"))
		public List<CompanysCurrencyListRowDoc> list;
	}

	/**
	 * 行字段证据：{@code CompanyDefaultCurrencyService.toCurResponseMap}（putIfNonNull 8 键，null 键省略）+
	 * 列表侧 title 缺失时补 null（title 恒在）；rate 经 wholeNumberRateForJson（整数值输出 int/long）。
	 * 列语义见 {@code CurrencyExchangeRate} 实体。
	 */
	@Schema(name = "CompanysCurrencyListRow", description = "货币行（8 键；null 值键省略，title 恒在可为 null）")
	public static class CompanysCurrencyListRowDoc {

		@Schema(description = "货币记录 id（自增）", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "货币英文缩写（升序排序键；如 CNY/USD）", nullable = true, example = "CNY")
		public String currency;

		@Schema(description = "货币描述（**恒在**：库值 null 时显式输出 null）", nullable = true, example = "中国人民币")
		public String title;

		@Schema(description = "货币符号", example = "￥")
		public String symbol;

		@Schema(
				description = "对人民币汇率（库 float(15,4)；整数值输出整数（如 1），否则小数（如 7.2345））",
				nullable = true,
				example = "1")
		public Number rate;

		@Schema(description = "是否默认货币（库默认 false）", example = "true")
		public Boolean is_default;

		@Schema(description = "适用端：service / normal（库默认 normal）", example = "normal")
		public String use_platform;
	}
}