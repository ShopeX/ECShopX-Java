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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayCallbackBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayCallbackBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayCallbackServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayCallbackSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.callback.BsPayCallbackOrchestratorService;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱支付回调", description = "汇付斗拱支付/提现异步通知（RSA 验签，公开端点）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = false,
		notFound = false)
@RestController("bspayCallBackAdminV1")
@RequestMapping("/api/v1/bspay")
public class CallBackController {

	private final BsPayCallbackOrchestratorService orchestrator;

	public CallBackController(BsPayCallbackOrchestratorService orchestrator) {
		this.orchestrator = orchestrator;
	}

	@Operation(
			summary = "斗拱支付/提现异步回调",
			description =
					"**公开端点**：OperatorJwtAuthenticationFilter 对 POST /api/v1/bspay/callback/** 直接放行，"
							+ "无 AdminAuth/JWT；安全由 RSA 验签保证（SHA256withRSA，sign Base64 对 resp_data 原文，"
							+ "配置公钥 bspay.callback.rsa-public-key）。"
							+ " 事件白名单（路径 eventType）：pay.wx_lite / pay.wx_pub / pay.wx_qr / pay.alipay_wap /"
							+ " pay.alipay_qr → 支付通知；withdraw.bspay → 提现通知；其他报「unknown type」。"
							+ " 校验顺序：公钥未配置「支付回调公钥未配置」→ 验签失败「签名验证失败」→ 白名单 →"
							+ " resp_data JSON 解析失败「回调数据无效」。"
							+ " 支付分支：按 req_seq_id 查交易单（查无「未查询到更新数据」），整包 resp_data 存 inital_response；"
							+ "trade_state 非 NOTPAY 报「更新已处理，不需要更新」（幂等拒绝）；trans_stat=S 置 SUCCESS 并生成"
							+ " trade_no（MMdd-序号，Redis 日计数）、否则 PAYERROR；pay_type=bspay、pay_channel=事件第二段、"
							+ "bank_type=wx_response.bank_type。"
							+ " 提现分支：按 req_seq_id 查提现单（查无仅日志仍返回成功）；已成功幂等跳过；"
							+ "trans_status S→4 成功/F→5 失败（failure_reason=错误码+描述）/P→3 处理中/其他忽略。"
							+ " 成功响应为**裸 {\"data\":inner}**（非 ApiResult）：支付 inner=[\"success\"]、提现 inner={success:true}。"
							+ " 失败：HTTP 200 + data.status_code=422 Dingo 信封。",
			operationId = "bspay.callback",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "斗拱回调报文（resp_data JSON 字符串 + RSA 签名）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayCallbackBodyDoc.class),
											examples =
													@ExampleObject(
															name = "payment-notify",
															summary = "支付成功通知（签名为演示密钥对生成，勿在任何环境使用）",
															value =
																	"{\"resp_data\":\"{\\\"req_seq_id\\\":\\\"tx1\\\",\\\"trans_stat\\\":\\\"S\\\",\\\"out_trans_id\\\":\\\"demo-out-trans-id\\\"}\","
																			+ "\"sign\":\"PFbm9xedmw91UMxlgGse2BtO///m5lpZPyyIf6+XHODTm1PIO5gcuX0zKwjHKtzxEoElrD5NQ0zVD0hG5l/uMYV2UvZzV0JaazUXaCw4lnDmeLFYOWgX6m+2/Jjif680fOvVoQ+Ckhx6jp1P/A8ZHxRpYoRGGOOYyc5ltUClqLy6MaRwJKEF9FxqyvvutIqCQ7VCL7jqqac/BVUWvM726tPJXMqcEvVX5f/VBgIpI6Rec2NtIIbRygqzAw3sPIqfLwg4zn75Ea/Mx4yIe0+VhiQnKXGfW9gcu5f5QhmtFHKbPP/Ef3egv90ZBKj7IKUHhbVhU+scOtIE9F7aqfH0Ng==\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {\"data\":[\"success\"]}（支付）或 {\"data\":{\"success\":true}}（提现）；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayCallbackSuccessEnvelopeDoc.class,
													BsPayCallbackBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-payment",
											summary = "支付通知受理成功",
											value = "{\"data\":[\"success\"]}"),
									@ExampleObject(
											name = "success-withdraw",
											summary = "提现通知受理成功（含查无提现单的幂等成功）",
											value = "{\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-no-public-key",
											summary = "公钥未配置（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"支付回调公钥未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sign",
											summary = "验签失败",
											value = "{\"data\":{\"message\":\"签名验证失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unknown-type",
											summary = "事件类型不在白名单",
											value = "{\"data\":{\"message\":\"unknown type\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-data",
											summary = "resp_data 解析失败/req_seq_id 缺失",
											value = "{\"data\":{\"message\":\"回调数据无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-processed",
											summary = "交易单已处理（幂等拒绝）",
											value = "{\"data\":{\"message\":\"更新已处理，不需要更新\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayCallbackServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@Activated(routeAlias = "bspay.callback")
	@PostMapping("/callback/{eventType}")
	public ResponseEntity<Object> handle(
			@Parameter(
							description = "事件类型（白名单：pay.wx_lite/pay.wx_pub/pay.wx_qr/pay.alipay_wap/pay.alipay_qr/withdraw.bspay；其他报「unknown type」）",
							required = true,
							example = "pay.wx_lite")
					@PathVariable("eventType") String eventType,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object inner = orchestrator.handle(eventType, body == null ? Map.of() : body);
		return ResponseEntity.ok(Map.of("data", inner));
	}
}
