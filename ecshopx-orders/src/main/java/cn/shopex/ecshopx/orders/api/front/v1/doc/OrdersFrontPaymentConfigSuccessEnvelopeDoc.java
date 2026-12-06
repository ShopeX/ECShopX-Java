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
 * 仅 OpenAPI 文档；H5 获取支付参数成功信封（标准 ApiResult，front WxappPaymentController.doPayment）。
 * 证据：WxappPaymentService.doPayment:91-264 → OrdersPaymentDoPaymentService.doPayment(auth, data, isDiscount) ——
 * **直接返回通道支付参数**（OrdersPaymentData 多通道并集；本入口仅 wxpay/hfpay/deposit 三通道：
 * wxpay → JSAPI 拉起参数 appId/timeStamp/nonceStr/package/signType/paySign + trade_info；
 * hfpay → 汇付 JSAPI 参数；deposit → pay_status=true + trade_info 本地完结）。
 * **无 order_id/team_id/order_info 覆写**（区别于 /payment）；trade_info 恒 3 键。
 * 无 order_id 消费支付分支 isDiscount=true（会员折扣计算）；订单分支 false。
 * open_id/wxapp_appid：claims（openid/authorizer_appid 别名）→ 会员微信关联表回查；仍缺 → 400 缺少会员open_id或者小程序appid参数。
 * 副作用：deposit 通道预存款扣减/交易创建；wxpay/hfpay 第三方统一下单；无订单表 pay_type 回写（本入口不回写）。
 */
@Schema(name = "OrdersFrontPaymentConfigSuccessEnvelope")
public class OrdersFrontPaymentConfigSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "通道支付参数（wxpay/hfpay JSAPI 拉起键 + trade_info 3 键；deposit → pay_status=true + trade_info；"
					+ "并集字段见 OrdersPaymentData；无 order_info 等覆写键）",
			allOf = {OrdersPaymentDataDoc.class})
	public Object data;
}