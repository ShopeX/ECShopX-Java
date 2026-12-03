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
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentChinaumsNotifyBodyDoc;
import cn.shopex.ecshopx.payment.service.ChinaumsNotifyFacade;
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
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = false,
		notFound = false)
@Tag(name = "银联商务异步通知", description = "银联商务服务器异步回调入口（SHA-256 验签后支付回调）")
@RestController("paymentAdminV1ChinaumsNotify")
@RequestMapping("/api/v1")
public class ChinaumsNotifyController {

	private final ChinaumsNotifyFacade chinaumsNotifyFacade;

	public ChinaumsNotifyController(ChinaumsNotifyFacade chinaumsNotifyFacade) {
		this.chinaumsNotifyFacade = chinaumsNotifyFacade;
	}

	@Operation(
			summary = "银联商务异步通知",
			description =
					"鉴权面：**公开**——OperatorJwtAuthenticationFilter 对本 POST 路径显式放行，类无 @AdminAuth，不使用 Operator JWT；"
							+ "验签：除 sign 外全部参数按键名字典序 k=v& 组串（null 跳过、空串参与、无末尾 &）+ 平台密钥"
							+ "（ecshopx.ums.notify-md5-key）→ SHA-256 大写十六进制与 sign 恒时比对。"
							+ "入参 application/x-www-form-urlencoded：sign（必填）、merOrderId（**去掉前 4 位平台前缀**得 out_trade_no，"
							+ "长度≤4 → 空串）、targetOrderId（→ options.transaction_id）、status。"
							+ "status：TRADE_SUCCESS → SUCCESS 走支付回调 applyTradePaymentAfterChinaums（pay_type 恒 chinaums）；"
							+ "**TRADE_REFUND → 直接应答 SUCCESS 不做处理**；其他原样透传回调。"
							+ "**成功为 HTTP 200 纯文本 SUCCESS（text/plain）**；"
							+ "**验签/回调任何异常（缺 sign、密钥未配置、验签失败、回调异常）被 try 捕获 → HTTP 200 纯文本 FAILED**"
							+ "（无错误信封；类级 badRequest=NONE 实际不可达）。"
							+ "副作用：验签通过后订单支付回调（改单据状态/后续流程）；类无 @ShopLog。security 置空覆盖分组默认 AdminBearer。",
			operationId = "chinaums.notify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "银联商务异步通知表单（sign/merOrderId 关键；其余银联标准字段参与验签）",
							content =
									@Content(
											mediaType = "application/x-www-form-urlencoded",
											schema = @Schema(implementation = PaymentChinaumsNotifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "form",
															value =
																	"merOrderId=31941001&targetOrderId=2023110122001400001"
																			+ "&status=TRADE_SUCCESS&sign=A1B2C3D4E5F6"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 纯文本双值（text/plain）：SUCCESS（验签+回调成功，或 TRADE_REFUND 直接应答）；"
								+ "FAILED（缺 sign / 密钥未配置 / 验签失败 / 回调异常，全部被捕获，无错误信封）。",
				content =
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string", allowableValues = {"SUCCESS", "FAILED"}),
								examples = {
									@ExampleObject(name = "success", summary = "验签+回调成功（或 TRADE_REFUND）", value = "SUCCESS"),
									@ExampleObject(name = "failed", summary = "验签/回调异常被吞", value = "FAILED")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；本端点异常几乎全被 try 捕获为 FAILED，"
								+ "仅参数读取阶段异常可能走此形态。",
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
	@PostMapping(value = "/chinaums/notify", name = "银联商务异步通知")
	public ResponseEntity<String> handle(@Parameter(hidden = true) HttpServletRequest request) {
		return chinaumsNotifyFacade.handle(request);
	}
}
