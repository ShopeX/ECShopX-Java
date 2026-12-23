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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，OrderController.getOrderSetting:1832）。
 * data 恒 9 键（OrderValiditySettingRedisReadService.readPlatformSetting:41-64——Redis hash order_validity_setting
 * field={companyId} JSON 解码 + OrderValiditySettingDefaults.DEFAULTS 逐键兜底〔缺失/null 补默认；解码失败全默认〕；
 * 存储值类型透传，order_finish_time 可存原串）。语义证据：AdminOrderValiditySettingSetService.setOrderSetting:54-97
 * （order_cancel_time 分钟〔≥5 校验〕、auto_aftersales/offline_aftersales 布尔、is_refund_freight 0/1）。
 * 副作用：无（只读 Redis）；GET 不触发 @ShopLog。@Activated(routeAlias="orders.setting.get")。
 */
@Schema(name = "OrdersSettingGetSuccessEnvelope")
public class OrdersSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单配置（恒 9 键，缺失补默认）")
	public OrdersSettingGetDataDoc data;

	@Schema(name = "OrdersSettingGetData")
	public static class OrdersSettingGetDataDoc {

		@Schema(description = "订单自动完成时间（天；默认 7；存储原值透传，可为数字或字符串）", example = "7")
		public Object order_finish_time;

		@Schema(description = "订单自动取消时间（**分钟**；默认 15；设置端校验 ≥5）", example = "15")
		public Integer order_cancel_time;

		@Schema(description = "未支付订单小程序通知开关（0/1；默认 0；设置端不写此键，历史存储值透传）", example = "0")
		public Integer notpay_order_wxapp_notice;

		@Schema(description = "最晚售后时间（天；默认 0=不限制）", example = "0")
		public Integer latest_aftersale_time;

		@Schema(description = "售后自动关闭时间（天；默认 7；历史存储值透传）", example = "7")
		public Integer aftersale_close_time;

		@Schema(description = "自动拒绝退款时间（天；默认 0=关闭）", example = "0")
		public Integer auto_refuse_time;

		@Schema(description = "自动审批同意售后（布尔；默认 false；开启需 ERP 校验且无待审核取消申请）", example = "false")
		public Boolean auto_aftersales;

		@Schema(description = "线下售后开关（布尔；默认 false；仅 true/\"true\" 开启）", example = "false")
		public Boolean offline_aftersales;

		@Schema(description = "退款是否退运费（0/1；默认 0；置 1 时设置端发布自动退运费事件）", example = "0")
		public Integer is_refund_freight;

		@Schema(description = "后生成订单开关（0 先生成订单，1 支付成功后再生成；缺省 0）", example = "0")
		public Object create_order_after_pay;
	}
}