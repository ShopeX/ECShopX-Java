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
 * 仅 OpenAPI 文档；银联商务异步通知请求（application/x-www-form-urlencoded，银联服务器 POST；
 * ChinaumsNotifyController.handle → ChinaumsNotifyFacade.handle → ChinaumsAsyncNotifyVerificationService.verify）。
 * 验签：除 sign 外全部参数按键名字典序 k=v&amp; 组串（null 值跳过，空串参与）+ notify-md5-key → SHA-256 大写十六进制比对 sign。
 * merOrderId：**去掉前 4 位**得 out_trade_no（长度≤4 → 空串）；targetOrderId → options.transaction_id；
 * status：TRADE_SUCCESS → SUCCESS 走支付回调；**TRADE_REFUND → 直接返回 SUCCESS 不处理**；其他原样透传。
 * 验签/回调任何异常 → 200 纯文本 FAILED（无错误信封）。
 */
@Schema(name = "PaymentChinaumsNotifyBody")
public class PaymentChinaumsNotifyBodyDoc {

	@Schema(description = "签名（**必填**；除 sign 外参数字典序组串+密钥 SHA-256 大写比对；缺失/失败 → 200 FAILED）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "A1B2C3D4E5F6...")
	public String sign;

	@Schema(description = "商户订单号（**前 4 位为平台前缀，去掉后作 out_trade_no**；长度≤4 → 空串）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "31941001")
	public String merOrderId;

	@Schema(description = "银联目标订单号（透传 options.transaction_id；缺失 → 空串）", example = "2023110122001400001")
	public String targetOrderId;

	@Schema(description = "交易状态（TRADE_SUCCESS → SUCCESS 支付回调；**TRADE_REFUND 直接应答 SUCCESS 不处理**；其他原样透传）",
			example = "TRADE_SUCCESS")
	public String status;
}