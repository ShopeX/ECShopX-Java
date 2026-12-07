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

package cn.shopex.ecshopx.supplier.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontOfflinePayInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontOfflinePayInfoEntryDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.supplier.service.front.SupplierBuyerOrderPayStatusService;
import cn.shopex.ecshopx.supplier.service.front.SupplierOrderOfflinePayInfoService;
import cn.shopex.ecshopx.supplier.service.front.dto.OfflinePayInfoEntry;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-供应商订单", description = "H5/wxapp 供应商订单线下支付信息与转账标记")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("supplierFrontV1SupplierOrder")
@RequestMapping("/api/v1/h5app/wxapp")
public class SupplierOrderController {

	private final SupplierBuyerOrderPayStatusService supplierBuyerOrderPayStatusService;
	private final SupplierOrderOfflinePayInfoService supplierOrderOfflinePayInfoService;

	public SupplierOrderController(
			SupplierBuyerOrderPayStatusService supplierBuyerOrderPayStatusService,
			SupplierOrderOfflinePayInfoService supplierOrderOfflinePayInfoService) {
		this.supplierBuyerOrderPayStatusService = supplierBuyerOrderPayStatusService;
		this.supplierOrderOfflinePayInfoService = supplierOrderOfflinePayInfoService;
	}

	@Operation(
			summary = "线下支付信息",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**company_id 优先取 H5_COMPANY_ID 属性，回落 claims.company_id；user_id 只取 claims**；"
							+ "二者缺失/非数字/≤0 → 真实 401（固定英文文案）。"
							+ "**响应根为数组，无 ApiResult 信封**（ResponseEntity<List<OfflinePayInfoEntry>>）。"
							+ "order_id 缺省/空白 → 嵌入 422「订单号不能为空」；"
							+ "**非纯数字（Long.parseLong 失败）或按 (company_id,user_id,order_id) 查订单行为空 → "
							+ "嵌入 422「订单不存在或无权操作」**（String 绑定，无参数类型 400）。"
							+ "结果按订单行 supplier_id 归并（行 id 升序决定顺序，supplier_id 为 null 归入 0）："
							+ "**total_fee = 该供应商行金额合计（分→元，HALF_UP 2 位）+ 首行时一次性计入的运费**"
							+ "（normal_orders_rel_supplier.freight_fee>0 时，后续行不再加）；"
							+ "bank_name/bank_account 按 supplier.operator_id = supplier_id 查，"
							+ "查无或空白 → i18n「未知银行」/「未知账号」。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.order.get_offline_pay_info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号（**必填语义**：缺省/空白 → 嵌入 422「订单号不能为空」；"
								+ "非纯数字或查无本人订单行 → 嵌入 422「订单不存在或无权操作」）",
						example = "202612070001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**根为数组**，每元素 4 键（total_fee/supplier_id/bank_name/bank_account）。"
								+ "失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SupplierFrontOfflinePayInfoEntryDoc[].class,
									SupplierFrontOfflinePayInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两个供应商（第二个未配置银行账号）",
											value =
													"[{\"total_fee\":128.50,\"supplier_id\":3,\"bank_name\":\"示例银行\","
															+ "\"bank_account\":\"6222000000000000\"},"
															+ "{\"total_fee\":36.00,\"supplier_id\":0,\"bank_name\":\"未知银行\","
															+ "\"bank_account\":\"未知账号\"}]"),
									@ExampleObject(
											name = "fail-order-id-required",
											summary = "order_id 缺省/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-not-found",
											summary = "order_id 非数字或非本人订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不存在或无权操作\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写，或 company_id/user_id 解析失败（claims 缺失/非数字/≤0）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierFrontUnauthorized401EnvelopeDoc.class),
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
								schema = @Schema(implementation = SupplierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/order/get_offline_pay_info", name = "线下支付信息")
	public ResponseEntity<List<OfflinePayInfoEntry>> getOfflinePayInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "order_id", required = false) String orderId) {
		long companyId = resolveCompanyIdForSetOrderPayStatus(request);
		long userId = resolveUserIdForSetOrderPayStatus(request);
		return ResponseEntity.ok(supplierOrderOfflinePayInfoService.getOfflinePayInfo(companyId, userId, orderId));
	}

	@PostMapping(value = "/supplier/set_order_pay_status", name = "已转账")
	public ResponseEntity<ApiResult<Map<String, Object>>> setOrderPayStatus(
			HttpServletRequest request,
			@RequestParam(value = "order_id", required = false) String orderIdQuery,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = resolveCompanyIdForSetOrderPayStatus(request);
		long userId = resolveUserIdForSetOrderPayStatus(request);
		String orderIdRaw = mergeOrderIdRaw(orderIdQuery, body);
		Map<String, Object> data = supplierBuyerOrderPayStatusService.setOrderPayStatus(companyId, userId, orderIdRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String mergeOrderIdRaw(String orderIdQuery, Map<String, Object> body) {
		if (body != null && body.containsKey("order_id")) {
			return normalizeOrderIdFromBodyValue(body.get("order_id"));
		}
		return orderIdQuery;
	}

	private static String normalizeOrderIdFromBodyValue(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof List<?> list) {
			for (Object el : list) {
				if (el == null) {
					continue;
				}
				String s = scalarOrderIdToString(el);
				if (s != null && !s.isEmpty()) {
					return s;
				}
			}
			return null;
		}
		return scalarOrderIdToString(value);
	}

	private static String scalarOrderIdToString(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return String.valueOf(n.longValue());
		}
		if (o instanceof String s) {
			return s.trim();
		}
		return String.valueOf(o).trim();
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMapOrEmpty(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long parseRequiredPositiveLongClaim(Map<String, Object> claims, String key) {
		Object v = claims.get(key);
		if (v == null) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		if (v instanceof Number n) {
			long x = n.longValue();
			if (x <= 0) {
				throw new UnauthorizedException("Unable to authenticate user.");
			}
			return x;
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		try {
			long x = Long.parseLong(s);
			if (x <= 0) {
				throw new UnauthorizedException("Unable to authenticate user.");
			}
			return x;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
	}

	private static long resolveCompanyIdForSetOrderPayStatus(HttpServletRequest request) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (attr instanceof Number n) {
			long v = n.longValue();
			if (v > 0) {
				return v;
			}
		} else if (attr instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					long v = Long.parseLong(t);
					if (v > 0) {
						return v;
					}
				} catch (NumberFormatException ignored) {
					// fall through to claims
				}
			}
		}
		Map<String, Object> claims = readH5AuthClaimsMapOrEmpty(request);
		if (claims.isEmpty()) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return parseRequiredPositiveLongClaim(claims, "company_id");
	}

	private static long resolveUserIdForSetOrderPayStatus(HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMapOrEmpty(request);
		if (claims.isEmpty()) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return parseRequiredPositiveLongClaim(claims, "user_id");
	}
}
