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
 * 仅 OpenAPI 文档；价格库存上下架业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：params 错误（无更新字段/store/rebate 非整数）；请指定商品（goods_id/item_id 缺省/≤0/非数字）；
 * 价格格式错误（price 非法/溢出；cost_price/market_price 溢出）；商品不存在（平台 price 校验行缺失）；非赠品价格须为正；
 * 拼团名称【{name}】的活动价格大于商品价格，请检查后再提交！；商品会员价大于销售价，请检查后再提交！；
 * company_id 缺失或无效（JWT readRequiredLong）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsItemsPriceStoreUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsItemsPriceStoreUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsItemsPriceStoreUpdateBizFailDataDoc data;

	@Schema(name = "GoodsItemsPriceStoreUpdateBizFailData")
	public static class GoodsItemsPriceStoreUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：params 错误 / 请指定商品 / 价格格式错误 / 商品不存在 / 非赠品价格须为正 /"
								+ " 拼团名称【{name}】的活动价格大于商品价格，请检查后再提交！ / 商品会员价大于销售价，请检查后再提交！ / company_id 缺失或无效",
				example = "请指定商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}