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

/**
 * 仅 OpenAPI 文档；兑换券核销 code 参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code DiscountCardController.consumeExCard} / {@code ConsumeExCardCodeParser.parse} 抛
 * BadRequestException("code 错误")（无 fieldErrors）；经 {@code DiscountCardControllerExceptionAdvice}
 * （HIGHEST_PRECEDENCE，仅处理 BadRequest）→ {"data":{message,status_code:422}}（嵌入码缺省 422，**无 errors 键**）。
 */
@Schema(
		name = "DiscountCardConsumeCodeFail",
		description = "code 校验失败包装信封（HTTP 200，data.status_code=422；专属 Advice；无 errors 键）")
public class DiscountCardConsumeCodeFailDoc {

	@Schema(description = "错误详情")
	public DiscountCardConsumeCodeFailDataDoc data;

	@Schema(name = "DiscountCardConsumeCodeFailData")
	public static class DiscountCardConsumeCodeFailDataDoc {

		@Schema(description = "错误文案，固定：code 错误", example = "code 错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}