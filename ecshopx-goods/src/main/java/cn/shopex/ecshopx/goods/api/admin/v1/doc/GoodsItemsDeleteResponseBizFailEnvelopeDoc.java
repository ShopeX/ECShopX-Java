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
 * 仅 OpenAPI 文档；删除商品响应数据业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（本方法无 @DingoResponse，亦无真实 400/422）。
 * 文案：company_id 缺失或无效 / operator_id 缺失或无效（readRequiredLong）；
 * 删除商品信息有误（商品不存在/跨公司）/ 店铺商品信息有误，不可删除（distributor_id 与商品归属不符）
 * （PlatformItemsDeleteService.deleteCore）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsItemsDeleteResponseBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsItemsDeleteResponseBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsItemsDeleteResponseBizFailDataDoc data;

	@Schema(name = "GoodsItemsDeleteResponseBizFailData")
	public static class GoodsItemsDeleteResponseBizFailDataDoc {

		@Schema(
				description = "错误文案：company_id 缺失或无效 / operator_id 缺失或无效 / 删除商品信息有误 / 店铺商品信息有误，不可删除",
				example = "删除商品信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}