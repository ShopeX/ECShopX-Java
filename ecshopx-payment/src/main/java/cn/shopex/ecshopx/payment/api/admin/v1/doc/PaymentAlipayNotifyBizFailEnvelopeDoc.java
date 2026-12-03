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
 * 仅 OpenAPI 文档；支付宝异步通知前置校验失败信封（HTTP 仍 200，类级 DINGO_400 →
 * GlobalExceptionHandler.dingoStyleError {data:{message,status_code:400}}；本控制器不在 orders Advice 包内）。
 * 仅覆盖**验签 try 块之前**抛出的 BadRequest：回传参数无法解码 / 回传参数格式错误 / 缺少企业编号 / 企业编号格式错误 /
 * 订单不存在或主键无效 / 订单企业编号无效 / 储值单不存在或主键无效 / 储值单企业编号无效 /
 * 订单企业与回调企业不一致 / 储值单企业与回调企业不一致 / 支付宝信息未配置，请联系商家（配置缺失或 app_id 空）。
 * **验签阶段及之后的异常被 try 捕获 → 200 空体（text/plain），不走本信封**。
 */
@Schema(
		name = "PaymentAlipayNotifyBizFailEnvelope",
		description = "前置校验失败（HTTP 200，data.status_code=400）")
public class PaymentAlipayNotifyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PaymentAlipayNotifyBizFailDataDoc data;

	@Schema(name = "PaymentAlipayNotifyBizFailData")
	public static class PaymentAlipayNotifyBizFailDataDoc {

		@Schema(description =
				"错误文案：回传参数无法解码 / 回传参数格式错误 / 缺少企业编号 / 企业编号格式错误 /"
						+ " 订单不存在或主键无效 / 订单企业编号无效 / 储值单不存在或主键无效 / 储值单企业编号无效 /"
						+ " 订单企业与回调企业不一致 / 储值单企业与回调企业不一致 / 支付宝信息未配置，请联系商家",
				example = "缺少企业编号")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}