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
 * 仅 OpenAPI 文档；H5 购物车行挂促销请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：CartController.updateCartItemPromotion（parseCartIdStrictLong/parseMarketingIdStrictLong）
 * → WxappUpdateCartItemPromotionService → WxappCartGoodsPromotionApplyRulesPortImpl ——
 * 读取 cart_id/activity_id/shop_type 三键；company_id/user_id/wxapp_appid 取自 JWT claims。
 * cart_id **必填**严格正 Long（违规 → 嵌入 422 购物车参数错误）；
 * activity_id **必填**严格正 Long（违规 → 嵌入 422 商品促销id错误）；
 * shop_type 缺省 distributor（trim+lowercase；非 distributor → 嵌入 422 无此购车类型）。
 * 校验链：行归属（company+user+cart_id+shop_type[+claims wxa_appid]）→ 活动存在/审核 agree/时间窗/
 * 商品适用（use_bound）/店铺适用（use_shop）/platform 源匹配/会员等级/人群/参与次数（Redis）。
 * 副作用：UPDATE orders_cart.activity_id=marketingId、activity_type=goods_promotion、updated。
 */
@Schema(name = "OrdersFrontCartPromotionBody", description = "购物车行挂促销入参（query/body 等价合并，body 优先；cart_id/activity_id 必填）")
public class OrdersFrontCartPromotionBodyDoc {

	@Schema(description = "购物车行 ID（**必填**严格正 Long；null/0/空白/非数字 → 嵌入 422 购物车参数错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "9001")
	public Object cart_id;

	@Schema(description = "营销活动 ID（**必填**严格正 Long；null/0/空白/非数字 → 嵌入 422 商品促销id错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "12")
	public Object activity_id;

	@Schema(description = "店铺类型（缺省 distributor；trim+lowercase 后**仅 distributor**，其他 → 嵌入 422 无此购车类型）",
			example = "distributor", defaultValue = "distributor")
	public String shop_type;
}