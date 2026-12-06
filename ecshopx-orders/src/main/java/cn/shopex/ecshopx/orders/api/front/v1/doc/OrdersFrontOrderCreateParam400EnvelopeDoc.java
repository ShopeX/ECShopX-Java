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
 * 仅 OpenAPI 文档；H5 创建订单支付参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案：身份证格式错误（iscrossborder=1）；疫情登记信息格式错误 / 疫情登记信息无效 / 登记姓名必填 /
 * 登记手机号格式错误 / 登记身份证号格式错误（epidemic_register_info 链）；
 * adapay支付方式  pay_channel必传；无此类型支付（未知 pay_type）；
 * 缺少会员open_id或者小程序appid参数（hfpay open_id/appid 空）；
 * 缺少付款码（wxpaypos/alipaypos：createOrder 组装 data 不透传 auth_code → 本端点选此二 pay_type 恒触发）；
 * Adapay/BSPay SDK 错误原文（BaseAdaPayException message / 支付失败）；
 * 推荐加购 7 条（同 OrdersFrontFreightFeeParam400Envelope）。
 */
@Schema(
		name = "OrdersFrontOrderCreateParam400Envelope",
		description = "创建订单支付参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontOrderCreateParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderCreateParam400DataDoc data;

	@Schema(name = "OrdersFrontOrderCreateParam400Data")
	public static class OrdersFrontOrderCreateParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "adapay支付方式  pay_channel必传")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}