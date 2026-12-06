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
 * 仅 OpenAPI 文档；H5 购物车列表业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键；orders front 无 422 Advice，不展开 fieldErrors）。
 * 本端点可证失败文案（证据）：
 * 「购物车商品类型不能混合」（WxappH5CartListService.assertShopTypeSupportedForList：shop_type 非 distributor/drug/pointsmall）；
 * 「{商品名}超出限购数量」（WxappH5DistributorCartPromotionService.attachLimitedBuyOnCartLine：limited_buy 且等级命中，num+已购>limit）。
 * 注：isCheckout=false 分支的「购物车选中商品为空」「活动单笔最少购买N元」「活动总限额N元」等结算文案本端点不可达。
 */
@Schema(
		name = "OrdersFrontCartListBizFailEnvelope",
		description = "购物车列表业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontCartListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartListBizFailDataDoc data;

	@Schema(name = "OrdersFrontCartListBizFailData")
	public static class OrdersFrontCartListBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 2 条）", example = "购物车商品类型不能混合")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}