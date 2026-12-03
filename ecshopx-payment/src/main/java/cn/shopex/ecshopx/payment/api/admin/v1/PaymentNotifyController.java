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

package cn.shopex.ecshopx.payment.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentAlipayNotifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentAlipayNotifyBodyDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentAlipayNotifyIgnoredDoc;
import cn.shopex.ecshopx.payment.service.AlipayNotifyFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.PLAIN,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = false,
		notFound = false)
@Tag(name = "支付宝异步通知", description = "支付宝服务器异步回调入口（验签后按订单/储值分发）")
@RestController("paymentAdminV1PaymentNotify")
@RequestMapping("/api/v1")
public class PaymentNotifyController {

	private final AlipayNotifyFacade alipayNotifyFacade;

	public PaymentNotifyController(AlipayNotifyFacade alipayNotifyFacade) {
		this.alipayNotifyFacade = alipayNotifyFacade;
	}

	@Operation(
			summary = "支付宝异步通知",
			description =
					"鉴权面：**公开**——OperatorJwtAuthenticationFilter 对本 POST 路径显式放行，类无 @AdminAuth，不使用 Operator JWT；"
							+ "以支付宝公钥（Redis alipay 配置 ali_public_key）对通知参数 rsaCheckV1 验签（sign_type 缺省 RSA2）。"
							+ "入参 application/x-www-form-urlencoded（支付宝标准通知字段 + passback_params）："
							+ "**无 passback_params 键 → 直接 200 裸 JSON {\"data\":[]} 不处理**；"
							+ "charset 缺省 gb2312（ISO-8859-1 字节转码）；passback URL 解码 → query-string 解析出 "
							+ "company_id（必填）/attach（=depositRecharge 走储值分支）/pay_type（透传回调 options）。"
							+ "out_trade_no 查订单/储值单：查无/企业编号无效/与 passback company_id 不一致 → 嵌入 400；"
							+ "店铺收款主体（payment_subject=1）时用店铺 alipay 配置验签。"
							+ "**前置校验失败（验签 try 之前）→ HTTP 200 + data.status_code=400（DINGO_400）**：回传参数无法解码/格式错误、"
							+ "缺少/格式错误企业编号、订单/储值单不存在或企业编号无效、企业不一致、支付宝信息未配置，请联系商家。"
							+ "**验签阶段及之后的任何异常（缺 sign/验签失败/回调处理异常）被 try 捕获 → HTTP 200 空响应体（text/plain）**。"
							+ "**成功为 HTTP 200 纯文本 success（text/plain）**；trade_status TRADE_SUCCESS/TRADE_FINISHED → SUCCESS，"
							+ "其他原样透传支付回调（options：pay_type/transaction_id=trade_no）。"
							+ "副作用：验签通过后订单支付回调 applyTradePaymentAfterAlipay 或储值 rechargeCallback（改单据状态/后续流程）；"
							+ "类无 @ShopLog。security 置空覆盖分组默认 AdminBearer。",
			operationId = "alipay.notify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "支付宝异步通知表单（passback_params/out_trade_no/sign 关键；其余标准字段参与验签）",
							content =
									@Content(
											mediaType = "application/x-www-form-urlencoded",
											schema = @Schema(implementation = PaymentAlipayNotifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "form",
															value =
																	"passback_params=company_id%253D1%2526pay_type%253Dalipay&out_trade_no=1001"
																			+ "&trade_no=2023110122001400001&trade_status=TRADE_SUCCESS"
																			+ "&sign=BASE64_SIGNATURE&sign_type=RSA2&charset=utf-8"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：纯文本 success（验签+回调成功，text/plain）；空响应体（验签/回调异常被吞，text/plain）；"
								+ "裸 JSON {\"data\":[]}（缺 passback_params 键）；Dingo 信封 data.status_code=400（前置校验失败）。",
				content = {
					@Content(
							mediaType = "text/plain",
							schema = @Schema(type = "string"),
							examples = {
								@ExampleObject(name = "success", summary = "验签+回调成功", value = "success"),
								@ExampleObject(name = "inner-failure", summary = "验签/回调异常被吞（空体）", value = "")
							}),
					@Content(
							mediaType = "application/json",
							schema =
									@Schema(
											oneOf = {
												PaymentAlipayNotifyIgnoredDoc.class,
												PaymentAlipayNotifyBizFailEnvelopeDoc.class
											}),
							examples = {
								@ExampleObject(
										name = "ignored",
										summary = "缺 passback_params（裸 JSON）",
										value = "{\"data\":[]}"),
								@ExampleObject(
										name = "fail-company",
										summary = "passback 缺 company_id（嵌入 400）",
										value = "{\"data\":{\"message\":\"缺少企业编号\",\"status_code\":400}}"),
								@ExampleObject(
										name = "fail-config",
										summary = "支付宝配置缺失（嵌入 400）",
										value = "{\"data\":{\"message\":\"支付宝信息未配置，请联系商家\",\"status_code\":400}}")
							})
				}),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；前置 DB/Redis 异常未捕获走此形态"
								+ "（验签 try 内异常已捕获为空体 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/alipay/notify", name = "支付宝异步通知")
	public ResponseEntity<String> handle(@Parameter(hidden = true) HttpServletRequest request) {
		return alipayNotifyFacade.handle(request);
	}
}
