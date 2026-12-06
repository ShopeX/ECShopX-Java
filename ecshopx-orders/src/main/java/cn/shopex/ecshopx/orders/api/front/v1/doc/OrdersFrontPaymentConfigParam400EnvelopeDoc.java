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
 * 仅 OpenAPI 文档；H5 获取支付参数参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappPaymentService.doPayment）：请选择消费门店（无 order_id 且 poiid/shop_id 任一空白）；
 * 请输入正确的消费金额（无 order_id 且 total_fee≤0/非数字）；缺少会员open_id或者小程序appid参数（claims 与微信关联回查后仍缺）；
 * 请选择支付方式（pay_type 非 wxpay/hfpay/deposit）；订单号不存在（订单分支非 Long）。
 * **嵌入 422**：当前订单不存在/当前订单不需要支付/您所选的店铺已关闭 及通道系列（见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontPaymentConfigParam400Envelope",
		description = "获取支付参数参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontPaymentConfigParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPaymentConfigParam400DataDoc data;

	@Schema(name = "OrdersFrontPaymentConfigParam400Data")
	public static class OrdersFrontPaymentConfigParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举 5 条）", example = "请选择支付方式")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}