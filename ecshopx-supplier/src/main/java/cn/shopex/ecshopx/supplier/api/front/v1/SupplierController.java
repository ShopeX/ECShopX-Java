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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontSupplierInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontSupplierInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.front.v1.doc.SupplierFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.supplier.service.SupplierInfoService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-供应商", description = "H5/wxapp 供应商公开信息查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("supplierFrontV1Supplier")
@RequestMapping("/api/v1/h5app/wxapp/supplier")
public class SupplierController {

	private final SupplierInfoService supplierInfoService;

	public SupplierController(SupplierInfoService supplierInfoService) {
		this.supplierInfoService = supplierInfoService;
	}

	@Operation(
			summary = "供应商信息",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**company_id 优先取 H5_COMPANY_ID 属性，回落 claims.company_id**；"
							+ "缺失/非数字/≤0 → 真实 401（固定英文文案）。**不校验 user_id**。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg**（ResponseEntity<Map>）。"
							+ "**supplier_id 实为 supplier.operator_id**：缺省/空白/非纯数字/≤0 → "
							+ "嵌入 422「供应商ID错误」（**硬编码中文，不走 i18n**）；String 绑定，无参数类型 400。"
							+ "按 (company_id, operator_id) LIMIT 1 查询；"
							+ "**查无或列为 null 不报错**，data 恒 3 键 {wechat_qrcode, service_tel, supplier_name} 且回落空串。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.supplier.get_supplier_info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "supplier_id", required = false,
						description = "供应商 ID（**必填语义，实为 supplier.operator_id**；缺省/空白/非数字/≤0 → "
								+ "嵌入 422「供应商ID错误」）",
						example = "3", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:{wechat_qrcode,service_tel,supplier_name}}（查无供应商时三键为空串）。"
								+ "失败同 200：{data:{message:\"供应商ID错误\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SupplierFrontSupplierInfoSuccessEnvelopeDoc.class,
									SupplierFrontSupplierInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"wechat_qrcode\":\"https://example.com/qrcode.png\","
															+ "\"service_tel\":\"4000000000\",\"supplier_name\":\"示例供应商\"}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无供应商：三键空串（不报错）",
											value = "{\"data\":{\"wechat_qrcode\":\"\",\"service_tel\":\"\",\"supplier_name\":\"\"}}"),
									@ExampleObject(
											name = "fail-supplier-id",
											summary = "supplier_id 缺省/非数字/≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"供应商ID错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写，或 company_id 解析失败（属性与 claims 均缺失/非数字/≤0）→ "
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
	@GetMapping(value = "/get_supplier_info", name = "供应商信息")
	public ResponseEntity<Map<String, Object>> getSupplierInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "supplier_id", required = false) String supplierIdRaw) {
		long companyId = resolveH5CompanyId(request);
		long operatorId = parseSupplierIdAsOperatorId(supplierIdRaw);
		LinkedHashMap<String, Object> payload = supplierInfoService.getWxappSupplierPublicInfo(companyId, operatorId);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	private static long parseSupplierIdAsOperatorId(String supplierIdRaw) {
		if (supplierIdRaw == null || supplierIdRaw.trim().isEmpty()) {
			throw new ResourceException("供应商ID错误");
		}
		String t = supplierIdRaw.trim();
		long v;
		try {
			v = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException("供应商ID错误");
		}
		if (v <= 0L) {
			throw new ResourceException("供应商ID错误");
		}
		return v;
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

	private static long resolveH5CompanyId(HttpServletRequest request) {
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
}
