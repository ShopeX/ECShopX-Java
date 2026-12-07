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

package cn.shopex.ecshopx.payment.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 支付列表成功信封（标准 ApiResult，payment front PaymentController.getPaymentSettingList）。
 * 证据：FrontPaymentSettingReadService.getPaymentSettingList:101-188 —— data=**支付方式行数组**：
 * 行 2 固定键 {pay_type_code,pay_type_name} + **条件 pay_channel**（adapay/bspay 通道行恒有：
 * wx_pub/wx_lite/wx_qr/alipay_wap/alipay_qr/alipay）。
 * platform 分支（alipaymini/wxPlatform/h5/app/pc/其余 default）决定候选通道；
 * paypal/doumen_intl 仅 international/h5/pc；offline_pay 按 is_open（h5 语言覆盖 pay_name）；
 * deposit（order_type≠normal_employee_purchase 且余额支付开）；point（数云 OEM 且积分开，可置顶）。
 * pay_type_name 随 en-CN 切片中英文。无可用通道 → []。
 * 副作用：无（只读 Redis + 配置 SELECT）。
 */
@Schema(name = "PaymentFrontListSuccessEnvelope")
public class PaymentFrontListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = PaymentFrontListRowDoc.class),
			arraySchema = @Schema(description = "支付方式行（2 固定键 + 条件 pay_channel；无可用通道 → []）"))
	public List<PaymentFrontListRowDoc> data;

	/** 支付方式行。证据：getPaymentSettingList 各 append 分支。 */
	@Schema(name = "PaymentFrontListRow")
	public static class PaymentFrontListRowDoc {

		@Schema(
				description = "支付方式代码（wxpayjs/wxpayh5/wxpayapp/wxpaypc/alipaymini/alipayh5/alipayapp/adapay/bspay/"
						+ "offline_pay/paypal/doumen_intl/deposit/point 等，按 platform 分支与配置开关）",
				example = "wxpayh5")
		public String pay_type_code;

		@Schema(
				description = "支付通道（**条件键**：仅 adapay/bspay 行输出——wx_pub/wx_lite/wx_qr/alipay_wap/alipay_qr/alipay）",
				example = "wx_lite")
		public String pay_channel;

		@Schema(description = "支付方式名称（en-CN 英文切片；offline_pay 取配置 pay_name〔h5 语言覆盖〕）", example = "微信支付")
		public String pay_type_name;
	}
}