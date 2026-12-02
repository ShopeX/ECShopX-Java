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
 * 仅 OpenAPI 文档；修改卡券参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code DiscountCardControllerExceptionAdvice}（@RestControllerAdvice assignableTypes=DiscountCardController，
 * HIGHEST_PRECEDENCE，**仅处理 BadRequestException**）：写出 {"data":{message,errors,status_code}}（嵌入码缺省 422）。
 * 来源 {@code DiscountCardUpdateValidationService}：
 * new_gift 分支 card_id null/空白 → 「修改卡券出错. 没有指定 card_id」+ errors.card_id=["validation.required"]；
 * 标准分支仅 card_id 缺失 → 同上；color/description/card_id 任一缺失（多于仅 card_id）→ 「修改卡券出错.」+ 对应 errors 键。
 */
@Schema(
		name = "DiscountCardUpdateValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422 + errors；专属 Advice）")
public class DiscountCardUpdateValidationFailDoc {

	@Schema(description = "错误详情")
	public DiscountCardUpdateValidationFailDataDoc data;

	@Schema(name = "DiscountCardUpdateValidationFailData")
	public static class DiscountCardUpdateValidationFailDataDoc {

		@Schema(
				description = "错误文案：修改卡券出错. 没有指定 card_id（仅 card_id 缺失）/ 修改卡券出错.（color/description 等缺失）",
				example = "修改卡券出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（键 color/description/card_id；值 [\"validation.required\"]）",
				example = "{\"color\":[\"validation.required\"],\"description\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}