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
 * 仅 OpenAPI 文档；导购分润获取业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（类级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：商品不存在（路径 item_id 空白/非数字/<1）；商品获取失败（本公司行不存在）；
 * 分润类型数据损坏（ItemsProfit.profit_type 空/非数字）；分润配置数据损坏（profit_conf 非法 JSON/非对象/数值非法）。
 * 注意：JWT company_id 缺失/非数字走真实 401 包装（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException），不走本形态。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsProfitListBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsProfitListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsProfitListBizFailDataDoc data;

	@Schema(name = "GoodsProfitListBizFailData")
	public static class GoodsProfitListBizFailDataDoc {

		@Schema(
				description = "错误文案：商品不存在 / 商品获取失败 / 分润类型数据损坏 / 分润配置数据损坏",
				example = "商品不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}