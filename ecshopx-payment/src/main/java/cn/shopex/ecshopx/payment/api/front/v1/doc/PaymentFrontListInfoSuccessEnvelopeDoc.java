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
 * 仅 OpenAPI 文档；H5 支付列表详情成功信封（标准 ApiResult，payment front PaymentController.getPaymentSettingListInfo）。
 * 证据：getPaymentSettingListInfo → buildListInfoPayload —— data 恒 **5 键**：
 * list=支付方式行数组（与 /payment/list 同源，复用 PaymentFrontListRow；order_type 固定空串）
 * + is_adapay/is_wxpay/is_paypal/is_doumen_intl 布尔（按 pay_type_code **精确等值**判在——
 * 注意 wxpayjs/wxpayh5 等变体不命中 is_wxpay，仅字面 "wxpay" 命中）。
 * 副作用：无（只读 Redis + 配置 SELECT）。
 */
@Schema(name = "PaymentFrontListInfoSuccessEnvelope")
public class PaymentFrontListInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付列表详情（恒 5 键）")
	public PaymentFrontListInfoDataDoc data;

	@Schema(name = "PaymentFrontListInfoData")
	public static class PaymentFrontListInfoDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = PaymentFrontListSuccessEnvelopeDoc.PaymentFrontListRowDoc.class),
				arraySchema = @Schema(description = "支付方式行（与 /payment/list 同构；无可用通道 → []）"))
		public List<PaymentFrontListSuccessEnvelopeDoc.PaymentFrontListRowDoc> list;

		@Schema(description = "是否含 adapay（pay_type_code 精确等值）", example = "true")
		public Boolean is_adapay;

		@Schema(description = "是否含 wxpay（**仅字面 \"wxpay\" 命中**；wxpayjs/wxpayh5 等变体不命中）", example = "false")
		public Boolean is_wxpay;

		@Schema(description = "是否含 paypal", example = "false")
		public Boolean is_paypal;

		@Schema(description = "是否含 doumen_intl", example = "false")
		public Boolean is_doumen_intl;
	}
}