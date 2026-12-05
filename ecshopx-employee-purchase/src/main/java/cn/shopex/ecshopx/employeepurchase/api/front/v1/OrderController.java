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

package cn.shopex.ecshopx.employeepurchase.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.dto.front.UpdateEmployeePurchaseOrderReceiverRequest;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseOrderUpdateReceiverService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeOrderReceiverBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeOrderReceiverSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeOrderReceiverForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-内购订单", description = "内购订单收货地址修改（employee-purchase order front）")
@RestController("employeepurchaseOrderFrontV1")
@RequestMapping("/api/v1/h5app")
public class OrderController {

	private static final Pattern ZIP_6 = Pattern.compile("^\\d{6}$");

	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final EmployeePurchaseOrderUpdateReceiverService employeePurchaseOrderUpdateReceiverService;
	private final Validator validator;

	public OrderController(
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			EmployeePurchaseOrderUpdateReceiverService employeePurchaseOrderUpdateReceiverService,
			Validator validator) {
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.employeePurchaseOrderUpdateReceiverService = employeePurchaseOrderUpdateReceiverService;
		this.validator = validator;
	}

	@Operation(
			summary = "修改内购订单收货地址",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "@FlexibleBody Map + query/form 双通道（JSON 时 query 合并后 body 优先）；**8 键白名单，其余键忽略**。"
					+ "receiver_zip 非 6 位数字 → 静默归一 000000；order_id 必填 Long（缺失/空白/非数字 → 422 请填写订单号）；"
					+ "jakarta Validator：name/state/city/district 仅字母数字中文正则，mobile/address 非空白（按字段序取首违规 → 422 请填写正确的收货人姓名/请填写联系方式/请填写正确的省份/城市/地区/详细地址）。"
					+ "业务链（422）：内购订单关联信息不存在 / 已超过可修改时间（close_modify_time < now）/ 订单号为N的订单不存在 / 只能修改内购订单的收货地址（order_class）/ 非快递配送订单不能修改收货地址（receipt_type≠logistics）/ 新地址的运费和原订单不一致，不能修改 / 未查询到更新数据。"
					+ "**非本人订单 → ForbiddenException → HTTP 200 嵌入 403 只能修改自己的订单（无 code 键）**。"
					+ "副作用：UPDATE orders_normal_orders 七收货字段。成功 data=订单视图基础 126 键（toServiceOrderData）+ detail 行存在时覆写 order_id/company_id/user_id 并新增 enterprise_id/activity_id/if_share_store/close_modify_time/orders_purchase_info（7 键）。",
			operationId = "h5app.wxapp.employeepurchase.order.receiver.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "改收货地址入参（@FlexibleBody；query/form 同名键等价，JSON 时 body 优先；order_id + 六收货字段必填，zip 可选归一）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeOrderReceiverBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":202311010001,\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":\"浦东新区\",\"receiver_address\":\"示例路1号\",\"receiver_zip\":\"200120\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data=基础 126 键订单视图 + 内购条件覆写/新增（example 节选，完整键集见 EmployeeOrderReceiverBaseData）。业务失败同 200：嵌入 422（校验/业务链文案）或嵌入 403（只能修改自己的订单，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeOrderReceiverSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class,
													EmployeeOrderReceiverForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后订单视图（节选 + 内购覆写）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"title\":\"口罩\",\""
											+ "company_id\":11,\"user_id\":101,\"total_fee\":\"18000\",\"freight_fee\":0,\"order_statu"
											+ "s\":\"WAIT_SELLER_SEND_GOODS\",\"order_class\":\"employee_purchase\",\"receipt_type\":\""
											+ "logistics\",\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_zip\""
											+ ":\"200120\",\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":"
											+ "\"浦东新区\",\"receiver_address\":\"示例路1号\",\"enterprise_id\":2,\"activity_id\":5,\"if_share"
											+ "_store\":false,\"close_modify_time\":1767830400,\"orders_purchase_info\":{\"order_id\":2"
											+ "02311010001,\"user_id\":101,\"enterprise_id\":2,\"activity_id\":5,\"enterprise_name\":\""
											+ "示例企业\",\"type\":\"employee\",\"employee_name\":\"张三\"}}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "已超过可修改时间（嵌入 422）",
											value = "{\"data\":{\"message\":\"已超过可修改时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-freight",
											summary = "运费不一致（嵌入 422）",
											value = "{\"data\":{\"message\":\"新地址的运费和原订单不一致，不能修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-owner",
											summary = "非本人订单（嵌入 403）",
											value = "{\"data\":{\"message\":\"只能修改自己的订单\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。非本人订单的 403 为嵌入形态（见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping("/wxapp/employeepurchase/order/receiver")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateOrderReceiver(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged = whitelistReceiverKeys(merged);

		Object zipRaw = merged.get("receiver_zip");
		String zipStr = zipRaw == null ? "" : zipRaw.toString().trim();
		if (!ZIP_6.matcher(zipStr).matches()) {
			merged.put("receiver_zip", "000000");
		}

		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);

