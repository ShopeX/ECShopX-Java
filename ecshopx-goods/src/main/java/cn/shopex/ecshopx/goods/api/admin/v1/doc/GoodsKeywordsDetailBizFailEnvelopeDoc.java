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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；关键词详情业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code[,errors]}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：参数必填.（parseKeywordsDetailQueryId，**带 errors**：id → [validation.required] null/空白 / [validation.integer] 非数字 /
 * [validation.min.numeric] <1）；company_id 缺失或无效（JWT readRequiredLong，无 errors）。
 */
@Schema(
		name = "GoodsKeywordsDetailBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsKeywordsDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsKeywordsDetailBizFailDataDoc data;

	@Schema(name = "GoodsKeywordsDetailBizFailData")
	public static class GoodsKeywordsDetailBizFailDataDoc {

		@Schema(description = "错误文案：参数必填. / company_id 缺失或无效", example = "参数必填.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（**条件键**：仅「参数必填.」id 校验失败时出现；id → [validation.required]/[validation.integer]/[validation.min.numeric]）",
				example = "{\"id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}