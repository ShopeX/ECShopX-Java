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
 * 仅 OpenAPI 文档；获取默认货币配置成功信封，对应
 * {@code ApiResult.ok(CompanyDefaultCurrencyService.toCurResponseMap(getCur(companyId)))}：
 * data=默认货币行 8 键上限（putIfNonNull，null 键省略；**无 title 补 null**，与列表/新增不同）；
 * **读接口有初始化副作用**：无默认行时自动 INSERT CNY/中国人民币/￥/rate 1/is_default true。
 */
@Schema(name = "CompanysCurrencyDefaultGetSuccessEnvelope")
public class CompanysCurrencyDefaultGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "默认货币（8 键上限，null 值键省略；无默认行时自动初始化 CNY 后返回）")
	public CompanysCurrencyDefaultGetDataDoc data;

	@Schema(name = "CompanysCurrencyDefaultGetData")
	public static class CompanysCurrencyDefaultGetDataDoc {

		@Schema(description = "货币记录 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "货币英文缩写（初始化行恒 CNY）", example = "CNY")
		public String currency;

		@Schema(description = "货币描述（初始化行「中国人民币」；库值 null 时**键省略**）", nullable = true, example = "中国人民币")
		public String title;

		@Schema(description = "货币符号（初始化行 ￥）", example = "￥")
		public String symbol;

		@Schema(description = "对人民币汇率（整数值输出整数；初始化行 1）", example = "1")
		public Number rate;

		@Schema(description = "是否默认货币（本接口恒 true 行）", example = "true")
		public Boolean is_default;

		@Schema(description = "适用端（初始化行 normal）", example = "normal")
		public String use_platform;
	}
}