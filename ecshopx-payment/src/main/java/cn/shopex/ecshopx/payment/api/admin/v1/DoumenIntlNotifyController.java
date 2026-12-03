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
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentDoumenIntlNotifyAckDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentDoumenIntlNotifyBodyDoc;
import cn.shopex.ecshopx.payment.service.DoumenIntlNotifyFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.PLAIN,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = false,
		notFound = false)
@Tag(name = "斗门国际异步通知", description = "斗门国际服务器异步回调入口（MD5 验签后按状态幂等回调）")
@RestController("paymentAdminV1DoumenIntlNotify")
@RequestMapping("/api/v1")
public class DoumenIntlNotifyController {

	private final DoumenIntlNotifyFacade doumenIntlNotifyFacade;

	public DoumenIntlNotifyController(DoumenIntlNotifyFacade doumenIntlNotifyFacade) {
		this.doumenIntlNotifyFacade = doumenIntlNotifyFacade;
	}

	@Operation(
			summary = "斗门国际异步通知",
			description =
					"鉴权面：**公开**——OperatorJwtAuthenticationFilter 对本 POST 路径显式放行，类无 @AdminAuth，不使用 Operator JWT；"
							+ "验签：header X-Signature 与 MD5(**rawBody 原文** + 公司 Redis 配置 X-SecretKey) 小写比对。"
							+ "入参 JSON body 读 3 键：merchantOrderId（**必填 String 非空白**）、status、id（→ options.transaction_id）。"
							+ "处理：body 读取/解析失败 → ack 10000001；merchantOrderId 缺失 → 10000002；trade 查无 → 10000003；"
							+ "验签失败 → 10000004；PENDING/RETRY_PENDING → 直接成功应答；"
							+ "SUCCEED → 回调 SUCCESS（trade 已 SUCCESS 幂等跳过）；FAILED → 回调 PAYERROR（已 PAYERROR/SUCCESS 跳过）；"
							+ "其他状态忽略仍成功应答；**回调 ResourceException 吞掉记日志仍成功应答**。"
							+ "**应答恒 HTTP 200 裸 JSON {code,message}（非 ApiResult）**：成功 00000000/SUCCESS。"
							+ "副作用：验签通过后订单支付回调 applyTradePayment（pay_type 恒 doumen_intl）；类无 @ShopLog。"
							+ "security 置空覆盖分组默认 AdminBearer。",
			operationId = "doumen.intl.notify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "斗门国际异步通知 JSON（merchantOrderId 必填；整个原文参与 MD5 验签）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PaymentDoumenIntlNotifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"merchantOrderId\":\"1001\",\"status\":\"SUCCEED\",\"id\":\"DM20231101001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 裸 JSON {code,message}（恒 200，无错误 HTTP 状态）：00000000/SUCCESS（成功/幂等/忽略）；"
								+ "10000001/INVALID_PAYLOAD；10000002/MISSING_MERCHANT_ORDER_ID；10000003/UNKNOWN_TRADE；"
								+ "10000004/SIGNATURE_VERIFICATION_FAILED。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PaymentDoumenIntlNotifyAckDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "受理成功（含幂等/忽略态）",
											value = "{\"code\":\"00000000\",\"message\":\"SUCCESS\"}"),
									@ExampleObject(
											name = "invalid-payload",
											summary = "body 读取/解析失败",
											value = "{\"code\":\"10000001\",\"message\":\"INVALID_PAYLOAD\"}"),
									@ExampleObject(
											name = "missing-order-id",
											summary = "缺 merchantOrderId",
											value = "{\"code\":\"10000002\",\"message\":\"MISSING_MERCHANT_ORDER_ID\"}"),
									@ExampleObject(
											name = "unknown-trade",
											summary = "交易查无",
											value = "{\"code\":\"10000003\",\"message\":\"UNKNOWN_TRADE\"}"),
									@ExampleObject(
											name = "bad-signature",
											summary = "验签失败",
											value = "{\"code\":\"10000004\",\"message\":\"SIGNATURE_VERIFICATION_FAILED\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；本端点错误几乎全走 200 ack，"
								+ "仅 Redis/DB 等未捕获异常可能走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.HEADER, name = "X-Signature", required = true,
			description = "签名（MD5(rawBody + 公司 X-SecretKey) 十六进制，忽略大小写比对；不符 → code 10000004）",
			schema = @Schema(type = "string"), example = "a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4")
	@SecurityRequirements
	@PostMapping(value = "/doumen-intl/notify", name = "斗门国际异步通知")
	public ResponseEntity<Map<String, String>> handle(@Parameter(hidden = true) HttpServletRequest request) {
		return doumenIntlNotifyFacade.handle(request);
	}
}
