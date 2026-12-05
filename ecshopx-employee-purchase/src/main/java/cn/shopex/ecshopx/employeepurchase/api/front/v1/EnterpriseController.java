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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.employeepurchase.service.FrontEnterpriseListService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeEnterpriseListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeEnterpriseDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeUserEnterpriseListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@Tag(name = "H5-内购企业", description = "内购企业列表/用户企业/企业店铺（employee-purchase enterprise front）")
@RestController("employeepurchaseEnterpriseFrontV1")
@RequestMapping("/api/v1/h5app")
public class EnterpriseController {

	private final FrontEnterpriseListService frontEnterpriseListService;
	private final LangueProperties langueProperties;

	public EnterpriseController(
			FrontEnterpriseListService frontEnterpriseListService, LangueProperties langueProperties) {
		this.frontEnterpriseListService = frontEnterpriseListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取企业列表（免登录）",
			description =
					"鉴权面公开：方法级 @FrontNoAuth（security=[]）。company_id 由 FrontNoAuth 拦截器匿名解析（Bearer JWT 或 appid/authorizer-appid → 公司），解析失败拦截器直写 401；方法内 company 属性缺失/≤0 → 真实 401 标准 ApiResult 无权访问该API,非法访问！（类级 DingoResponse unauthorized=true → Dingo 401001 形态）。"
					+ "page/pageSize 缺省 1/20（≤0 归一；非数字 → Spring 类型转换失败）；enterprise_sn trim 精确；enterprise_id>0 精确（原生 Long）。"
					+ "恒过滤 disabled=false；sort ASC, created DESC 分页。行 15 固定键（is_employee_check_enabled 字符串 true/false；distributor_name 0→总店名/其余映射缺失空串）；**不返回企业 SMTP 配置**（relay_host/smtp_port/email_user/password/suffix，免登录安全约束）。只读。",
			operationId = "h5app.wxapp.enterprises.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；≤0 归一 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 归一 20）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "enterprise_sn", in = ParameterIn.QUERY,
						description = "企业编号精确匹配（trim）", example = "E001", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY,
						description = "企业 id 精确过滤（>0 生效；非数字 → Spring 类型转换失败）", example = "2", schema = @Schema(type = "integer"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list}（行 15 键；无命中 list=[]）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeEnterpriseListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行 15 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":2,\"comp"
											+ "any_id\":11,\"distributor_id\":0,\"operator_id\":0,\"qr_code_bg_image\":null,\"name\":\""
											+ "示例企业\",\"enterprise_sn\":\"E001\",\"logo\":null,\"auth_type\":\"mobile\",\"disabled\":fa"
											+ "lse,\"sort\":0,\"created\":1767139200,\"updated\":null,\"is_employee_check_enabled\":\"f"
											+ "alse\",\"distributor_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写 Dingo 401001；或方法内 company 属性缺失/≤0 → UnauthorizedException（类级 unauthorized=true）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@GetMapping("/wxapp/enterprises")
	@FrontNoAuth
	@SecurityRequirements
	public ResponseEntity<ApiResult<Map<String, Object>>> getEnterprisesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) Integer page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_sn", required = false) String enterpriseSn,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) Long enterpriseId) {
		long companyId = parseCompanyIdFromRequest(request);

		Map<String, Object> data =
				frontEnterpriseListService.listForWxappEnterprises(
						companyId, page, pageSize, enterpriseSn, enterpriseId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取用户所属企业列表",
			description =
					"鉴权面 front：方法级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 company 属性缺失/≤0 或 claims.user_id 缺失/≤0 → 真实 401（类级 unauthorized=true → Dingo 401001）。"
					+ "disabled 仅 0/1 生效等值过滤（空串/0/非数字忽略）；distributor_id/activity_id 原生 long 缺省 0（非数字 → Spring 转换失败）；distributor_id>0 两表等值；activity_id>0 → activity_enterprises 企业白名单（无行 → data=[]）。"
					+ "employees+relatives 按 user 查 → 企业去重（**亲友行覆盖同企业员工行**）→ 企业 disabled=false 才入列。"
					+ "**data 为行数组**（9 固定键；无分页）：login_account 员工按 auth_type（qr_code 归一 mobile）取 email/account/mobile、亲友恒 member_mobile（DB 原样）；disabled/is_employee/is_relative 0/1。只读。",
			operationId = "h5app.wxapp.user.enterprises.list",
			parameters = {
				@Parameter(name = "disabled", in = ParameterIn.QUERY,
						description = "成员禁用过滤（仅 0/1 生效；空串/其他值忽略）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 时员工/亲友两表等值过滤）", example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "活动 id（>0 → 仅该活动参与企业；活动无企业行 → []）", example = "5", schema = @Schema(type = "integer", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=行数组（9 键；无匹配 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeUserEnterpriseListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（员工身份，行 9 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"company_id\":11,\"name\":\"示例企业\",\"enter"
											+ "prise_id\":2,\"enterprise_sn\":\"E001\",\"logo\":null,\"login_account\":\"13800000000\","
											+ "\"disabled\":0,\"is_employee\":1,\"is_relative\":0}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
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
	@FrontAuth
	@GetMapping("/wxapp/user/enterprises")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getUserEnterprisesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "disabled", required = false) String disabled,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false, defaultValue = "0") long activityId) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseUserIdFromRequest(request);

		List<Map<String, Object>> list =
				frontEnterpriseListService.listUserEnterprises(
						companyId, userId, disabled, distributorId, activityId);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@Operation(
			summary = "获取企业绑定店铺",
			description =
					"鉴权面 front：方法级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 company 属性缺失/≤0 → 真实 401（类级 DingoResponse unauthorized=true → Dingo 401001）。**不读 user_id**。"
					+ "enterprise_id 必填正 Long（原生 Long；null/≤0 → 嵌入 422 企业ID不能为空；非数字 → Spring 类型转换失败）。"
					+ "企业行不存在/company 不符 → 422 获取企业失败。data 恒 2 键：distributor_id（企业无绑定 null/0 → 0；否则 resolveStoreDetail 行 id 优先，未命中回落原值）+ distributor_name（无绑定/未命中 → 空串；命中取行 name，请求语种）。只读。",
			operationId = "h5app.wxapp.user.enterprise.distributor",
			parameters = {
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；null/≤0 → 嵌入 422 企业ID不能为空）", example = "2", schema = @Schema(type = "integer"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={distributor_id,distributor_name}。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（企业ID不能为空/获取企业失败，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeEnterpriseDistributorSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "企业绑定店铺",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":9,\"distributor_name\":\"示例店铺\"}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "企业无绑定（0/空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":0,\"distributor_name\":\"\"}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取企业失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company 属性缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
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
	@FrontAuth
	@GetMapping("/wxapp/user/enterprise/distributor")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserEnterpriseDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) Long enterpriseId) {
		long companyId = parseCompanyIdFromRequest(request);

		if (enterpriseId == null || enterpriseId <= 0L) {
			throw new ResourceException("企业ID不能为空");
		}

		String requestLang = RequestLangTag.current(langueProperties);

		Map<String, Object> data =
				frontEnterpriseListService.getEnterpriseDistributorForUser(
						companyId, enterpriseId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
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

	private static long parseUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		return parseUserIdFromClaims(claims);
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
