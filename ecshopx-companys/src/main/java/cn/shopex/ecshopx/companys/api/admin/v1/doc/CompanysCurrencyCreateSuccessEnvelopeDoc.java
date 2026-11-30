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
 * 仅 OpenAPI 文档；货币信息新增成功信封，对应
 * {@code ApiResult.ok(toCurResponseMap(entity) + title 补 null)}：data 8 键
 * （插入后内存实体映射；rate 整数值输出整数；title 恒在可为 null）。
 */
@Schema(name = "CompanysCurrencyCreateSuccessEnvelope")
public class CompanysCurrencyCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建货币（8 键）")
	public CompanysCurrencyCreateDataDoc data;

	@Schema(name = "CompanysCurrencyCreateData")
	public static class CompanysCurrencyCreateDataDoc {

		@Schema(description = "货币记录 id（自增）", example = "2")
		public Long id;

		@Schema(description = "公司 id（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "货币英文缩写（白名单值）", example = "USD")
		public String currency;

		@Schema(description = "货币描述（未传/空串时显式 null）", nullable = true, example = "美国美元")
		public String title;

		@Schema(description = "货币符号", example = "$")
		public String symbol;

		@Schema(description = "对人民币汇率（整数值输出整数，否则小数）", example = "7.2345")
		public Number rate;

		@Schema(description = "是否默认货币（缺省 false）", example = "false")
		public Boolean is_default;

		@Schema(description = "适用端（缺省 normal）", example = "normal")
		public String use_platform;
	}
}