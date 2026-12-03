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
 * 仅 OpenAPI 文档；支付配置保存成功信封（**标准 ApiResult**，PaymentController.setPaymentSetting:85）。
 * data 双形态（PaymentSettingSaveService.setPaymentSetting:94-148）：
 * 10 类渠道分支 → 恒 1 键 status（Boolean true）；
 * **point_pay 分支 → 整份积分规则对象（恒 12 键，见 PaymentSettingPointPayData；仅保存 point_pay_first，其余键忽略）**。
 * 副作用：各渠道 Redis 整体/合并写入 + wxpay/chinaumspay 启用标记 + offline pay_name 语言键 +
 * hfpay/chinaumspay 证书写磁盘 + adapay 操作日志 + **doumen_intl 开启关闭其它全部渠道** +
 * point_pay 双开关非全开时关闭积分佣金推广配置；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="trade.payment.setting.set")。
 */
@Schema(name = "PaymentSettingSaveSuccessEnvelope")
public class PaymentSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "保存结果：渠道分支恒 {status:true}；point_pay 分支为整份积分规则（12 键）",
			oneOf = {PaymentSettingSaveStatusDataDoc.class, PaymentSettingPointPayDataDoc.class})
	public Object data;

	@Schema(name = "PaymentSettingSaveStatusData", description = "渠道保存结果（恒 1 键）")
	public static class PaymentSettingSaveStatusDataDoc {

		@Schema(description = "固定布尔 true（已写入）", example = "true")
		public Boolean status;
	}
}