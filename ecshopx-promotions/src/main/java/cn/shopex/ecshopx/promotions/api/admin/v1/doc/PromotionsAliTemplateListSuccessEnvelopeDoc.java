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

package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；阿里小程序通知模版列表成功信封（**标准 ApiResult**，AliTemplateController.getAliTemplateList:116）。
 * data 恒 1 键 list：**对象非数组**，键为固定 8 个场景名（AliTemplateSceneDefinitions 声明顺序）：
 * memberCreateSucc/paymentSucc/payOrdersRemind/orderDeliverySucc/aftersalesRefuse/userGetCardSucc/
 * registrationResultNotice/goodsArrivalNotice；每值恒 10 键（见 PromotionsAliTemplateRow）。
 * 副作用：无（静态定义 + Redis GET ×8）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="wechat.wxa.notice.templates")（**沿用 wechat 前缀路由别名**）。
 */
@Schema(name = "PromotionsAliTemplateListSuccessEnvelope")
public class PromotionsAliTemplateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsAliTemplateListDataDoc data;

	@Schema(name = "PromotionsAliTemplateListData")
	public static class PromotionsAliTemplateListDataDoc {

		@Schema(description = "场景键 → 模版行（固定 8 键，声明顺序）")
		public PromotionsAliTemplateListMapDoc list;
	}

	@Schema(name = "PromotionsAliTemplateListMap", description = "固定 8 场景键对象")
	public static class PromotionsAliTemplateListMapDoc {

		@Schema(description = "注册成功提醒（会员提醒；content：date/notice）")
		public PromotionsAliTemplateRowDoc memberCreateSucc;

		@Schema(description = "订单支付成功通知（交易提醒；content：order_id/pay_money/item_name/pay_date/receipt_type）")
		public PromotionsAliTemplateRowDoc paymentSucc;

		@Schema(description = "订单待支付提醒（交易提醒；content：order_id/pay_money/item_name/created/remarks；send_time_desc 4 键含延迟分钟）")
		public PromotionsAliTemplateRowDoc payOrdersRemind;

		@Schema(description = "订单发货提醒（交易提醒；content：order_id/delivery_corp/delivery_code/item_name）")
		public PromotionsAliTemplateRowDoc orderDeliverySucc;

		@Schema(description = "售后通知（交易提醒；content：order_id/refund_fee/remarks）")
		public PromotionsAliTemplateRowDoc aftersalesRefuse;

		@Schema(description = "优惠券领取通知（交易提醒；content：title/active_date/used_action/remarks）")
		public PromotionsAliTemplateRowDoc userGetCardSucc;

		@Schema(description = "报名结果通知（交易提醒；content：activity_name/review_result）")
		public PromotionsAliTemplateRowDoc registrationResultNotice;

		@Schema(description = "商品到货通知（会员提醒；content：item_name/notice）")
		public PromotionsAliTemplateRowDoc goodsArrivalNotice;
	}
}