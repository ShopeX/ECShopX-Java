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

package cn.shopex.ecshopx.payment.api.open.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信支付异步通知应答（**XML 字符串**，`application/xml`，**HTTP 恒 200**）。
 *
 * <p>本类仅用于把两个固定元素登记进 components；实际响应体是 XML 文本，
 * 形如 {@code <xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[]]></return_msg></xml>}。
 *
 * <p>return_code 只有 SUCCESS / FAIL 两种；**业务异常（BadRequestException/ResourceException）被吞掉**
 * 仍返回 SUCCESS；解析失败 → FAIL/invalid notify；其它异常 → FAIL/异常文案（无文案时 notify error）。
 * CDATA 结束符会被替换为插入空格的安全形式，避免截断应答。
 */
@Schema(
		name = "PaymentWxpayNotifyAck",
		description = "微信支付通知应答元素（实际为 XML 文本；HTTP 恒 200）")
public class PaymentWxpayNotifyAckDoc {

	@Schema(
			description = "应答码（SUCCESS 表示已接收；FAIL 表示微信应重投）",
			example = "SUCCESS",
			allowableValues = {"SUCCESS", "FAIL"})
	public String return_code;

	@Schema(
			description = "应答说明（成功为空串；失败为 invalid notify / 异常文案 / notify error）",
			example = "")
	public String return_msg;
}