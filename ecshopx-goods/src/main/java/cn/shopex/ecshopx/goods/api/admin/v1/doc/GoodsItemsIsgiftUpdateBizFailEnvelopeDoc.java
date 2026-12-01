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
 * 仅 OpenAPI 文档；批量赠品业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：未指定商品 / 商品id无效（parseRequiredGoodsIdsForIsGiftUpdate）；状态必填,且必须是 true 或 false（status 校验）；
 * company_id 缺失或无效（JWT readRequiredLong）；存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交（status=false 且存在 0 元 SKU）；
 * 无法被设置为赠品（status=true 且存在未结束秒杀/拼团/限购/营销/套餐/砍价活动）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsItemsIsgiftUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsItemsIsgiftUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsItemsIsgiftUpdateBizFailDataDoc data;

	@Schema(name = "GoodsItemsIsgiftUpdateBizFailData")
	public static class GoodsItemsIsgiftUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：未指定商品 / 商品id无效 / 状态必填,且必须是 true 或 false / company_id 缺失或无效 /"
								+ " 存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交 / 无法被设置为赠品",
				example = "未指定商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}