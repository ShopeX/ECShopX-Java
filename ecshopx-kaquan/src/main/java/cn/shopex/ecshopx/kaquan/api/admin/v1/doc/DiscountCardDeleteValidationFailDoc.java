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
 * 仅 OpenAPI 文档；删除卡券参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code DiscountCardControllerExceptionAdvice}（@RestControllerAdvice assignableTypes=DiscountCardController，
 * HIGHEST_PRECEDENCE，**仅处理 BadRequestException**）：写出 {"data":{message,errors,status_code}}（嵌入码缺省 422）。
 * 文案固定「删除卡券出错.」；errors.card_id=["validation.required"]（null/空白）或 ["validation.integer"]（非整数串/超 Long 范围）。
 */
@Schema(
		name = "DiscountCardDeleteValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422 + errors；专属 Advice）")
public class DiscountCardDeleteValidationFailDoc {

	@Schema(description = "错误详情")
	public DiscountCardDeleteValidationFailDataDoc data;

	@Schema(name = "DiscountCardDeleteValidationFailData")
	public static class DiscountCardDeleteValidationFailDataDoc {

		@Schema(description = "错误文案，固定：删除卡券出错.", example = "删除卡券出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（键 card_id；值 [\"validation.required\"] 缺失/空白 或 [\"validation.integer\"] 非整数/越界）",
				example = "{\"card_id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}