		Long orderId = parseOrderId(merged.get("order_id"));

		UpdateEmployeePurchaseOrderReceiverRequest req = new UpdateEmployeePurchaseOrderReceiverRequest();
		req.setOrderId(orderId);
		req.setReceiverName(stringVal(merged.get("receiver_name")));
		req.setReceiverMobile(stringVal(merged.get("receiver_mobile")));
		req.setReceiverState(stringVal(merged.get("receiver_state")));
		req.setReceiverCity(stringVal(merged.get("receiver_city")));
		req.setReceiverDistrict(stringVal(merged.get("receiver_district")));
		req.setReceiverAddress(stringVal(merged.get("receiver_address")));
		req.setReceiverZip(stringVal(merged.get("receiver_zip")));

		Set<ConstraintViolation<UpdateEmployeePurchaseOrderReceiverRequest>> violations = validator.validate(req);
		if (!violations.isEmpty()) {
			throw new ResourceException(firstReceiverFieldViolationMessage(violations));
		}

		Map<String, Object> result =
				employeePurchaseOrderUpdateReceiverService.updateReceiver(companyId, userId, req);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static Map<String, Object> whitelistReceiverKeys(Map<String, Object> in) {
		String[] keys = {
			"order_id",
			"receiver_name",
			"receiver_mobile",
			"receiver_state",
			"receiver_city",
			"receiver_district",
			"receiver_address",
			"receiver_zip"
		};
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (String k : keys) {
			if (in.containsKey(k)) {
				out.put(k, in.get(k));
			}
		}
		return out;
	}

	private static String stringVal(Object v) {
		return v == null ? null : v.toString();
	}

	private static Long parseOrderId(Object v) {
		if (v == null) {
			throw new ResourceException("请填写订单号");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new ResourceException("请填写订单号");
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new ResourceException("请填写订单号");
			}
		}
		throw new ResourceException("请填写订单号");
	}

	private static String firstReceiverFieldViolationMessage(
			Set<ConstraintViolation<UpdateEmployeePurchaseOrderReceiverRequest>> violations) {
		List<String> order =
				List.of(
						"receiverName",
						"receiverMobile",
						"receiverState",
						"receiverCity",
						"receiverDistrict",
						"receiverAddress");
		return violations.stream()
				.min(
						Comparator.<ConstraintViolation<UpdateEmployeePurchaseOrderReceiverRequest>>comparingInt(
										cv -> {
											String path = cv.getPropertyPath().toString();
											int idx = order.indexOf(path);
											return idx >= 0 ? idx : Integer.MAX_VALUE;
										})
								.thenComparing(
										cv ->
												cv.getConstraintDescriptor()
														.getAnnotation()
														.annotationType()
														.getSimpleName()))
				.map(ConstraintViolation::getMessage)
				.orElse("参数错误");
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase(Locale.ROOT).contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								m.put(k, v[0]);
							}
						});
		return m;
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object raw = claims.get("company_id");
		if (raw == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long val = Long.parseLong(raw.toString().trim());
			if (val <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return val;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !authUserIdTruthy(claimUid)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return userId;
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}
}
