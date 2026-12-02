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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；卡券领取列表/使用明细参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code DiscountCardDetailListService.validateAndParseCardId/parseOptionalPage/parseOptionalPageSize}
 * 抛 BadRequestException("获取卡券的详细信息出错.", errors)；{@code DiscountCardControllerExceptionAdvice}
 * （assignableTypes 含 DiscountCardDetailController，HIGHEST_PRECEDENCE，仅处理 BadRequest）
 * → {"data":{message,errors,status_code:422}}。
 * errors 键：card_id（缺失 ["validation.required"]；非整数串/超 Long 范围 ["validation.integer"]，正则 ^-?\d+$ 负数可通过）、
 * page/pageSize（非整数串/超 Integer 范围 ["validation.integer"]；缺省分别 1/10）。
 */
@Schema(
		name = "DiscountCardDetailListValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422 + errors；专属 Advice）")
public class DiscountCardDetailListValidationFailDoc {

	@Schema(description = "错误详情")
	public DiscountCardDetailListValidationFailDataDoc data;

	@Schema(name = "DiscountCardDetailListValidationFailData")
	public static class DiscountCardDetailListValidationFailDataDoc {

		@Schema(description = "错误文案，固定：获取卡券的详细信息出错.", example = "获取卡券的详细信息出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（键 card_id/page/pageSize；值 [\"validation.required\"] 或 [\"validation.integer\"]）",
				example = "{\"card_id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}