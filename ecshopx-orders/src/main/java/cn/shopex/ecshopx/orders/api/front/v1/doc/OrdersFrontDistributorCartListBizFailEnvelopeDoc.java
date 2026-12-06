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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 分销商购物车业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 本端点可证失败文案：
 * 「购物车商品类型不能混合」（WxappH5CartListService.assertShopTypeSupportedForList：shop_type 非 distributor/drug/pointsmall 且有行）；
 * 「{商品名}超出限购数量」（WxappH5DistributorCartPromotionService.attachLimitedBuyOnCartLine：limited_buy 等级命中超限）。
 * 鉴权面公开（@FrontNoAuth）：匿名公司解析失败 → 真实 401 Dingo 401001（拦截器直写）；
 * 方法内 company 全缺 → UnauthorizedException("未授权") → 固定文案 401001；禁用 JWT → 401002（HTTP 401）。
 */
@Schema(
		name = "OrdersFrontDistributorCartListBizFailEnvelope",
		description = "分销商购物车业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontDistributorCartListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontDistributorCartListBizFailDataDoc data;

	@Schema(name = "OrdersFrontDistributorCartListBizFailData")
	public static class OrdersFrontDistributorCartListBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 2 条）", example = "购物车商品类型不能混合")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}