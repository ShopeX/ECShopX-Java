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
 * 仅 OpenAPI 文档；H5 购物车行挂促销业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（证据文件:符号）：
 * 购物车参数错误（CartController.parseCartIdStrictLong）；商品促销id错误（parseMarketingIdStrictLong）；
 * 无此购车类型 / 购物车数据有误（WxappUpdateCartItemPromotionService：shop_type≠distributor / 行归属未命中）；
 * 活动不存在 / 活动已失效（check_status≠agree 或未到 release_time）/ 活动已结束 / 活动未开始 /
 * 商品不适用该营销活动（use_bound 未命中 SKU）/ 当前店铺不适用该营销活动（use_shop）/
 * 平台活动与店铺不匹配（platform 模式 source_id）/ 您的会员等级不能参加该活动 /
 * 您不在该活动适用人群内 / 已超过活动参与次数（Redis MarketingUserJoinNum ≥ join_limit）
 * （WxappCartGoodsPromotionApplyRulesPortImpl.assertUserCanApplyGoodsPromotion；文案经 MessageSource i18n，默认中文如上）。
 */
@Schema(
		name = "OrdersFrontCartPromotionBizFailEnvelope",
		description = "购物车行挂促销业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontCartPromotionBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartPromotionBizFailDataDoc data;

	@Schema(name = "OrdersFrontCartPromotionBizFailData")
	public static class OrdersFrontCartPromotionBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 12 条；i18n 默认中文）", example = "活动已结束")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}