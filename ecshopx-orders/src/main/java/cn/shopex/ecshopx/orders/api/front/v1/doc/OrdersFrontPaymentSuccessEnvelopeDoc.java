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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 发起支付成功信封（标准 ApiResult，front WxappPaymentController.payment）。
 * 证据：WxappPaymentService.payment → OrdersPaymentDoPaymentService.doPayment（与后台下单支付共用，
 * 通道形态并集见 OrdersPaymentData：本地完结/条码/微信 H5/PC/APP/JSAPI/支付宝/bspay/adapay/offline/paypal/doumen）——
 * 控制器恒覆写/追加 order_id（canonical 字符串）/team_id（orderInfo 键，可 null）/order_info（153 键订单树，pay_type 覆写最终通道）；
 * auth_code 有效时追加 auth_code 回显。
 * **本入口独有**：splitLogisticsItems 把 order_info.items 按 is_logistics（true/1）拆分为
 * items（普通行）+ **logistics_items**（物流行，恒数组）。
 * 副作用：UPDATE normal_orders.pay_type（+条件 pay_channel）；doPayment 内交易创建/积分扣减/预存款扣减/第三方统一下单等
 * （见 OrdersPaymentData 通道说明）；CZ 充值分支走 deposit_trade（见 OrdersFrontPaymentRechargeEnvelope）。
 */
@Schema(name = "OrdersFrontPaymentSuccessEnvelope")
public class OrdersFrontPaymentSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "支付结果（多通道形态并集见 OrdersPaymentData；order_info 内 items 拆分出 logistics_items 恒数组；"
					+ "延迟单已恢复/已支付路径仅 pay_status/order_id/pay_type 3 键。"
					+ "allOf 第二段 OrdersFrontPaymentData 为**描述段**：logistics_items 实际位于 order_info 内，非 data 顶层）",
			allOf = {OrdersPaymentDataDoc.class, OrdersFrontPaymentDataDoc.class})
	public Object data;

	/** 差量段：本入口 order_info 拆分说明（基底 OrdersPaymentData 已含通道键与 order_info）。 */
	@Schema(
			name = "OrdersFrontPaymentData",
			description = "H5 支付差量：order_info.items 仅普通行；logistics_items 为 is_logistics=true/1 的物流行数组（order_info 内键）")
	public static class OrdersFrontPaymentDataDoc {

		@Schema(
				description = "物流商品行数组（**order_info 内键**；is_logistics=true/1 的行自 items 拆出；无物流行 → []；"
						+ "元素结构与订单详情 items 行同源）",
				example = "[]")
		public Object logistics_items;
	}
}