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
 * 仅 OpenAPI 文档；购物车行 limitedTimeSaleAct（恒 9 键）。
 * 证据：WxappH5DistributorCartPromotionService.applyLimitedTimeSaleActOnCartLines:153-162 —
 * activity_id=info.seckill_id；marketing_type 恒 limited_time_sale；marketing_name=info.activity_name；
 * limit_total_money/limit_money=SeckillActivity 分；validity_period=分钟；is_free_shipping=Boolean；
 * third_params=info.otherext（buildGoodsDetailSeckillActivityInfo 已解析 Map，非法 null）；promotion_tag 恒「限时优惠」。
 */
@Schema(name = "OrdersFrontCartLimitedTimeSaleAct", description = "行限时特惠活动（恒 9 键）")
public class OrdersFrontCartLimitedTimeSaleActDoc {

	@Schema(description = "秒杀活动 ID", example = "7")
	public Object activity_id;

	@Schema(description = "恒 limited_time_sale", example = "limited_time_sale")
	public String marketing_type;

	@Schema(description = "活动名", example = "双12限时特惠")
	public Object marketing_name;

	@Schema(description = "活动总限额（分；0=不限）", example = "0")
	public Object limit_total_money;

	@Schema(description = "单笔最少购买（分；0=不限）", example = "0")
	public Object limit_money;

	@Schema(description = "有效期（分钟）", example = "30")
	public Object validity_period;

	@Schema(description = "是否包邮", example = "true")
	public Object is_free_shipping;

	@Schema(description = "扩展参数（otherext JSON 解析 Map；空/非法 null）", example = "null")
	public Object third_params;

	@Schema(description = "恒「限时优惠」", example = "限时优惠")
	public String promotion_tag;
}