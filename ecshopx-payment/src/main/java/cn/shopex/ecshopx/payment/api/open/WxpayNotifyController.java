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

package cn.shopex.ecshopx.payment.api.open;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.payment.api.open.doc.PaymentWxpayNotifyAckDoc;
import cn.shopex.ecshopx.payment.api.open.doc.PaymentWxpayNotifyBodyDoc;
import cn.shopex.ecshopx.payment.service.WxpayNotifyFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "支付-微信支付回调", description = "微信支付 V2 异步通知（公开回调，XML 报文与 XML 应答）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.PLAIN,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = false,
		notFound = false)
@RestController("paymentOpenWxpayNotify")
@RequestMapping("/wechatAuth/wxpay")
public class WxpayNotifyController {

	private final WxpayNotifyFacade wxpayNotifyFacade;

	public WxpayNotifyController(WxpayNotifyFacade wxpayNotifyFacade) {
		this.wxpayNotifyFacade = wxpayNotifyFacade;
	}

	@Operation(
			summary = "微信支付异步通知",
			description =
					"鉴权面：**公开回调**（`/wechatAuth/**` 被 OperatorJwtAuthenticationFilter 直接放行；"
							+ "POS/前台过滤器均不介入）；`api.open` 包**不属于 admin/front/openapi 分组**，"
							+ "仅出现在默认规格 `/v3/api-docs`。**真实性由微信 MD5 验签保证**，非 token。"
							+ "**入参为原始 XML body**（自行读 inputStream，无 @RequestParam/@RequestBody）："
							+ "取根元素下全部一级子元素为键值；**禁用 DOCTYPE**；解析失败/空 → FAIL invalid notify。"
							+ "定位公司：appid → 授权方公司，回落 Redis（trade_type=APP 用 APP 支付映射键，"
							+ "再回落服务商映射键）；仍无或 API 密钥缺失 → FAIL「微信支付信息未配置，请联系商家」。"
							+ "**验签**：除 sign 外全部非空字段字典序拼串 + `&key={API密钥}` 取 MD5 大写，忽略大小写比较；"
							+ "缺 sign / 空报文 → FAIL「无效的微信支付通知」，不匹配 → FAIL「微信支付验签失败」。"
							+ "**attach** 为 URL 编码 query 串：attach=depositRecharge → 预存款充值回调，"
							+ "否则走订单支付回调；pay_type 取自 attach（缺失写空串）；"
							+ "bank_type/transaction_id/total_fee 缺失时补 null。"
							+ "状态：result_code=SUCCESS（忽略大小写）→ SUCCESS，否则取 trade_state（空则 PAYERROR）。"
							+ "**响应恒 HTTP 200 的 XML**（return_code/return_msg 两个 CDATA 元素）；"
							+ "**下游 BadRequestException/ResourceException 被吞掉仍回 SUCCESS**（幂等重投友好）；"
							+ "其它异常 → FAIL + 异常文案（无文案用 notify error）。"
							+ "**副作用**：更新订单支付状态或预存款充值入账（下游端口），读取 Redis 支付配置。",
			operationId = "wechatAuth.wxpay.notify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "微信支付 V2 通知 XML（一级子元素即字段；全部非空字段参与验签）",
							content = {
								@Content(
										mediaType = "application/xml",
										schema = @Schema(implementation = PaymentWxpayNotifyBodyDoc.class),
										examples =
												@ExampleObject(
														name = "notify-xml",
														value =
																"<xml><appid><![CDATA[wx1234567890abcdef]]></appid>"
																		+ "<mch_id><![CDATA[1900000109]]></mch_id>"
																		+ "<nonce_str><![CDATA[5K8264ILTKCH16CQ2502SI8ZNMTM67VS]]></nonce_str>"
																		+ "<result_code><![CDATA[SUCCESS]]></result_code>"
																		+ "<return_code><![CDATA[SUCCESS]]></return_code>"
																		+ "<trade_type><![CDATA[JSAPI]]></trade_type>"
																		+ "<out_trade_no><![CDATA[20261208000123]]></out_trade_no>"
																		+ "<transaction_id><![CDATA[4200001234202612080000000001]]></transaction_id>"
																		+ "<total_fee><![CDATA[101]]></total_fee>"
																		+ "<bank_type><![CDATA[CMB_CREDIT]]></bank_type>"
																		+ "<attach><![CDATA[attach%3DdepositRecharge%26pay_type%3Dwxpay]]></attach>"
																		+ "<time_end><![CDATA[20261208120000]]></time_end>"
																		+ "<sign><![CDATA[C380BEC2BFD727A4B6845133519F3AD6]]></sign></xml>")),
								@Content(
										mediaType = "text/xml",
										schema = @Schema(implementation = PaymentWxpayNotifyBodyDoc.class)),
								@Content(
										mediaType = "text/plain",
										schema = @Schema(implementation = PaymentWxpayNotifyBodyDoc.class)),
								@Content(
										mediaType = "*/*",
										schema = @Schema(implementation = PaymentWxpayNotifyBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"**恒 HTTP 200**，body 为 XML 文本（非 JSON）：成功 SUCCESS/空说明；"
								+ "解析失败 FAIL/invalid notify；配置或验签失败 FAIL/对应文案；其它异常 FAIL/异常文案。",
				content =
						@Content(
								mediaType = "application/xml",
								schema = @Schema(implementation = PaymentWxpayNotifyAckDoc.class),
								examples = {
									@ExampleObject(
											name = "ack-success",
											summary = "已受理（含下游业务异常被吞掉的情况）",
											value = "<xml><return_code><![CDATA[SUCCESS]]></return_code>"
													+ "<return_msg><![CDATA[]]></return_msg></xml>"),
									@ExampleObject(
											name = "ack-invalid",
											summary = "报文无法解析",
											value = "<xml><return_code><![CDATA[FAIL]]></return_code>"
													+ "<return_msg><![CDATA[invalid notify]]></return_msg></xml>"),
									@ExampleObject(
											name = "ack-sign-fail",
											summary = "验签失败",
											value = "<xml><return_code><![CDATA[FAIL]]></return_code>"
													+ "<return_msg><![CDATA[微信支付验签失败]]></return_msg></xml>"),
									@ExampleObject(
											name = "ack-unconfigured",
											summary = "公司或 API 密钥未配置",
											value = "<xml><return_code><![CDATA[FAIL]]></return_code>"
													+ "<return_msg><![CDATA[微信支付信息未配置，请联系商家]]></return_msg></xml>")
								}))
	})
	@PostMapping(
			value = "/notify",
			name = "微信支付异步通知",
			consumes = {MediaType.APPLICATION_XML_VALUE, "text/xml", MediaType.TEXT_PLAIN_VALUE, MediaType.ALL_VALUE},
			produces = MediaType.APPLICATION_XML_VALUE)
	public ResponseEntity<String> handle(@Parameter(hidden = true) HttpServletRequest request) {
		return wxpayNotifyFacade.handle(request);
	}
}
