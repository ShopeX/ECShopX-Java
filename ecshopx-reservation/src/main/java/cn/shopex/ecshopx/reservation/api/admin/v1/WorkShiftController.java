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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.reservation.port.ReservationRoutePermissionPort;
import cn.shopex.ecshopx.reservation.service.ReservationDateWeeksCalendarService;
import cn.shopex.ecshopx.reservation.service.WeekRange;
import cn.shopex.ecshopx.reservation.service.WorkShiftCreateService;
import cn.shopex.ecshopx.reservation.service.WorkShiftDeleteService;
import cn.shopex.ecshopx.reservation.service.WorkShiftListService;
import cn.shopex.ecshopx.reservation.service.WorkShiftUpdateService;
import cn.shopex.ecshopx.reservation.util.StringBooleanParity;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationGetWeekdayForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationGetWeekdayActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationGetWeekdaySuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftDeleteBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftDeleteForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftListForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftUpdateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftUpdateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftCreateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.WorkShiftUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-排班", description = "门店排班增删改查/年周日历（reservation work shift）")
@RestController("reservationWorkShiftAdminV1")
@RequestMapping("/api/v1")
public class WorkShiftController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ReservationRoutePermissionPort reservationRoutePermissionPort;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final WorkShiftCreateService workShiftCreateService;
	private final WorkShiftUpdateService workShiftUpdateService;
	private final WorkShiftDeleteService workShiftDeleteService;
	private final WorkShiftListService workShiftListService;
	private final ReservationDateWeeksCalendarService reservationDateWeeksCalendarService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final ObjectMapper objectMapper;

	public WorkShiftController(
			ReservationRoutePermissionPort reservationRoutePermissionPort,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			WorkShiftCreateService workShiftCreateService,
			WorkShiftUpdateService workShiftUpdateService,
			WorkShiftDeleteService workShiftDeleteService,
			WorkShiftListService workShiftListService,
			ReservationDateWeeksCalendarService reservationDateWeeksCalendarService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ObjectMapper objectMapper) {
		this.reservationRoutePermissionPort = reservationRoutePermissionPort;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.workShiftCreateService = workShiftCreateService;
		this.workShiftUpdateService = workShiftUpdateService;
		this.workShiftDeleteService = workShiftDeleteService;
		this.workShiftListService = workShiftListService;
		this.reservationDateWeeksCalendarService = reservationDateWeeksCalendarService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "新增排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（work.shift.create）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：shopId/shiftTypeId/dateDay/resourceLevelId 必填（批全角「，」连接无尾逗号）；"
							+ "数字字段非数字 → 422「{field} 格式无效」；dateDay yyyy-MM-dd（系统时区 0 点秒；**≤now → 422「只能对今天之后做排班」，当天不可新增**）。"
							+ "shiftTypeId=-1 休息（跳过营业窗校验）；类型查无按休息时段保留 ID；**班次须在门店 hour 营业窗内**（超出 → 422 带 hour 原文）；"
							+ "门店查无/过期 422；**不校验资源位存在性/同日重复**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**，status 为服务层 6 键 Map（下划线键）。"
							+ "副作用：INSERT work_shift（created=updated=now；**无 @Transactional**）+ 操作员日志（失败忽略）。"
							+ "@Activated(work.shift.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "work.shift.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkShiftCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "12-10 包厢A 排类型 2",
													value =
													"{\"shopId\":5,\"shiftTypeId\":2,\"resourceLevelId\":3,\"dateDay\":\"2026-12-10\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（6 键结果 Map）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 WorkShiftCreateBizFailData）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftCreateSuccessEnvelopeDoc.class,
													WorkShiftCreateBizFailEnvelopeDoc.class,
													WorkShiftCreateForbiddenDingoEnvelopeDoc.class,
													WorkShiftCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（status=6 键 Map）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"id\":9,\"company_id\":1,\"shop"
															+ "_id\":5,\"resource_level_id\":3,\"work_date\":1765296000,\"shift_type_id\":2}}}"),
									@ExampleObject(
											name = "fail-past",
											summary = "今天/历史日期（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能对今天之后做排班\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-window",
											summary = "班次超出营业窗（嵌入 422，带 hour 原文）",
											value =
													"{\"data\":{\"message\":\"排班时间超出门店开店时间:09:00-18:00\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.create】\","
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
	@Activated(routeAlias = "work.shift.create")
	@PostMapping(value = "/workshift", name = "新增排班")
	public ResponseEntity<ApiResult<Map<String, Object>>> createWorkShift(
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

		reservationRoutePermissionPort.assertWorkShiftCreateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		validateCreateWorkShiftInput(input);

		long shopId = parseRequiredLongField(input.get("shopId"), "shopId");
		String shiftTypeId =
				input.get("shiftTypeId") != null ? input.get("shiftTypeId").toString().trim() : "";
		long resourceLevelId = parseRequiredLongField(input.get("resourceLevelId"), "resourceLevelId");

		String dateDayRaw = input.get("dateDay").toString().trim();
		long workDateStartOfDayEpoch;
		try {
			LocalDate d = LocalDate.parse(dateDayRaw, DateTimeFormatter.ISO_LOCAL_DATE);
			workDateStartOfDayEpoch = d.atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
		} catch (DateTimeParseException ex) {
			throw new BadRequestException("dateDay 日期格式无效，需为 yyyy-MM-dd");
		}

		long nowEpochSec = Instant.now().getEpochSecond();
		if (workDateStartOfDayEpoch <= nowEpochSec) {
			throw new ResourceException("只能对今天之后做排班");
		}

		Map<String, Object> statusPayload =
				workShiftCreateService.createWorkShift(
						companyId, shopId, shiftTypeId, workDateStartOfDayEpoch, resourceLevelId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/workshift");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "新增排班");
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

	private static void validateCreateWorkShiftInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		if (isBlank(input.get("shopId"))) {
			parts.add("shopId 必填");
		}
		if (isBlank(input.get("shiftTypeId"))) {
			parts.add("shiftTypeId 必填");
		}
		if (isBlank(input.get("dateDay"))) {
			parts.add("dateDay 必填");
		}
		if (isBlank(input.get("resourceLevelId"))) {
			parts.add("resourceLevelId 必填");
		}
		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
	}

	private static void validateUpdateWorkShiftInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		if (isBlank(input.get("shopId"))) {
			parts.add("shopId 必填");
		}
		if (isBlank(input.get("shiftTypeId"))) {
			parts.add("shiftTypeId 必填");
		}
		if (isBlank(input.get("dateDay"))) {
			parts.add("dateDay 必填");
		}
		if (isBlank(input.get("resourceLevelId"))) {
			parts.add("resourceLevelId 必填");
		}
		if (isBlank(input.get("id"))) {
			parts.add("id 必填");
		}
		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
	}

	private static long parseRequiredLongField(Object raw, String fieldName) {
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException(fieldName + " 格式无效");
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

	private static Long parseOptionalWorkShiftIdForDelete(Object idRaw) {
		if (isBlank(idRaw)) {
			return null;
		}
		try {
			return Long.parseLong(String.valueOf(idRaw).trim());
		} catch (NumberFormatException ex) {
			return null;
		}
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

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@Operation(
			summary = "删除排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（work.shift.delete）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：id **键必填**（缺失 → 422「缺少必填字段: id」）；"
							+ "**值空白/非数字 → 按 id IS NULL 查询（主键非空恒查无 → status=false）**；查无 → status=false；"
							+ "命中且 work_date null/≤now → 422「历史排班不可删除」（仅未来排班可删）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**（true 已物理删除/false 查无）。"
							+ "副作用（@Transactional）：DELETE work_shift 单行 + 操作员日志（失败忽略）。"
							+ "@Activated(work.shift.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "work.shift.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkShiftDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "删除排班 8",
															value = "{\"id\":8}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（true 已删/false 查无）。"
								+ "业务/参数失败：data.status_code=422（缺少必填字段: id / 历史排班不可删除）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftDeleteSuccessEnvelopeDoc.class,
													WorkShiftDeleteBizFailEnvelopeDoc.class,
													WorkShiftDeleteForbiddenDingoEnvelopeDoc.class,
													WorkShiftDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "not-found",
											summary = "查无/id 空白非数字（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-history",
											summary = "历史排班（嵌入 422）",
											value = "{\"data\":{\"message\":\"历史排班不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 键缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.delete】\","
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
	@Activated(routeAlias = "work.shift.delete")
	@DeleteMapping(value = "/workshift", name = "删除排班")
	public ResponseEntity<?> deleteWorkShift(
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

		reservationRoutePermissionPort.assertWorkShiftDeleteAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		if (!input.containsKey("id")) {
			throw new BadRequestException("缺少必填字段: id");
		}
		Object idRaw = input.get("id");
		Long workShiftIdOrNull = parseOptionalWorkShiftIdForDelete(idRaw);

		boolean deleted = workShiftDeleteService.deleteWorkShift(companyId, workShiftIdOrNull);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/workshift");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "删除排班");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", deleted)));
	}

	@Operation(
			summary = "编辑排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（work.shift.update）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：id/shopId/shiftTypeId/resourceLevelId/dateDay 必填（批全角「，」连接无尾逗号）；"
							+ "数字字段非数字 → 422「{field} 格式无效」；dateDay yyyy-MM-dd（系统时区 0 点秒；**≤now → 422「历史排班不可编辑」，当天不可编辑**）。"
							+ "shiftTypeId=-1 休息（跳过营业窗校验）；类型查无按休息时段保留 ID；**班次须在门店 hour 营业窗内**（超出 → 422 带 hour 原文）；"
							+ "门店查无/过期 422。定位五条件（id+company+shop+resource+work_date）查无/UPDATE 0 行 → 422「排班不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**，status 为服务层 6 键 Map（下划线键）。"
							+ "副作用（@Transactional）：UPDATE shift_type_id/updated=now + 操作员日志（失败忽略）。"
							+ "@Activated(work.shift.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "work.shift.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkShiftUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "12-10 包厢A 改为类型 2",
													value =
													"{\"id\":8,\"shopId\":5,\"shiftTypeId\":2,\"resourceLevelId\":3,\"dateDay\":\"2026-12-10"
															+ "\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（6 键结果 Map）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 WorkShiftUpdateBizFailData）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftUpdateSuccessEnvelopeDoc.class,
													WorkShiftUpdateBizFailEnvelopeDoc.class,
													WorkShiftUpdateForbiddenDingoEnvelopeDoc.class,
													WorkShiftUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（status=6 键 Map）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"id\":8,\"company_id\":1,\"shop"
															+ "_id\":5,\"resource_level_id\":3,\"work_date\":1765296000,\"shift_type_id\":2}}}"),
									@ExampleObject(
											name = "fail-history",
											summary = "历史/当天排班（嵌入 422）",
											value = "{\"data\":{\"message\":\"历史排班不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-window",
											summary = "班次超出营业窗（嵌入 422，带 hour 原文）",
											value =
													"{\"data\":{\"message\":\"排班时间超出门店开店时间:09:00-18:00\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "五条件定位查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"排班不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.update】\","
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
	@Activated(routeAlias = "work.shift.update")
	@PatchMapping(value = "/workshift", name = "编辑排班")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateWorkShift(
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

		reservationRoutePermissionPort.assertWorkShiftUpdateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		validateUpdateWorkShiftInput(input);

		long shopId = parseRequiredLongField(input.get("shopId"), "shopId");
		long workShiftId = parseRequiredLongField(input.get("id"), "id");
		String shiftTypeId =
				input.get("shiftTypeId") != null ? input.get("shiftTypeId").toString().trim() : "";
		long resourceLevelId = parseRequiredLongField(input.get("resourceLevelId"), "resourceLevelId");

		String dateDayRaw = input.get("dateDay").toString().trim();
		long workDateStartOfDayEpoch;
		try {
			LocalDate d = LocalDate.parse(dateDayRaw, DateTimeFormatter.ISO_LOCAL_DATE);
			workDateStartOfDayEpoch = d.atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
		} catch (DateTimeParseException ex) {
			throw new BadRequestException("dateDay 日期格式无效，需为 yyyy-MM-dd");
		}

		long nowEpochSec = Instant.now().getEpochSecond();
		if (workDateStartOfDayEpoch <= nowEpochSec) {
			throw new ResourceException("历史排班不可编辑");
		}

		Map<String, Object> statusPayload =
				workShiftUpdateService.updateWorkShift(
						companyId,
						shopId,
						shiftTypeId,
						workDateStartOfDayEpoch,
						resourceLevelId,
						workShiftId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/workshift");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "编辑排班");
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
			summary = "排班列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（work.shift.getlist）+ 公司激活校验。"
							+ "入参 2 query：shopId/dateData **必填非空**（批「，」连接末尾带「，」）；dateData=**「起秒-止秒」两段整数**（否则 422「周期时间格式无效」）；"
							+ "有资源位时 shopId 须数字（否则 422「店铺id格式无效」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：weekDay 恒 7 键（monday=begin..saturday=begin+5 天、sunday=end，"
							+ "**标签固定周一..周日与真实星期无关**）；有 active 资源位才追加 resourceLevel（资源位 12 键 + 星期键单元格："
							+ "区间 DB 排班（同星期取最新）＞默认排班占位（id=0）＞类型覆写；休息/类型查无 → typeName=休息/typeId 字符串 -1）。"
							+ "默认排班数据非法 → 422「默认排班数据解析失败」。只读。"
							+ "@Activated(work.shift.getlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "work.shift.getlist")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = true,
			description = "门店 ID（**必填非空**；缺失 → 422「店铺id必填，」；有资源位时非数字 → 422「店铺id格式无效」）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "dateData",
			in = ParameterIn.QUERY,
			required = true,
			description = "周期（**必填**；格式「起Unix秒-止Unix秒」，如 1765123200-1765641600；缺失 → 422「周期时间必填，」；格式非法 → 422「周期时间格式无效」）",
			schema = @Schema(type = "string"),
			example = "1765123200-1765641600")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data weekDay 恒 7 键 + resourceLevel 条件数组。"
								+ "参数/业务失败：data.status_code=422；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkShiftListSuccessEnvelopeDoc.class,
													WorkShiftListBizFailEnvelopeDoc.class,
													WorkShiftListForbiddenDingoEnvelopeDoc.class,
													WorkShiftListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 资源位（monday DB 排班 + tuesday 默认休息占位；单元格键仅出现的星期）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"weekDay\":{\"monday\":{\"ymd\":\"2026-12-0"
															+ "7\",\"md\":\"周一(12-07)\"},\"tuesday\":{\"ymd\":\"2026-12-08\",\"md\":\"周二(12-08)\"},\"we"
															+ "dnesday\":{\"ymd\":\"2026-12-09\",\"md\":\"周三(12-09)\"},\"thursday\":{\"ymd\":\"2026-12-"
															+ "10\",\"md\":\"周四(12-10)\"},\"friday\":{\"ymd\":\"2026-12-11\",\"md\":\"周五(12-11)\"},\"sa"
															+ "turday\":{\"ymd\":\"2026-12-12\",\"md\":\"周六(12-12)\"},\"sunday\":{\"ymd\":\"2026-12-13"
															+ "\",\"md\":\"周日(12-13)\"}},\"resourceLevel\":[{\"resourceLevelId\":3,\"companyId\":\"1\","
															+ "\"shopId\":\"5\",\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"description\":\"可容纳 6 人\",\"st"
															+ "atus\":\"active\",\"imageUrl\":\"https://cdn.example.com/room.jpg\",\"quantity\":\"1\","
															+ "\"created\":1764806400,\"updated\":null,\"materialIds\":[10,11],\"monday\":{\"id\":8,\"c"
															+ "ompanyId\":1,\"shopId\":5,\"resourceLevelId\":3,\"workDate\":1765332000,\"shiftTypeId\":"
															+ "2,\"created\":1764806400,\"typeId\":2,\"typeName\":\"早班\",\"beginTime\":\"09:00\",\"endT"
															+ "ime\":\"18:00\",\"status\":\"valid\"},\"tuesday\":{\"id\":0,\"companyId\":1,\"shopId\":5"
															+ ",\"resourceLevelId\":3,\"shiftTypeId\":-1,\"typeName\":\"休息\",\"beginTime\":\"00:00\",\""
															+ "endTime\":\"23:59\",\"typeId\":\"-1\"}}]}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺id必填，周期时间必填，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "dateData 格式非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"周期时间格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.getlist】\","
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
	@Activated(routeAlias = "work.shift.getlist")
	@GetMapping(value = "/workshift", name = "排班列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getListWorkShift(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "shopId", required = false) String shopId,
			@Parameter(hidden = true) @RequestParam(value = "dateData", required = false) String dateData) {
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

		reservationRoutePermissionPort.assertWorkShiftGetListAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		validateGetListWorkShiftQuery(shopId, dateData);
		long[] range = parseDateDataToEpochRange(dateData);
		Map<String, Object> payload =
				workShiftListService.getListWorkShift(companyId, shopId.trim(), range[0], range[1]);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static void validateGetListWorkShiftQuery(String shopId, String dateData) {
		List<String> chunks = new ArrayList<>();
		if (!StringUtils.hasText(shopId == null ? "" : shopId.trim())) {
			chunks.add("店铺id必填");
		}
		if (!StringUtils.hasText(dateData == null ? "" : dateData.trim())) {
			chunks.add("周期时间必填");
		}
		if (chunks.isEmpty()) {
			return;
		}
		StringBuilder errmsg = new StringBuilder();
		for (String c : chunks) {
			errmsg.append(c).append("，");
		}
		throw new ResourceException(errmsg.toString());
	}

	private static long[] parseDateDataToEpochRange(String dateData) {
		String t = dateData.trim();
		String[] parts = t.split("-", -1);
		if (parts.length < 2) {
			throw new ResourceException("周期时间格式无效");
		}
		String beginStr = parts[0].trim();
		String endStr = parts[1].trim();
		try {
			long begin = Long.parseLong(beginStr);
			long end = Long.parseLong(endStr);
			return new long[] {begin, end};
		} catch (NumberFormatException e) {
			throw new ResourceException("周期时间格式无效");
		}
	}

	@Operation(
			summary = "获取每年的周日期",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map →「未登录」→ 真实 401 固定文案包装 code=401001；company_id null/≤0 → ForbiddenException「未激活」"
							+ "→ HTTP 200 + data.status_code=403）。另有路由权限校验（source=salesperson_workwechat 或 operator_type 空/admin 放行；"
							+ "否则菜单须含 work.shift.getweekday，失败 → 嵌入 403）+ 公司激活校验（查无/禁用 → 嵌入 403「未激活或者被禁止登入」）。"
							+ "入参 1 query：year（**空/0 → 今年**；非法字符串不报错 → 回退今年 1 月 1 日）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,week}}**：list 恒 52 周（1 月 1 日向前对齐周一；周一至周日 0 点纪元秒，系统时区；"
							+ "value=1..52、label=起-止秒、name=MM月dd日-MM月dd日）；week=今天所在周（**value=索引 0..51**；不在范围/组合日期非法 → null）。"
							+ "只读；GET 不触发 @ShopLog。@Activated(work.shift.getweekday) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "work.shift.getweekday")
	@Parameter(
			name = "year",
			in = ParameterIn.QUERY,
			required = false,
			description = "公历年（空/0 → 今年；非法字符串不报错 → 回退今年；如 2026）",
			schema = @Schema(type = "string"),
			example = "2026")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（52 周）/week（可 null）。"
								+ "业务失败：data.status_code=403（未激活 / 未激活或者被禁止登入 / 无角色 / 您没有操作权限【work.shift.getweekday】）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationGetWeekdaySuccessEnvelopeDoc.class,
													ReservationGetWeekdayForbiddenDingoEnvelopeDoc.class,
													ReservationGetWeekdayActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "2026 年第 1 周为当前周（list 实际 52 行，此处示意 1 行）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"value\":1,\"label\":\"176693760"
															+ "0-1767456000\",\"name\":\"12月29日-01月04日\"}],\"week\":{\"label\":\"1766937600-1767456000"
															+ "\",\"value\":0,\"name\":\"12月29日-01月04日\"}}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "company_id 缺失/≤0（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.getweekday】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【work.shift.getweekday】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map → dingoStyleUnauthorized401 固定文案 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（unauthorized 缺省 false）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "work.shift.getweekday")
	@GetMapping(value = "/getweekday", name = "获取每年的周日期")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEveryYearWeeks(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "year", required = false) String year) {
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

		reservationRoutePermissionPort.assertWorkShiftGetWeekdayAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		ZoneId zone = ZoneId.systemDefault();
		String effectiveYearString =
				StringBooleanParity.isTruthyBool(year)
						? year
						: String.valueOf(Year.now(zone).getValue());

		Map<Integer, WeekRange> weekDay =
				reservationDateWeeksCalendarService.getWeeksYearBoundaries(effectiveYearString);

		int resolvedYear =
				reservationDateWeeksCalendarService.resolveEffectiveCalendarYear(effectiveYearString);
		LocalDate today = LocalDate.now(zone);
		String nowComposite =
				resolvedYear
						+ "-"
						+ String.format("%02d", today.getMonthValue())
						+ "-"
						+ String.format("%02d", today.getDayOfMonth());
		long nowtime;
		try {
			nowtime =
					LocalDate.parse(nowComposite, DateTimeFormatter.ISO_LOCAL_DATE)
							.atStartOfDay(zone)
							.toEpochSecond();
		} catch (DateTimeParseException ex) {
			nowtime = Long.MIN_VALUE;
		}

		DateTimeFormatter monthDayCn = DateTimeFormatter.ofPattern("MM月dd日", Locale.CHINA);
		List<Map<String, Object>> list = new ArrayList<>();
		Map<String, Object> weekMapOrNull = null;
		int i = 0;
		for (Map.Entry<Integer, WeekRange> en : weekDay.entrySet()) {
			int weekKey = en.getKey();
			WeekRange wr = en.getValue();
			long b = wr.beginEpochSecond();
			long e = wr.endEpochSecond();
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("value", weekKey);
			row.put("label", b + "-" + e);
			LocalDate bd = Instant.ofEpochSecond(b).atZone(zone).toLocalDate();
			LocalDate ed = Instant.ofEpochSecond(e).atZone(zone).toLocalDate();
			row.put("name", bd.format(monthDayCn) + "-" + ed.format(monthDayCn));
			list.add(row);
			if (b <= nowtime && nowtime <= e) {
				Map<String, Object> w = new LinkedHashMap<>();
				w.put("label", b + "-" + e);
				w.put("value", i);
				w.put("name", bd.format(monthDayCn) + "-" + ed.format(monthDayCn));
				weekMapOrNull = w;
			}
			i++;
		}

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		data.put("week", weekMapOrNull);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
