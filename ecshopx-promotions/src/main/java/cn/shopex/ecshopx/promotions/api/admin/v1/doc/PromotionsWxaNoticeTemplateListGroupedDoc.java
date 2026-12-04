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
 * 仅 OpenAPI 文档；data.list——按 scenes_name 键控的模板 Map（键=场景名，值=13/14 键行）。
 * 键集证据 WxaTemplateSceneDefinitions.ORDERED_ENTRIES（注册序，按 template_name 白名单过滤）：
 * memberCreateSucc/paymentSucc/reservationRemind/reservationSucc/payOrdersRemind/orderDeliverySucc/aftersalesRefuse/aftersalesSuccess/
 * userGetCardSucc/registrationResultNotice/registrationActivityNotice/goodsArrivalNotice/member_signin_reminder。
 */
@Schema(name = "PromotionsWxaNoticeTemplateListGrouped")
public class PromotionsWxaNoticeTemplateListGroupedDoc {

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc memberCreateSucc;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc paymentSucc;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc reservationRemind;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc reservationSucc;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc payOrdersRemind;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc orderDeliverySucc;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc aftersalesRefuse;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc aftersalesSuccess;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc userGetCardSucc;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc registrationResultNotice;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc registrationActivityNotice;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc goodsArrivalNotice;

	@Schema(description = "场景行（13/14 键）")
	public PromotionsWxaNoticeTemplateRowDoc member_signin_reminder;
}
