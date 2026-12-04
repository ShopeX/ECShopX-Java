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

package cn.shopex.ecshopx.adapay.api.front.v1;

import cn.shopex.ecshopx.adapay.service.AdapayPromoterCertService;
import cn.shopex.ecshopx.adapay.web.AdapayPromoterFrontRequestMerge;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCertGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCertBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterIdentityFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCompanyFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthDisabledEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-AdaPay分销员认证", description = "AdaPay 分销员实名认证（adapay promoter）")
@RestController("adapayPromoterFrontV1")
@RequestMapping("/api/v1/h5app/wxapp/adapay")
public class AdapayPromoterController {

	private final AdapayPromoterCertService adapayPromoterCertService;

	public AdapayPromoterController(AdapayPromoterCertService adapayPromoterCertService) {
		this.adapayPromoterCertService = adapayPromoterCertService;
	}

	@Operation(
			summary = "获取分销员认证信息",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（分组默认 FrontToken）：缺失/无效 → 真实 401 Dingo {code:401001"
					+ "}；disabled → 真实 403 {code:403001}。方法内：H5_COMPANY_ID 缺失/非数字/≤0 → 真实 401 Dingo {code:40100"
					+ "1}（unauthorized=true 原文不透传）；claims.user_id 缺失/0/非数字/超 int → HTTP 200 嵌入 400「用户身份无效」（**类级"
					+ " DINGO_400 非 422**）。is_data_masking：null → true；trim 空串/\"0\" → false（明文）；其他 → true（脱敏：手"
					+ "机前3+******+第10位起；银行卡前4+12星+倒数第2位起3位**末位丢弃**；身份证/姓名仅留末位/末字）。promoter 表无本租户行 → HTTP 200 嵌入"
					+ " 422「非推广员不能分销员认证」。成功响应**非标准 ApiResult：仅 {data:...}**；无认证行 → data 6 键（member_id=0、四字段空串、c"
					+ "ert_status=[]，无 settle_account_id）；有认证行 → 7 键（settle_account_id=最新结算行，无结算行空串；cert_status"
					+ " 6 键对象，audit_value 5 枚举映射）。只读无副作用；无 @ShopLog。",
			operationId = "h5app.wxapp.adapay.popularize.cert.get",
			parameters = {
				@Parameter(name = "is_data_masking", in = ParameterIn.QUERY,
						description = "是否脱敏（缺省 true；trim 空串/0 → 明文；其他值 → 脱敏）", example = "1", schema = @Schema(type = "string", defaultValue = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}（无 code/msg）**，data 6 键（无认证行）或 7 键（有认证行）。业务失败：data.status_code=422（非推广员不能分销员认证）或 400（用户身份无效，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayPromoterCertGetSuccessEnvelopeDoc.class,
													AdapayPromoterCertBizFailEnvelopeDoc.class,
													AdapayPromoterIdentityFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有认证行（7 键；缺省脱敏；cert_status 6 键对象）",
											value = "{\"data\":{\"member_id\":1,\"tel_no\":\"138******00\",\"card_id\":\"6222************000"
					+ "\",\"cert_id\":\"*****************X\",\"card_name\":\"*三\",\"settle_account_id\":\"66660"
					+ "00123456789\",\"cert_status\":{\"audit_state\":\"E\",\"audit_value\":\"AUDIT_SUCCESS\","
					+ "\"audit_desc\":\"\",\"error_info\":\"\",\"create_time\":\"1767225600\",\"update_time\":"
					+ "\"1767225600\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无认证行（6 键；member_id=0；cert_status=[]；无 settle_account_id）",
											value = "{\"data\":{\"member_id\":0,\"tel_no\":\"\",\"card_id\":\"\",\"cert_id\":\"\",\"card_name"
					+ "\":\"\",\"cert_status\":[]}}"),
									@ExampleObject(
											name = "fail-not-promoter",
											summary = "非推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"非推广员不能分销员认证\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "JWT user_id 无效（嵌入 400，DINGO_400）",
											value = "{\"data\":{\"message\":\"用户身份无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 H5_COMPANY_ID 缺失/非数字/≤0（unauthorized=true）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-interceptor",
												summary = "FrontAuth 拦截器（JWT 缺失/无效）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayPromoterCompanyFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-company",
												summary = "方法内 company_id 无效（同形态）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled=true/1/true → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthDisabledEnvelopeDoc.class),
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
								schema = @Schema(implementation = AdapayFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/popularize/cert", name = "获取分销员认证信息")
	public ResponseEntity<Map<String, Object>> getCertInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "is_data_masking", required = false) String isDataMaskingRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long promoterUserId = parsePromoterUserIdFromRequest(request);
		boolean dataMasking;
		if (isDataMaskingRaw == null) {
			dataMasking = true;
		} else {
			String s = isDataMaskingRaw.trim();
			dataMasking = !(s.isEmpty() || "0".equals(s));
		}
		Map<String, Object> body =
				adapayPromoterCertService.getCertInfo(companyId, promoterUserId, dataMasking);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@PostMapping(value = "/popularize/create_cert", name = "新建分销员认证信息")
	public ResponseEntity<Map<String, Object>> createCert(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = AdapayPromoterFrontRequestMerge.mergeRequestAll(request, body);
		long companyId = parseCompanyIdFromRequest(request);
		long promoterUserId = parsePromoterUserIdFromRequest(request);
		adapayPromoterCertService.createCert(companyId, promoterUserId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@PostMapping(value = "/popularize/update_cert", name = "编辑分销员认证信息")
	public ResponseEntity<Map<String, Object>> updateCert(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = AdapayPromoterFrontRequestMerge.mergeRequestAll(request, body);
		long companyId = parseCompanyIdFromRequest(request);
		adapayPromoterCertService.updateCert(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@SuppressWarnings("unchecked")
	private static long parsePromoterUserIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("用户身份无效");
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			throw new BadRequestException("用户身份无效");
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("用户身份无效");
			}
			return v;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("用户身份无效");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("用户身份无效");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("用户身份无效");
		}
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
