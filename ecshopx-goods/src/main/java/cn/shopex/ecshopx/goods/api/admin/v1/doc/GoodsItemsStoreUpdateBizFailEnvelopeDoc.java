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
 * 仅 OpenAPI 文档；批量库存业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：未指定商品（items null/空白串/空数组）；items 格式错误（非法 JSON/非数组/元素非对象）；
 * 商品id必填（item_id 缺省/非数字/≤0/非整数值小数）；库存为0-999999999的整数（store 缺省/非整数/越界）；
 * company_id 缺失或无效（JWT readRequiredLong）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsItemsStoreUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsItemsStoreUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsItemsStoreUpdateBizFailDataDoc data;

	@Schema(name = "GoodsItemsStoreUpdateBizFailData")
	public static class GoodsItemsStoreUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：未指定商品 / items 格式错误 / 商品id必填 / 库存为0-999999999的整数 / company_id 缺失或无效",
				example = "未指定商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}