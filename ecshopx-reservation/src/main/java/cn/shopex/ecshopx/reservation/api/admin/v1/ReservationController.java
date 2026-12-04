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
import cn.shopex.ecshopx.reservation.domain.ReservationEveryDayTimePeriodPayload;
import cn.shopex.ecshopx.reservation.service.ReservationCreateService;
import cn.shopex.ecshopx.reservation.service.ReservationEveryDayTimePeriodParamValidator;
import cn.shopex.ecshopx.reservation.service.ReservationEveryDayTimePeriodService;
import cn.shopex.ecshopx.reservation.service.ReservationListParamValidator;
import cn.shopex.ecshopx.reservation.service.ReservationListQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationListValidatedParams;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationListForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationCreateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationPeriodActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationPeriodBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationPeriodForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ReservationPeriodSuccessEnvelopeDoc;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "管理端-预约", description = "预约资源位占用/预约记录/时间段（reservation）")
@RestController("reservationAdminV1")
@RequestMapping("/api/v1")
public class ReservationController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ReservationRoutePermissionPort reservationRoutePermissionPort;

	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;

	private final ReservationCreateService reservationCreateService;

	private final ReservationListParamValidator reservationListParamValidator;

	private final ReservationListQueryService reservationListQueryService;

	private final ShopOperatorLogsWrite shopOperatorLogsWrite;

	private final ObjectMapper objectMapper;

	private final ReservationEveryDayTimePeriodParamValidator reservationEveryDayTimePeriodParamValidator;

	private final ReservationEveryDayTimePeriodService reservationEveryDayTimePeriodService;

	public ReservationController(
			ReservationRoutePermissionPort reservationRoutePermissionPort,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			ReservationCreateService reservationCreateService,
			ReservationListParamValidator reservationListParamValidator,
			ReservationListQueryService reservationListQueryService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ObjectMapper objectMapper,
			ReservationEveryDayTimePeriodParamValidator reservationEveryDayTimePeriodParamValidator,
			ReservationEveryDayTimePeriodService reservationEveryDayTimePeriodService) {
		this.reservationRoutePermissionPort = reservationRoutePermissionPort;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.reservationCreateService = reservationCreateService;
		this.reservationListParamValidator = reservationListParamValidator;
		this.reservationListQueryService = reservationListQueryService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.objectMapper = objectMapper;
		this.reservationEveryDayTimePeriodParamValidator = reservationEveryDayTimePeriodParamValidator;
		this.reservationEveryDayTimePeriodService = reservationEveryDayTimePeriodService;
	}

	@Operation(
			summary = "商家主动占用资源位",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（reservation.create）+ 公司激活校验。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：shopId/resourceLevelId/dateDay/beginTime/instead 必填"
							+ "（校验批「，」连接末尾带「，」）；**instead=user 代客预约 → mobile/rightsId 必填且落库 status=success；其他值 → status=system 商家占用**。"
							+ "dateDay ISO 日/Unix 秒归一（系统时区）；beginTime H:mm 族 → 与日期合成 to_shop_time；num 恒 1；shopId/资源位 ID 非数字 → 真实 500。"
							+ "门店校验（查无/跨公司/过期 422）；预约未配置 422；模式=1 资源分配校验（时段过期/项目失效/次数上限/没有可预约的资源）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：INSERT reservation_record + 事件 event:260 ReservationFinishEvent + 预约通知短信 job（模板已开通）+"
							+ " 到店提醒延迟短信 job（to_shop_time−smsDelay 小时）+ **job:71 ReservationExpireCancel 延迟（to_shop_time+7200−now）** + 操作员日志（失败忽略）。"
							+ "@Activated(reservation.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "reservation.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ReservationCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "商家占用包厢A 10:00 时段",
															value =
																	"{\"shopId\":5,\"resourceLevelId\":3,\"dateDay\":\"2026-12-10\",\"beginTime\":\"10:00\","
																			+ "\"endTime\":\"11:00\",\"instead\":\"system\",\"shopName\":\"示例门店\",\"resourceLevelName\":\"包厢A\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（文案清单见 ReservationCreateBizFailData）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationCreateSuccessEnvelopeDoc.class,
													ReservationCreateBizFailEnvelopeDoc.class,
													ReservationCreateForbiddenDingoEnvelopeDoc.class,
													ReservationCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "占用成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（「，」连接末尾带「，」；嵌入 422）",
											value =
													"{\"data\":{\"message\":\"门店必选，资源位数据必填，日期必填，时段必选，操作类型必填，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-resource",
											summary = "无可预约资源（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有可预约的资源\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-expired",
											summary = "门店过期（嵌入 422）",
											value = "{\"data\":{\"message\":\"该门店已经过期无法预约\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.create】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.create】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；shopId/resourceLevelId/labelId/sex 非数字"
								+ "（NumberFormatException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "reservation.create")
	@PostMapping(value = "/reservation", name = "商家主动占用资源位")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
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

		reservationRoutePermissionPort.assertReservationCreateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		validateCreateInput(input);

		String dateDayRaw = Objects.toString(input.get("dateDay"), "");
		probeDateDayFormatsLeniently(dateDayRaw);
		String normalizedYmd = normalizeDateDayYmd(dateDayRaw);

		Map<String, Object> paramsData = buildParamsData(companyId, input, normalizedYmd);
		removeBlankOptionalParams(paramsData);

		reservationCreateService.createReservation(paramsData);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/reservation");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(paramsData));
		} catch (Exception e) {
			logCtx.put("params", paramsData.toString());
		}
		logCtx.put("operator_name", "商家主动占用资源位");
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
			// 操作日志失败不影响预约主流程
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static void probeDateDayFormatsLeniently(String dateDayRaw) {
		if (!StringUtils.hasText(dateDayRaw)) {
			return;
		}
		try {
			LocalDate.parse(dateDayRaw.trim());
		} catch (Exception e) {
			try {
				Instant.parse(dateDayRaw.trim());
			} catch (Exception e2) {
				// 无法识别的日期格式不在这里阻断，交由后续规范化逻辑处理
			}
		}
	}

	private static String normalizeDateDayYmd(String dateDayRaw) {
		if (!StringUtils.hasText(dateDayRaw)) {
			throw new ResourceException("日期必填");
		}
		String s = dateDayRaw.trim();
		try {
			return LocalDate.parse(s).toString();
		} catch (Exception ignored) {
			// fall through
		}
		try {
			long sec = Long.parseLong(s);
			return Instant.ofEpochSecond(sec).atZone(ZoneId.systemDefault()).toLocalDate().toString();
		} catch (Exception e) {
			throw new ResourceException("日期必填");
		}
	}

	private static void validateCreateInput(Map<String, Object> input) {
		StringBuilder err = new StringBuilder();
		if (isBlank(input.get("shopId"))) {
			err.append("门店必选，");
		}
		if (isBlank(input.get("resourceLevelId"))) {
			err.append("资源位数据必填，");
		}
		if (isBlank(input.get("dateDay"))) {
			err.append("日期必填，");
		}
		if (isBlank(input.get("beginTime"))) {
			err.append("时段必选，");
		}
		if (isBlank(input.get("instead"))) {
			err.append("操作类型必填，");
		}
		String instead = Objects.toString(input.get("instead"), "");
		if ("user".equals(instead)) {
			if (isBlank(input.get("mobile"))) {
				err.append("代客预约时，手机号必填，");
			}
			if (isBlank(input.get("rightsId"))) {
				err.append("代客预约时,预约项目必填，");
			}
		}
		if (!err.isEmpty()) {
			throw new ResourceException(err.toString());
		}
	}

	private Map<String, Object> buildParamsData(long companyId, Map<String, Object> input, String ymd) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("company_id", companyId);
		m.put("shop_id", toLong(input.get("shopId")));
		m.put("shop_name", Objects.toString(input.get("shopName"), ""));
		m.put("resource_level_id", toLong(input.get("resourceLevelId")));
		m.put("resource_level_name", input.containsKey("resourceLevelName") ? Objects.toString(input.get("resourceLevelName"), "") : "");
		m.put("label_id", input.get("labelId"));
		m.put("label_name", input.containsKey("labelName") ? Objects.toString(input.get("labelName"), "") : "");
		m.put("rights_id", input.get("rightsId"));
		m.put("rights_name", input.containsKey("rightsName") ? Objects.toString(input.get("rightsName"), "") : "");
		m.put("date_day", ymd);
		m.put("begin_time", Objects.toString(input.get("beginTime"), ""));
		if (input.containsKey("endTime") && input.get("endTime") != null) {
			String et = Objects.toString(input.get("endTime"), "");
			if (StringUtils.hasText(et)) {
				m.put("end_time", et);
			}
		}
		m.put("num", 1);
		String instead = Objects.toString(input.get("instead"), "");
		m.put("status", "user".equals(instead) ? "success" : "system");
		m.put("user_name", input.containsKey("userName") ? Objects.toString(input.get("userName"), "") : "");
		m.put("mobile", input.containsKey("mobile") ? Objects.toString(input.get("mobile"), "") : "");
		m.put("sex", input.containsKey("sex") ? toIntObject(input.get("sex")) : 0);
		m.put("user_id", input.containsKey("userId") ? Objects.toString(input.get("userId"), "") : "");
		return m;
	}

	private static void removeBlankOptionalParams(Map<String, Object> m) {
		removeIfBlankString(m, "user_name");
		removeIfBlankString(m, "mobile");
		removeIfBlankString(m, "shop_name");
		removeIfBlankString(m, "resource_level_name");
		removeIfBlankString(m, "label_name");
		removeIfBlankString(m, "rights_name");
		removeIfBlankString(m, "end_time");

		Object uid = m.get("user_id");
		if (uid != null) {
			String us = uid.toString().trim();
			if (us.isEmpty()) {
				m.remove("user_id");
			} else {
				try {
					m.put("user_id", Long.parseLong(us));
				} catch (NumberFormatException e) {
					throw new ResourceException("用户id格式错误");
				}
			}
		}

		removeIfZeroOrBlankNonSexInt(m, "label_id");
		removeIfZeroOrBlankNonSexInt(m, "rights_id");
	}

	private static void removeIfZeroOrBlankNonSexInt(Map<String, Object> m, String key) {
		Object v = m.get(key);
		if (v == null) {
			return;
		}
		if (v instanceof Number n) {
			if (n.longValue() == 0L) {
				m.remove(key);
			}
			return;
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			m.remove(key);
		}
	}

	private static void removeIfBlankString(Map<String, Object> m, String key) {
		Object v = m.get(key);
		if (v == null) {
			m.remove(key);
			return;
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			m.remove(key);
		}
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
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

	private static Integer toIntObject(Object o) {
		if (o instanceof Number n) {
			return n.intValue();
		}
		return Integer.parseInt(o.toString().trim());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@Operation(
			summary = "查看预约记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（reservation.get.list）+ 公司激活校验（失败嵌入 403）。"
							+ "入参 query（getParameter 全量映射）：dateDay **必填**（ISO 日或 Unix 秒 → 归一当日 0 点秒（系统时区）；均非法 → 0（记录通常无匹配））；"
							+ "shopId **键必填**（缺失 → 422「缺少必填字段: shopId」；**值空白合法 → shop_id IS NULL**；非数字 → 422「门店id无效」）；"
							+ "page（键存在才校验：整数 ≥1，缺省 1）、pageSize（整数 1..100，缺省 50）；校验失败文案「，」连接（末尾带「，」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count}}**，list 三形态：预约模式=1 → 资源位行（11 键，命中记录 +record/timedata=13 键，"
							+ "**companyId/shopId/quantity 字符串**，本页分页）；无资源位 → 记录行 22 键（**固定前 100 条，分页不作用**，mobile/userName 明文）；均空 → []。"
							+ "副作用：写操作员日志（失败忽略）。@Activated(reservation.get.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "reservation.get.list")
	@Parameter(
			name = "dateDay",
			in = ParameterIn.QUERY,
			required = true,
			description = "预约日（**必填**；yyyy-MM-dd 或 Unix 秒 → 当日 0 点秒（系统时区）；均非法 → 按 0 查询；缺失/空白 → 422「日期必填，」）",
			schema = @Schema(type = "string"),
			example = "2026-12-10")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = true,
			description = "门店 ID（**键必填**；值空白合法 → shop_id IS NULL（平台资源位）；非数字 → 422「门店id无效」；缺失键 → 422「缺少必填字段: shopId」）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "page",
			in = ParameterIn.QUERY,
			required = false,
			description = "页码（键存在才校验：整数 ≥1 否则 422「分页页码为整数|最小为1」；缺省 1；仅作用于资源位分页）",
			schema = @Schema(type = "string", defaultValue = "1"),
			example = "1")
	@Parameter(
			name = "pageSize",
			in = ParameterIn.QUERY,
			required = false,
			description = "每页条数（键存在才校验：整数 1..100 否则 422「分页每页数据为整数|最小为1|最大100」；缺省 50；记录形态固定前 100 条）",
			schema = @Schema(type = "string", defaultValue = "50"),
			example = "50")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（三形态）。"
								+ "参数失败：data.status_code=422；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationListSuccessEnvelopeDoc.class,
													ReservationListBizFailEnvelopeDoc.class,
													ReservationListForbiddenDingoEnvelopeDoc.class,
													ReservationListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-resource",
											summary = "预约模式=1：资源位行含 record/timedata（13 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"companyId\":\"1\",\"resourceLev"
															+ "elId\":3,\"shopId\":\"5\",\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"description\":\"可容纳 6"
															+ " 人\",\"status\":\"active\",\"imageUrl\":\"https://cdn.example.com/room.jpg\",\"quantity"
															+ "\":\"1\",\"created\":1764806400,\"updated\":null,\"record\":[{\"recordId\":1,\"companyId"
															+ "\":1,\"shopId\":5,\"shopName\":\"示例门店\",\"agreementDate\":1765296000,\"toShopTime\":1765"
															+ "332000,\"beginTime\":\"10:00\",\"endTime\":\"11:00\",\"status\":\"success\",\"num\":2,\""
															+ "userId\":1001,\"userName\":\"张三\",\"sex\":1,\"mobile\":\"13800138000\",\"resourceLevelId"
															+ "\":3,\"resourceLevelName\":\"包厢A\",\"rightsId\":0,\"rightsName\":\"\",\"labelId\":0,\"la"
															+ "belName\":\"\",\"created\":1764892800,\"updated\":null}],\"timedata\":[\"10:00\"]}],\"to"
															+ "tal_count\":1}}"),
									@ExampleObject(
											name = "success-record",
											summary = "无资源位：记录行数组（22 键，前 100 条）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"recordId\":1,\"companyId\":1,\""
															+ "shopId\":5,\"shopName\":\"示例门店\",\"agreementDate\":1765296000,\"toShopTime\":1765332000,"
															+ "\"beginTime\":\"10:00\",\"endTime\":\"11:00\",\"status\":\"success\",\"num\":2,\"userId"
															+ "\":1001,\"userName\":\"张三\",\"sex\":1,\"mobile\":\"13800138000\",\"resourceLevelId\":3,"
															+ "\"resourceLevelName\":\"包厢A\",\"rightsId\":0,\"rightsName\":\"\",\"labelId\":0,\"labelNa"
															+ "me\":\"\",\"created\":1764892800,\"updated\":null}],\"total_count\":1}}"),
									@ExampleObject(
											name = "empty",
											summary = "设置查无 / 均空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "dateDay 缺失（嵌入 422，末尾「，」）",
											value = "{\"data\":{\"message\":\"日期必填，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "shopId 键缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: shopId\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.get.list】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.get.list】\","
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
	@Activated(routeAlias = "reservation.get.list")
	@GetMapping(value = "/reservation", name = "查看预约记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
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

		reservationRoutePermissionPort.assertReservationGetListAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, String> queryMap = toQueryStringMap(request);
		ReservationListValidatedParams validated = reservationListParamValidator.validate(queryMap);

		if (!queryMap.containsKey("shopId")) {
			throw new BadRequestException("缺少必填字段: shopId");
		}

		Long shopIdOrNull = null;
		String shopRaw = queryMap.get("shopId");
		if (StringUtils.hasText(shopRaw == null ? "" : shopRaw.trim())) {
			try {
				shopIdOrNull = Long.parseLong(shopRaw.trim());
			} catch (NumberFormatException e) {
				throw new ResourceException("门店id无效");
			}
		}

		int agreementDateEpoch = agreementEpochForGetList(validated.dateDayRaw());

		Map<String, Object> data =
				reservationListQueryService.getReservationList(
						companyId,
						shopIdOrNull,
						agreementDateEpoch,
						validated.page(),
						validated.pageSize());

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/reservation");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(queryMap));
		} catch (Exception e) {
			logCtx.put("params", queryMap.toString());
		}
		logCtx.put("operator_name", "查看预约记录");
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
		}

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, String> toQueryStringMap(HttpServletRequest request) {
		Map<String, String> m = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			m.put(name, request.getParameter(name));
		}
		return m;
	}

	private static int agreementEpochFromYmd(String ymd) {
		long sec = LocalDate.parse(ymd).atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
		return Math.toIntExact(sec);
	}

	/**
	 * 列表查询：日期在 ISO 日或 Unix 秒两种形式下解析；均失败时使用 0 作为 agreement 日 epoch，预约记录通常无匹配，
	 * 资源位列表仍可单独返回。
	 */
	private static int agreementEpochForGetList(String dateDayRaw) {
		String s = dateDayRaw.trim();
		try {
			String ymd = LocalDate.parse(s).toString();
			return agreementEpochFromYmd(ymd);
		} catch (Exception ignored) {
			// fall through
		}
		try {
			long sec = Long.parseLong(s);
			String ymd =
					Instant.ofEpochSecond(sec).atZone(ZoneId.systemDefault()).toLocalDate().toString();
			return agreementEpochFromYmd(ymd);
		} catch (Exception ignored) {
			return 0;
		}
	}

	@Operation(
			summary = "获取每天预约时间段",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（reservation.get.everydaytime）+ 公司激活校验。"
							+ "入参 2 query：shopId/dateDay **必填非空**（缺失批「，」连接末尾带「，」422）；dateDay ISO 日/Unix 秒归一（系统时区；均非法 → epoch 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 3 键 tableTitle（首行仅 begin=资源名；"
							+ "时段行 begin/end HH:mm，自门店 hour 营业窗按 setting.timeInterval 分钟切片，**末段 end 可越过营业结束**）"
							+ "/maxLimitDay/minLimitHour（字符串，null → 空串）；**其余不满足一律空数组 []**"
							+ "（shopId undefined/非数字、setting 查无/间隔≤0、门店查无/过期/hour 非法、跨公司、切片空）。只读。"
							+ "@Activated(reservation.get.everydaytime) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "reservation.get.everydaytime")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = true,
			description = "门店 ID（**必填非空**；缺失 → 422「门店必填，」；undefined/非数字 → 不报错 data=[]）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "dateDay",
			in = ParameterIn.QUERY,
			required = true,
			description = "日期（**必填非空**；yyyy-MM-dd 或 Unix 秒（系统时区归一）；均非法 → 按 epoch 0 日切片；缺失 → 422「日期必填，」）",
			schema = @Schema(type = "string"),
			example = "2026-12-10")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 3 键 / 不满足 → []。"
								+ "参数失败：data.status_code=422（门店必填，/日期必填，）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ReservationPeriodSuccessEnvelopeDoc.class,
													ReservationPeriodBizFailEnvelopeDoc.class,
													ReservationPeriodForbiddenDingoEnvelopeDoc.class,
													ReservationPeriodActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "营业 10:00-11:00、间隔 30 分钟（首行资源名）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tableTitle\":[{\"begin\":\"包厢\"},{\"begin"
															+ "\":\"10:00\",\"end\":\"10:30\"},{\"begin\":\"10:30\",\"end\":\"11:00\"}],\"maxLimitDay\""
															+ ":\"7\",\"minLimitHour\":\"2\"}}"),
									@ExampleObject(
											name = "empty",
											summary = "门店/设置/营业窗不满足（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（嵌入 422）",
											value = "{\"data\":{\"message\":\"门店必填，日期必填，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.get.everydaytime】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【reservation.get.everydaytime】\","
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
	@Activated(routeAlias = "reservation.get.everydaytime")
	@GetMapping(value = "/reservation/period", name = "获取每天预约时间段")
	public ResponseEntity<ApiResult<Object>> getEveryDayTimePeriod(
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

		reservationRoutePermissionPort.assertReservationGetEveryDayTimePeriodAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, String> queryMap = toQueryStringMap(request);
		ReservationEveryDayTimePeriodParamValidator.EveryDayTimePeriodQuery q =
				reservationEveryDayTimePeriodParamValidator.validate(queryMap);
		String shopIdRaw = q.shopIdRaw();
		String dateDayRaw = q.dateDayRaw();

		int dayEpochSeconds = agreementEpochForGetList(dateDayRaw);
		Optional<ReservationEveryDayTimePeriodPayload> opt =
				reservationEveryDayTimePeriodService.buildResponse(companyId, shopIdRaw, dateDayRaw, dayEpochSeconds);
		if (opt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		return ResponseEntity.ok(ApiResult.ok(opt.get()));
	}
}
