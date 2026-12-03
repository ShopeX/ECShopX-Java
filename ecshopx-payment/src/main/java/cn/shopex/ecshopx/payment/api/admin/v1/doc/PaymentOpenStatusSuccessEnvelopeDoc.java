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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付开关成功信封（**标准 ApiResult**，PaymentController.getPaymentOpenStatus:113）。
 * data 恒 3 键 wxpay/alipay/chinaumspay，各恒 1 键 is_open（Boolean；
 * CompanyPaymentOpenStatusReadService.getOpenStatus:41-60）：
 * 读**平台级** Redis 配置（wxpay/alipay distributor_id=0；chinaums subKey=""），is_open 归一化
 * （Boolean 原样 / 字符串 true・1・yes・on 忽略大小写 / Number≠0 → true；缺失/解析失败 → false）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.payment.open.status.get")。
 */
@Schema(name = "PaymentOpenStatusSuccessEnvelope")
public class PaymentOpenStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付开关（恒 3 键）")
	public PaymentOpenStatusDataDoc data;

	@Schema(name = "PaymentOpenStatusData")
	public static class PaymentOpenStatusDataDoc {

		@Schema(description = "微信支付开关（平台级配置）")
		public PaymentOpenStatusChannelDoc wxpay;

		@Schema(description = "支付宝开关（平台级配置）")
		public PaymentOpenStatusChannelDoc alipay;

		@Schema(description = "银联商务开关（平台级配置）")
		public PaymentOpenStatusChannelDoc chinaumspay;
	}

	@Schema(name = "PaymentOpenStatusChannel", description = "渠道开关（恒 1 键）")
	public static class PaymentOpenStatusChannelDoc {

		@Schema(description = "是否开启（Boolean；is_open 归一化：true/1/yes/on 忽略大小写、Number≠0 → true；缺失/解析失败 → false）",
				example = "false")
		public Boolean is_open;
	}
}