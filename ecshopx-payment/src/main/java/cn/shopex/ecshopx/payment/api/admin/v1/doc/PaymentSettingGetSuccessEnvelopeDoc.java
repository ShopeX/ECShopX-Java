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
 * 仅 OpenAPI 文档；支付配置成功信封（**标准 ApiResult**，PaymentController.getPaymentSetting:94）。
 * data 按 pay_type 11 分支异构（PaymentSettingReadService.getPaymentSetting:80-175）：
 * point_pay → 恒 12 键积分规则对象（无 []）；icbcpay → 已配置对象 / **未配置缺省 {is_open:true}**（无 []）；
 * 其余 9 类（wxpay/alipay/hfpay/adapay/offline_pay/bspay/chinaumspay/paypal/doumen_intl）→ 配置对象或 **[]**（未配置/解析为空）。
 * **越权软拒绝（ECX-10856）**：distributor 会话 JWT distributor_id≤0 或 ≠ 请求值、或请求 distributor_id>0 非本公司 →
 * **data=[]（仍 200，同未配置形状）**。paypal 店铺空回退平台；chinaums subKey dealer 优先；doumen_intl X-SecretKey 脱敏。
 * pay_type 缺失/空白/未知 → BadRequest「暂时不支持」→ HTTP 200 嵌入 422（GlobalExceptionHandler DINGO_422）。
 * 副作用：hfpay 证书文件同步写磁盘（失败仅记日志）；其余只读 Redis；GET 不触发 @ShopLog。
 * @Activated(routeAlias="trade.payment.setting.get")。
 */
@Schema(name = "PaymentSettingGetSuccessEnvelope")
public class PaymentSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "支付配置（按 pay_type 分支异构；多数分支未配置/越权软拒绝 → []）。"
					+ "wxpay 14 键上限 / alipay 4 键 / hfpay 13 键上限 / adapay 21 键 / offline_pay 5 键 / icbcpay 6 键（缺省 {is_open:true}）/ "
					+ "bspay 14 键 / chinaumspay 9 键 / paypal 5 键 / doumen_intl 5 键（X-SecretKey 脱敏）/ point_pay 恒 12 键",
			oneOf = {
				PaymentSettingWxpayDataDoc.class,
				PaymentSettingAlipayDataDoc.class,
				PaymentSettingHfpayDataDoc.class,
				PaymentSettingAdapayDataDoc.class,
				PaymentSettingOfflineDataDoc.class,
				PaymentSettingIcbcDataDoc.class,
				PaymentSettingBspayDataDoc.class,
				PaymentSettingChinaumsDataDoc.class,
				PaymentSettingPaypalDataDoc.class,
				PaymentSettingDoumenIntlDataDoc.class,
				PaymentSettingPointPayDataDoc.class
			})
	public Object data;
}