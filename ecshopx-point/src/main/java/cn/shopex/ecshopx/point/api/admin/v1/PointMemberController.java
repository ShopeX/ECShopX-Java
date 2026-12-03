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
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentBizFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentBodyDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberPointCountIndexActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberPointCountIndexSuccessDoc;
import cn.shopex.ecshopx.point.service.PointMemberListService;
import cn.shopex.ecshopx.point.service.PointMemberManualAdjustmentService;
import cn.shopex.ecshopx.point.service.PointMemberPointCountReadService;
import cn.shopex.ecshopx.point.service.export.PointMemberLogExportOrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-用户积分", description = "用户积分列表/调整/总览/流水导出（point member）")
@RestController("pointMemberAdminV1")
@RequestMapping("/api/v1")
public class PointMemberController {

	private final PointMemberManualAdjustmentService pointMemberManualAdjustmentService;
	private final PointMemberPointCountReadService pointMemberPointCountReadService;
	private final PointMemberListService pointMemberListService;
	private final PointMemberLogExportOrchestratorService pointMemberLogExportOrchestratorService;

	public PointMemberController(
			PointMemberManualAdjustmentService pointMemberManualAdjustmentService,
			PointMemberPointCountReadService pointMemberPointCountReadService,
			PointMemberListService pointMemberListService,
			PointMemberLogExportOrchestratorService pointMemberLogExportOrchestratorService) {
		this.pointMemberManualAdjustmentService = pointMemberManualAdjustmentService;
		this.pointMemberPointCountReadService = pointMemberPointCountReadService;
		this.pointMemberListService = pointMemberListService;
		this.pointMemberLogExportOrchestratorService = pointMemberLogExportOrchestratorService;
	}

	@Activated(routeAlias = "point.member.list")
	@GetMapping(value = "/point/member", name = "用户积分列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@RequestParam(value = "user_id", required = false, defaultValue = "0") long userIdParam,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "username", required = false) String username,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "date_begin", required = false) Long dateBegin,
			@RequestParam(value = "date_end", required = false) Long dateEnd) {
		long companyId = parseCompanyIdFromJwt(request);
		Map<String, Object> inner = pointMemberListService.lists(
				companyId, page, pageSize, userIdParam, mobile, username, name, dateBegin, dateEnd);
		return ResponseEntity.ok(ApiResult.ok(inner));
	}

