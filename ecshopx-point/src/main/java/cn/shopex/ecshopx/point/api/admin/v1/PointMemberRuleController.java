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

package cn.shopex.ecshopx.point.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberRuleInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberRuleInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.service.PopularizeCommissionTypeReadService;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import cn.shopex.ecshopx.point.service.PointMemberRuleSaveService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-用户积分规则", description = "积分规则详情/设置（point member rule）")
@RestController("pointMemberRuleAdminV1")
@RequestMapping("/api/v1")
public class PointMemberRuleController {

	private final PointMemberRuleReadService pointMemberRuleReadService;
	private final PointMemberRuleSaveService pointMemberRuleSaveService;
	private final PopularizeCommissionTypeReadService popularizeCommissionTypeReadService;

	public PointMemberRuleController(
			PointMemberRuleReadService pointMemberRuleReadService,
			PointMemberRuleSaveService pointMemberRuleSaveService,
			PopularizeCommissionTypeReadService popularizeCommissionTypeReadService) {
		this.pointMemberRuleReadService = pointMemberRuleReadService;
		this.pointMemberRuleSaveService = pointMemberRuleSaveService;
		this.popularizeCommissionTypeReadService = popularizeCommissionTypeReadService;
	}

	@Operation(
			summary = "用户积分规则详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query country_code"
							+ "（缺省 zh-CN；空白归 zh-CN；积分名称语言切片）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 积分规则对象（**14 键上限，恒对象无 []**）："
							+ "12 键缺省模板（isOpenMemberPoint/gain_point/gain_limit/gain_time/isOpenDeductPoint/deduct_proportion_limit/"
							+ "deduct_point/access/rule_desc/point_pay_first/can_deduct_freight/name）+ Redis memeberpoint:rule 覆盖"
							+ "+ name 语言覆盖 + 控制器兜底 access（null → order）/include_freight（null → 字符串 \"true\"）"
							+ "+ **恒追加 popularize_commission_type**（money/point 枚举，Redis commission_type 非法/缺失 → money）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(point.member.rule.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "point.member.rule.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 积分规则 14 键上限。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointMemberRuleInfoSuccessEnvelopeDoc.class,
													PointMemberRuleInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "积分规则（缺省模板 + 兜底 + 佣金类型）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenMemberPoint\":false,\"gain_point\":1,"
															+ "\"gain_limit\":9999999,\"gain_time\":7,\"isOpenDeductPoint\":false,"
															+ "\"deduct_proportion_limit\":100,\"deduct_point\":0,\"access\":\"order\","
															+ "\"rule_desc\":\"\",\"point_pay_first\":0,\"can_deduct_freight\":1,\"name\":\"积分\","
															+ "\"include_freight\":\"true\",\"popularize_commission_type\":\"money\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【point.member.rule.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言切片（缺省 zh-CN；空白归 zh-CN；积分名称 name 语言覆盖键）",
			schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN")
	@Activated(routeAlias = "point.member.rule.info")
	@GetMapping(value = "/member/point/rule", name = "用户积分规则详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromJwt(request);
		String countryCode = request.getParameter("country_code");
		if (!StringUtils.hasText(countryCode)) {
			countryCode = "zh-CN";
		} else {
			countryCode = countryCode.trim();
		}
		Map<String, Object> data = pointMemberRuleReadService.getPointRule(companyId, countryCode);
		if (data.get("access") == null) {
			data.put("access", "order");
		}
		if (data.get("include_freight") == null) {
			data.put("include_freight", "true");
		}
		data.put(
				"popularize_commission_type",
				popularizeCommissionTypeReadService.resolvePopularizeCommissionType(companyId));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "point.member.rule.save")
	@PutMapping(value = "/member/point/rule", name = "用户积分规则设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = pointMemberRuleSaveService.saveFromAdminRequest(request, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long parseCompanyIdFromJwt(HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return parseLongLoose(cid);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static long parseLongLoose(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(v).trim());
	}
}
