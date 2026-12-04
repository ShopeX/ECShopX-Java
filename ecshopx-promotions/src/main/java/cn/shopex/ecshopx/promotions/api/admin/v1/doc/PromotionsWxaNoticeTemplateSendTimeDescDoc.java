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
 * 仅 OpenAPI 文档；send_time_desc 对象（DB JSON 解析；空白/非法 → {}）。
 * 固定键证据 WxaTemplateSceneDefinitions.desc/descReservation/descPayOrders/descRegistrationActivity。
 */
@Schema(name = "PromotionsWxaNoticeTemplateSendTimeDesc")
public class PromotionsWxaNoticeTemplateSendTimeDescDoc {

	@Schema(description = "触发时机标题（如 订单支付后触发 / 预约到期前 / 买家下单 / 活动开始前）", example = "订单支付后触发")
	public String title;

	@Schema(description = "【条件键】可选提前量列表（分钟；registrationActivityNotice 为小时）", example = "[5,10,15,20,30,60,120,180]")
	public java.util.List<Integer> time_list;

	@Schema(description = "【条件键】默认提前量", example = "10")
	public Integer value;

	@Schema(description = "【条件键】时间单位（registrationActivityNotice=小时）", example = "小时")
	public String time_unit;

	@Schema(description = "【条件键】后缀文案（如 未付款触发 / ，触发通知）", example = "未付款触发")
	public String end_title;
}
