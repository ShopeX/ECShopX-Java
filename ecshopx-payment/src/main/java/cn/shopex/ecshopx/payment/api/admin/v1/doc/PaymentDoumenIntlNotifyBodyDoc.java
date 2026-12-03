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
 * 仅 OpenAPI 文档；斗门国际异步通知请求体（**JSON 原文**，DoumenIntlNotifyController.handle →
 * DoumenIntlNotifyFacade.handle:59-153）。读取 3 键：
 * merchantOrderId（**必填 String 非空白**，否则 ack 10000002；trade 查无 → ack 10000003）；
 * status（SUCCEED → 支付回调 SUCCESS〔trade 已 SUCCESS 幂等跳过〕；FAILED → PAYERROR〔已 PAYERROR/SUCCESS 跳过〕；
 * PENDING/RETRY_PENDING → 直接 ack 成功；其他值忽略仍 ack 成功）；
 * id（→ options.transaction_id，null → 空串）。
 * 验签：header X-Signature 与 MD5(rawBody + 公司 X-SecretKey) 小写比对（失败 → ack 10000004）；
 * body 读取/JSON 解析失败 → ack 10000001。**整个 body 原文参与验签**，其余网关字段透传不读取。
 */
@Schema(name = "PaymentDoumenIntlNotifyBody")
public class PaymentDoumenIntlNotifyBodyDoc {

	@Schema(description = "商户订单号（**必填 String 非空白**；缺失 → code 10000002；trade 查无 → 10000003）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
	public String merchantOrderId;

	@Schema(description = "网关交易状态（SUCCEED → SUCCESS 回调；FAILED → PAYERROR 回调；PENDING/RETRY_PENDING 直接应答；其他忽略；均幂等）",
			example = "SUCCEED")
	public String status;

	@Schema(description = "网关交易 ID（透传 options.transaction_id；null → 空串）", example = "DM20231101001")
	public Object id;
}