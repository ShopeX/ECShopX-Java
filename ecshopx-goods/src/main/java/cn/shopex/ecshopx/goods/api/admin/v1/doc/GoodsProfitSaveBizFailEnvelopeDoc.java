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

/**
 * 仅 OpenAPI 文档；导购分润保存业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（类级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：profit_conf 必须为 JSON 字符串（非 String）；导购分润配置错误（空白/非法 JSON/根非数组非对象/空条目/条目非对象/
 * item_id 缺失非法/profit_conf_profit・profit_conf_popularize_profit 缺失非法/price 缺失非法）；商品不存在（条目 SKU 本公司行缺失）；
 * 分润类型错误（profit_type 非 0/1/2）；保存商品导购分润配置失败（插入行数≠1）；company_id 缺失或无效（JWT readRequiredLong）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsProfitSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsProfitSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsProfitSaveBizFailDataDoc data;

	@Schema(name = "GoodsProfitSaveBizFailData")
	public static class GoodsProfitSaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：profit_conf 必须为 JSON 字符串 / 导购分润配置错误 / 商品不存在 / 分润类型错误 /"
								+ " 保存商品导购分润配置失败 / company_id 缺失或无效",
				example = "导购分润配置错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}