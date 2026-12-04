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

package cn.shopex.ecshopx.reservation.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.reservation.port.ReservationRoutePermissionPort;
import cn.shopex.ecshopx.reservation.service.WorkShiftTypeCreateService;
import cn.shopex.ecshopx.reservation.service.WorkShiftTypeDeleteService;
import cn.shopex.ecshopx.reservation.service.WorkShiftTypeListService;
import cn.shopex.ecshopx.reservation.service.WorkShiftTypeUpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeListForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeUpdateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeUpdateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeCreateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeDeleteForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftTypeUpdateSuccessEnvelopeDoc;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-排班类型", description = "排班班次类型增删改查（reservation shift type）")
@RestController("reservationWorkShiftTypeAdminV1")
@RequestMapping("/api/v1")
public class WorkShiftTypeController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ReservationRoutePermissionPort reservationRoutePermissionPort;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final WorkShiftTypeCreateService workShiftTypeCreateService;
	private final WorkShiftTypeListService workShiftTypeListService;
	private final WorkShiftTypeUpdateService workShiftTypeUpdateService;
	private final WorkShiftTypeDeleteService workShiftTypeDeleteService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final ObjectMapper objectMapper;

	public WorkShiftTypeController(
			ReservationRoutePermissionPort reservationRoutePermissionPort,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			WorkShiftTypeCreateService workShiftTypeCreateService,
			WorkShiftTypeListService workShiftTypeListService,
			WorkShiftTypeUpdateService workShiftTypeUpdateService,
			WorkShiftTypeDeleteService workShiftTypeDeleteService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ObjectMapper objectMapper) {
		this.reservationRoutePermissionPort = reservationRoutePermissionPort;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.workShiftTypeCreateService = workShiftTypeCreateService;
		this.workShiftTypeListService = workShiftTypeListService;
		this.workShiftTypeUpdateService = workShiftTypeUpdateService;
		this.workShiftTypeDeleteService = workShiftTypeDeleteService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "添加排班类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.type.create）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：typeName/beginTime/endTime 必填非空（批全角「，」连接无尾逗号）；"
							+ "**时间无格式/先后校验原样落库**；无长度/重名校验。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**，status 为服务层 5 键 Map"
							+ "（type_id/type_name/company_id/begin_time/end_time）。副作用：INSERT work_shift_type（status=valid、created=updated=now；"
							+ "**无 @Transactional**）+ 操作员日志（失败忽略）。"
							+ "@Activated(shift.type.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.type.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkShiftTypeCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新增早班 09:00-18:00",
															value = "{\"typeName\":\"早班\",\"beginTime\":\"09:00\",\"endTime\":\"18:00\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（5 键结果 Map）。"
								+ "参数失败：data.status_code=422（批文案）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftTypeCreateSuccessEnvelopeDoc.class,
													WorkShiftTypeCreateBizFailEnvelopeDoc.class,
													WorkShiftTypeCreateForbiddenDingoEnvelopeDoc.class,
													WorkShiftTypeCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（status=5 键 Map）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"type_id\":3,\"type_name\":\"早班\","
															+ "\"company_id\":1,\"begin_time\":\"09:00\",\"end_time\":\"18:00\"}}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"类型名称必填，开始时间必填，结束时间必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.type.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map → 固定文案 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationAuthFailDingoEnvelopeDoc.class,
													ReservationAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；ID 未回填（IllegalStateException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shift.type.create")
	@PostMapping(value = "/shifttype", name = "添加排班类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> createShiftType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		reservationRoutePermissionPort.assertShiftTypeCreateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		validateCreateShiftTypeInput(input);

		String typeName = input.get("typeName") != null ? input.get("typeName").toString().trim() : "";
		String beginTime = input.get("beginTime") != null ? input.get("beginTime").toString().trim() : "";
		String endTime = input.get("endTime") != null ? input.get("endTime").toString().trim() : "";

		Map<String, Object> statusPayload =
				workShiftTypeCreateService.createShiftType(companyId, typeName, beginTime, endTime);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/shifttype");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "添加排班类型");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", statusPayload)));
	}

	/** 校验顺序：typeName → typeId；多字段错误时用全角逗号拼接为一条消息。 */
	private static void validateUpdateShiftTypeInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		if (isBlank(input.get("typeName"))) {
			parts.add("类型名称必填");
		}
		if (isBlank(input.get("typeId"))) {
			parts.add("类型ID必填");
		}
		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
	}

	/** 校验顺序：typeName → beginTime → endTime；多字段错误时用全角逗号拼接为一条消息。 */
	private static void validateCreateShiftTypeInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		if (isBlank(input.get("typeName"))) {
			parts.add("类型名称必填");
		}
		if (isBlank(input.get("beginTime"))) {
			parts.add("开始时间必填");
		}
		if (isBlank(input.get("endTime"))) {
			parts.add("结束时间必填");
		}
		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> merged =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				merged.putAll(body);
			}
			return merged;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static boolean isBlank(Object v) {
		if (v == null) {
			return true;
		}
		return !StringUtils.hasText(v.toString().trim());
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString().trim());
	}

	private static long parseShiftTypeId(Object raw) {
		try {
			if (raw instanceof Number n) {
				return n.longValue();
			}
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("类型ID格式错误");
		}
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@Operation(
			summary = "删除排班类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.type.delete）+ 公司激活校验。"
							+ "入参 1 path：tyepId（**路径参数名原样拼写 tyepId**；字符串直查不预校验）。"
							+ "分支（@Transactional）：有 work_date≥now 排班 → **物理删除未来排班+类型**（类型查无 → status=false）；"
							+ "否则有 work_date≤now 排班 → 软删（status=invalid）；无排班 → 物理删除；后两分支类型查无 → 422「排班类型删除失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**（Boolean）。另写操作员日志（失败忽略）。"
							+ "@Activated(shift.type.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.type.delete")
	@Parameter(
			name = "tyepId",
			in = ParameterIn.PATH,
			required = true,
			description = "排班类型 ID（**参数名原样 tyepId（源码拼写）**；字符串直查；查无 → false 或 422 视分支）",
			schema = @Schema(type = "string"),
			example = "2")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（true 已删/软删；false 有未来排班但类型查无）。"
								+ "业务失败：data.status_code=422（排班类型删除失败）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftTypeDeleteSuccessEnvelopeDoc.class,
													WorkShiftTypeDeleteBizFailEnvelopeDoc.class,
													WorkShiftTypeDeleteForbiddenDingoEnvelopeDoc.class,
													WorkShiftTypeDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "not-found-future",
											summary = "有未来排班但类型查无（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无未来排班且类型查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"排班类型删除失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.type.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map → 固定文案 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationAuthFailDingoEnvelopeDoc.class,
													ReservationAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shift.type.delete")
	@DeleteMapping(value = "/shifttype/{tyepId}", name = "删除排班类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteShiftType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("tyepId") String tyepId) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		reservationRoutePermissionPort.assertShiftTypeDeleteAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		boolean result = workShiftTypeDeleteService.deleteShiftType(companyId, tyepId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/shifttype/" + tyepId);
		logCtx.put("ip", clientIp(request));
		try {
			Map<String, Object> logParams = new LinkedHashMap<>();
			logParams.put("tyepId", tyepId);
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", "{\"tyepId\":\"" + tyepId + "\"}");
		}
		logCtx.put("operator_name", "删除排班类型");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", result)));
	}

	@Operation(
			summary = "编辑排班类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.type.update）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：typeName/typeId 必填（批全角「，」连接无尾逗号）；"
							+ "typeId 非数字 → 422「类型ID格式错误」；id+company 查无 → 422「排班类型不存在」。**仅可改名**（时间字段不接受修改）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**，status 为服务层 5 键 Map"
							+ "（type_id/type_name/company_id/begin_time/end_time）。副作用（@Transactional）：UPDATE type_name/updated=now + 操作员日志（失败忽略）。"
							+ "@Activated(shift.type.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.type.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkShiftTypeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名为晚班",
															value = "{\"typeId\":2,\"typeName\":\"晚班\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（5 键结果 Map）。"
								+ "业务/参数失败：data.status_code=422；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftTypeUpdateSuccessEnvelopeDoc.class,
													WorkShiftTypeUpdateBizFailEnvelopeDoc.class,
													WorkShiftTypeUpdateForbiddenDingoEnvelopeDoc.class,
													WorkShiftTypeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "改名成功（status=5 键 Map）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"type_id\":2,\"type_name\":\"晚班\","
															+ "\"company_id\":1,\"begin_time\":\"09:00\",\"end_time\":\"18:00\"}}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（嵌入 422）",
											value = "{\"data\":{\"message\":\"类型名称必填，类型ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "类型查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"排班类型不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.type.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map → 固定文案 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationAuthFailDingoEnvelopeDoc.class,
													ReservationAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shift.type.update")
	@PatchMapping(value = "/shifttype", name = "编辑排班类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateShiftType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		reservationRoutePermissionPort.assertShiftTypeUpdateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		validateUpdateShiftTypeInput(input);

		String typeName = input.get("typeName") != null ? input.get("typeName").toString().trim() : "";
		long typeId = parseShiftTypeId(input.get("typeId"));

		Map<String, Object> statusPayload =
				workShiftTypeUpdateService.updateShiftTypeName(companyId, typeId, typeName);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/shifttype");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "编辑排班类型");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", statusPayload)));
	}

	@Operation(
			summary = "排班类型列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.type.getlist）+ 公司激活校验。无显式入参。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count}}**：list **首行固定「休息」合成行（4 键，typeId 字符串 -1）**"
							+ " + DB status=valid 行（8 键，**固定前 10 条** type_id DESC）；**total_count=list.size()（含休息行，≤11），非全量 COUNT**。只读。"
							+ "@Activated(shift.type.getlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.type.getlist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（休息行+DB 行）/total_count（页内计数）。"
								+ "权限/激活失败：data.status_code=403。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftTypeListSuccessEnvelopeDoc.class,
													WorkShiftTypeListForbiddenDingoEnvelopeDoc.class,
													WorkShiftTypeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "休息行 + 早班（total_count=2）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"typeName\":\"休息\",\"beginTime\""
															+ ":\"00:00\",\"endTime\":\"23:59\",\"typeId\":\"-1\"},{\"typeId\":2,\"companyId\":1,\"type"
															+ "Name\":\"早班\",\"beginTime\":\"09:00\",\"endTime\":\"18:00\",\"status\":\"valid\",\"creat"
															+ "ed\":1764806400,\"updated\":null}],\"total_count\":2}}"),
									@ExampleObject(
											name = "rest-only",
											summary = "无自定义类型（仅休息行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"typeName\":\"休息\",\"beginTime\":\"00:00\",\"endTime\":\"23:59\",\"typeId\":\"-1\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.type.getlist】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.type.getlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map → 固定文案 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationAuthFailDingoEnvelopeDoc.class,
													ReservationAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shift.type.getlist")
	@GetMapping(value = "/shifttype", name = "排班类型列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getListShiftType(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		reservationRoutePermissionPort.assertShiftTypeGetListAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> data = workShiftTypeListService.listValidShiftTypes(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
