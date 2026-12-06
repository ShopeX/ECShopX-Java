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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderInvoiceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserOrderInvoiceWxappListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderListFilterAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-订单发票", description = "H5/wxapp 会员订单发票列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontAuth
@RestController("ordersFrontV1OrderInvoice")
@RequestMapping("/api/v1/h5app/wxapp")
public class OrderInvoiceController {

	private final UserOrderInvoiceWxappListService userOrderInvoiceWxappListService;

	public OrderInvoiceController(UserOrderInvoiceWxappListService userOrderInvoiceWxappListService) {
		this.userOrderInvoiceWxappListService = userOrderInvoiceWxappListService;
	}

	@Operation(
			summary = "订单发票列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id 缺失/0 → 真实 401 固定文案。无 body。"
							+ "**user_id 宽松 falsy 早退**（null/false/0/空串/\"0\"）→ data={total_count:0,list:[]}。"
							+ "page 默认 1、pageSize 默认 20（≤0/非数字回退）。"
							+ "user_order_invoice 按 company_id+user_id 分页；**行双形态**：订单命中 → wxapp 订单行（from=api，"
							+ "OrdersFrontOrderListRow 同构）+ invoice_url + 发票富化；order_id 非正 Long/订单查无/类型未注册 → "
							+ "shapeA 6 键 {id,order_id,user_id,company_id,status,invoice}。只读无副作用；无业务失败信封。",
			operationId = "h5app.wxapp.orders.invoice",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "page",
						required = false,
						description = "页码（可选；默认 1；≤0/非数字回退 1）",
						schema = @Schema(type = "integer", defaultValue = "1"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "pageSize",
						required = false,
						description = "每页条数（可选；默认 20；≤0/非数字回退 20）",
						schema = @Schema(type = "integer", defaultValue = "20"),
						example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 恒 {total_count,list}（行双形态：订单行+invoice_url / shapeA 6 键）；user_id falsy → {total_count:0,list:[]}。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontOrderInvoiceListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单命中行（节选）+ 兜底行",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"order_id\":\"202612070001\",\"company_id\":38,\"user_id\":101,\"order_status\":\"DONE\","
															+ "\"total_fee\":20500,\"invoice_url\":\"https://example.com/invoice.pdf\",\"invoice_info\":[],"
															+ "\"invoice_amount\":20500,\"invoice_able\":false,\"invoice_id\":1,\"is_split\":false},"
															+ "{\"id\":2,\"order_id\":\"legacy-abc\",\"user_id\":101,\"company_id\":38,\"status\":1,"
															+ "\"invoice\":\"https://example.com/old.pdf\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "user_id falsy 早退",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id 缺失或 0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@GetMapping(value = "/orders/invoice", name = "订单发票列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getInvoiceList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSize) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}

		if (WxappOrderListFilterAssembler.looseAuthUserIdFalsy(auth.get("user_id"))) {
			LinkedHashMap<String, Object> early = new LinkedHashMap<>();
			early.put("total_count", 0L);
			early.put("list", new ArrayList<>());
			return ResponseEntity.ok(ApiResult.ok(early));
		}

		if (!auth.containsKey("company_id") || longVal(auth.get("company_id")) == 0L) {
			throw new UnauthorizedException("未登录");
		}

		long userId = longVal(auth.get("user_id"));
		long companyId = longVal(auth.get("company_id"));
		int pageInt = parsePositiveIntOrDefault(page, 1);
		int pageSizeInt = parsePositiveIntOrDefault(pageSize, 20);

		Map<String, Object> data = userOrderInvoiceWxappListService.getInvoiceList(userId, companyId, pageInt, pageSizeInt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePositiveIntOrDefault(Object raw, int dflt) {
		if (raw == null) {
			return dflt;
		}
		if (raw instanceof Number n) {
			int v = n.intValue();
			return v > 0 ? v : dflt;
		}
		try {
			int v = Integer.parseInt(String.valueOf(raw).trim());
			return v > 0 ? v : dflt;
		} catch (NumberFormatException e) {
			return dflt;
		}
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
