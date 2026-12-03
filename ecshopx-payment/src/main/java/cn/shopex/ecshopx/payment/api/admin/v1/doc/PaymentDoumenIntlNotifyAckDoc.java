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
 * 仅 OpenAPI 文档；斗门国际异步通知应答（**裸 JSON {code,message}，非 ApiResult**，HTTP 恒 200，
 * DoumenIntlNotifyFacade.ack:157-162）。code/message 组合固定 5 种：
 * 00000000/SUCCESS（验签通过：回调成功、PENDING/RETRY_PENDING、未知状态忽略、幂等跳过、回调 Resource 异常吞掉）；
 * 10000001/INVALID_PAYLOAD（body 读取失败/JSON 解析失败/null）；
 * 10000002/MISSING_MERCHANT_ORDER_ID（merchantOrderId 非 String 或空白）；
 * 10000003/UNKNOWN_TRADE（trade 查无）；10000004/SIGNATURE_VERIFICATION_FAILED（X-Signature 与 MD5(body+secret) 不符）。
 */
@Schema(name = "PaymentDoumenIntlNotifyAck")
public class PaymentDoumenIntlNotifyAckDoc {

	@Schema(description = "应答码：00000000 成功 / 10000001 载荷无效 / 10000002 缺商户订单号 / 10000003 交易查无 / 10000004 验签失败",
			allowableValues = {"00000000", "10000001", "10000002", "10000003", "10000004"}, example = "00000000")
	public String code;

	@Schema(description = "应答文案：SUCCESS / INVALID_PAYLOAD / MISSING_MERCHANT_ORDER_ID / UNKNOWN_TRADE / SIGNATURE_VERIFICATION_FAILED",
			allowableValues = {"SUCCESS", "INVALID_PAYLOAD", "MISSING_MERCHANT_ORDER_ID", "UNKNOWN_TRADE", "SIGNATURE_VERIFICATION_FAILED"},
			example = "SUCCESS")
	public String message;
}