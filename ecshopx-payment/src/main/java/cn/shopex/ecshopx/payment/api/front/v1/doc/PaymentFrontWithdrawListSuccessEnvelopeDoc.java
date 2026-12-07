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
 * 仅 OpenAPI 文档；提现方式成功信封（标准 ApiResult，payment front PaymentController.getWithDrawList →
 * adapay FrontWithdrawPayTypeListService.getWithDrawList）。
 * data=提现方式行数组（行恒 2 键 {pay_type_code,pay_type_name}，i18n 名称 en-CN → en-US）：
 * alipay **恒在首位**；bankcard 仅 adapay 配置非空且开户 step=4；wechat 仅平台微信支付配置非空；
 * hfpay 仅汇付配置非空。至少 1 行（alipay）。
 * 副作用：无（只读 Redis + 开户步骤查询）。
 */
@Schema(name = "PaymentFrontWithdrawListSuccessEnvelope")
public class PaymentFrontWithdrawListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = PaymentFrontWithdrawListRowDoc.class),
			arraySchema = @Schema(description = "提现方式行（alipay 恒首位；bankcard/wechat/hfpay 条件行）"))
	public List<PaymentFrontWithdrawListRowDoc> data;

	@Schema(name = "PaymentFrontWithdrawListRow")
	public static class PaymentFrontWithdrawListRowDoc {

		@Schema(
				description = "提现方式代码（alipay 恒在；bankcard adapay 开户 step=4；wechat 平台微信配置非空；hfpay 汇付配置非空）",
				allowableValues = {"alipay", "bankcard", "wechat", "hfpay"},
				example = "alipay")
		public String pay_type_code;

		@Schema(description = "提现方式名称（i18n：支付宝/银行卡/微信支付/微信支付-汇付；en-CN 英文）", example = "支付宝")
		public String pay_type_name;
	}
}