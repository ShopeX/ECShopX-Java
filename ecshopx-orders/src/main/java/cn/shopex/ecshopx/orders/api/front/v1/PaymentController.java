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

package cn.shopex.ecshopx.orders.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTradeDetailParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTradeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappPaymentTradeDetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-支付单", description = "H5/wxapp 会员支付单详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("ordersFrontV1Payment")
@RequestMapping("/api/v1/h5app/wxapp/trade")
public class PaymentController {

	private final WxappPaymentTradeDetailService wxappPaymentTradeDetailService;

	public PaymentController(WxappPaymentTradeDetailService wxappPaymentTradeDetailService) {
		this.wxappPaymentTradeDetailService = wxappPaymentTradeDetailService;
	}

	@Operation(
			summary = "支付单详情",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id 空白 → 真实 401 固定文案；user_id 空白 → 按 \"0\" 查询（通常查无）。无 body。"
							+ "trade_id query 必填（缺失/空白 → **嵌入 400** 支付单ID异常，**先于 claims 校验**）。"
							+ "trade 按 trade_id+company_id+user_id **本人限定**查询：命中 → data=50 键交易行"
							+ "（后台 OrdersListTradeRow 同键集；**time_start/time_expire Long epoch|null、inital_request/inital_response JSON 解码|null** 类型差量）；"
							+ "查无/非本人 → **data=[] 空数组**（成功返回）。只读无副作用。",
			operationId = "h5app.wxapp.trade.detail",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "trade_id",
						required = true,
						description = "支付单号（**必填**；缺失/空白 → 嵌入 400 支付单ID异常；查无/非本人 → data=[]）",
						schema = @Schema(type = "string"),
						example = "202612070001T1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。命中 data=50 键交易行（4 键类型差量见 schema）；查无 data=[]。失败同 200：**嵌入 400** 支付单ID异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontTradeDetailSuccessEnvelopeDoc.class,
									OrdersFrontTradeDetailSuccessEnvelopeDoc.OrdersFrontTradeDetailEmptyEnvelopeDoc.class,
									OrdersFrontTradeDetailParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "交易行（50 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"trade_id\":\"202612070001T1\",\"order_id\":\"202612070001\","
															+ "\"company_id\":\"38\",\"user_id\":\"101\",\"trade_state\":\"SUCCESS\",\"pay_type\":\"wxpayjs\","
															+ "\"total_fee\":\"20500\",\"pay_fee\":\"20500\",\"transaction_id\":\"4200001234202311010001\","
															+ "\"time_start\":1765123200,\"time_expire\":1765126800,"
															+ "\"inital_request\":{\"out_trade_no\":\"202612070001T1\"},\"inital_response\":{\"return_code\":\"SUCCESS\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无/非本人（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "trade_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"支付单ID异常\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id 空白 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/detail", name = "支付单详情")
	public ResponseEntity<ApiResult<Object>> getTradeDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "trade_id", required = false) String tradeId) {
		String t = tradeId == null ? "" : tradeId.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException("支付单ID异常", 400);
		}
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authMap)) {
			throw new UnauthorizedException("未登录");
		}
		String companyIdStr = authString(authMap.get("company_id"));
		if (!StringUtils.hasText(companyIdStr)) {
			throw new UnauthorizedException("未登录");
		}
		String userIdStr = authString(authMap.get("user_id"));
		if (!StringUtils.hasText(userIdStr)) {
			userIdStr = Long.toString(0L);
		}
		Object data = wxappPaymentTradeDetailService.getTradeDetail(t, companyIdStr, userIdStr);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String authString(Object v) {
		if (v == null) {
			return "";
		}
		if (v instanceof Number n) {
			return Long.toString(n.longValue());
		}
		if (v instanceof CharSequence cs) {
			return cs.toString().trim();
		}
		return String.valueOf(v).trim();
	}
}