	@Activated(routeAlias = "point.member.list.export")
	@GetMapping(value = "/point/member/export", name = "导出用户积分列表")
	public ResponseEntity<Map<String, Object>> exportData(
			HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@RequestParam(value = "user_id", required = false, defaultValue = "0") long userIdParam,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "username", required = false) String username,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "date_begin", required = false) Long dateBegin,
			@RequestParam(value = "date_end", required = false) Long dateEnd) {
		long companyId = parseCompanyIdFromJwt(request);
		boolean shouldQueue = resolveShouldQueue(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long operatorId = 0L;
		if (ud != null) {
			Object oid = ud.get("operator_id");
			if (oid != null) {
				try {
					operatorId = parseLongLoose(oid);
				} catch (NumberFormatException ignored) {
					operatorId = 0L;
				}
			}
		}
		String operatorType = "";
		if (ud != null && ud.get("operator_type") != null) {
			operatorType = String.valueOf(ud.get("operator_type"));
		}
		pointMemberLogExportOrchestratorService.export(
				companyId,
				operatorId,
				operatorType,
				page,
				pageSize,
				userIdParam,
				mobile,
				username,
				name,
				dateBegin,
				dateEnd,
				shouldQueue);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	private static boolean resolveShouldQueue(HttpServletRequest request) {
		String[] values = request.getParameterMap().get("should_queue");
		if (values == null || values.length == 0) {
			return true;
		}
		String raw = values[0] != null ? values[0].trim() : "";
		if (raw.isEmpty()) {
			return false;
		}
		String lower = raw.toLowerCase(Locale.ROOT);
		return "true".equals(lower) || "1".equals(lower) || "yes".equals(lower);
	}

	@Operation(
			summary = "积分调整",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；**operator_type 须 admin**"
							+ "（否则 Forbidden「请使用超级管理员调整积分」→ **HTTP 200 嵌入 403**）。"
							+ "入参双通道：**JSON CT → merged=query+body（body 覆盖）**；否则仅 body。仅读 3 键（均必填）："
							+ "user_id（null/空白/非数字/≤0 → 422「会员ID必填」）、adjustment_type（trim 须 plus/reduce → 否则 422「调整类型必填」）、"
							+ "point（非整数/负数 → 422「积分必填」；>9999999 → 422「可调整积分最大为9999999」；会员校验后 ≤0 → 422「积分必填」）。"
							+ "会员 user_id/mobile 查无 → 422「未查询到相关会员信息」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional，journal_type=手动调整）：本地分支 point_member 加/减积分"
							+ "（reduce 余额不足 → 422「积分不足」）+ INSERT point_member_log（描述含管理员名与剩余积分）+ 数云推送（开启时）；"
							+ "**达摩 CRM 集成分支**（dm 开启且开放平台未启用）第三方 changePoint（失败 → 422 透传/「达摩CRM积分变更失败」），不动本地余额；"
							+ "开放平台积分优先分支跳过本地余额闸门；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(point.adjustment) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "point.adjustment",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "积分调整请求体（user_id/adjustment_type/point 必填；JSON 时同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointAdjustmentBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"adjustment_type\":\"plus\",\"point\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（会员ID必填 / 调整类型必填 / 积分必填 /"
								+ " 可调整积分最大为9999999 / 未查询到相关会员信息 / 积分不足 / 达摩CRM积分变更失败）；"
								+ "**403（请使用超级管理员调整积分）**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointAdjustmentSuccessEnvelopeDoc.class,
													PointAdjustmentBizFailEnvelopeDoc.class,
													PointAdjustmentForbiddenEnvelopeDoc.class,
													PointAdjustmentActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "调整成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-enough",
											summary = "扣减余额不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"积分不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-admin",
											summary = "非 admin 会话（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请使用超级管理员调整积分\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【point.adjustment】\","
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "**非 admin 会话「请使用超级管理员调整积分」不走本形态（HTTP 200 嵌入 403）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "point.adjustment")
	@PostMapping(value = "/point/adjustment", name = "积分调整")
	public ResponseEntity<ApiResult<Map<String, Object>>> adjustment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = pointMemberManualAdjustmentService.adjust(request, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取积分总览页数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。**无 query/body 入参**。"
							+ "**成功为裸 JSON {data:{can_use,total,used}}（非 ApiResult 信封）**：全公司 point_member_log 聚合——"
							+ "total=Σincome、used=Σoutcome、can_use=total−used（恒 Long，COALESCE 0，无记录全 0，can_use 可为负）。"
							+ "副作用：**无**（只读聚合）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(member.pointcount.index) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.pointcount.index")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {data:{can_use,total,used}}**（非 ApiResult）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointMemberPointCountIndexSuccessDoc.class,
													PointMemberPointCountIndexActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "积分总览（裸 JSON）",
											value = "{\"data\":{\"can_use\":900,\"total\":1000,\"used\":100}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无积分流水（全 0）",
											value = "{\"data\":{\"can_use\":0,\"total\":0,\"used\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.pointcount.index】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 聚合异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.pointcount.index")
	@GetMapping(value = "/member/pointcount/index", name = "获取积分总览页数据")
	public ResponseEntity<Map<String, Object>> getPointCountIndex(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromJwt(request);
		Map<String, Object> inner = pointMemberPointCountReadService.getMemberPointTotal(companyId);
		Map<String, Object> envelope = new LinkedHashMap<>();
		envelope.put("data", inner);
		return ResponseEntity.ok(envelope);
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
