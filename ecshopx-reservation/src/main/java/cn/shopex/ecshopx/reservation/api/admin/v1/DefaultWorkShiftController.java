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
import cn.shopex.ecshopx.reservation.service.DefaultWorkShiftDeleteService;
import cn.shopex.ecshopx.reservation.service.DefaultWorkShiftUpsertService;
import cn.shopex.ecshopx.reservation.service.WorkShiftListService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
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
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftDeleteForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftGetForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftCreateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.DefaultWorkShiftDeleteActivatedFailEnvelopeDoc;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-门店默认排班", description = "门店默认排班模板新增/删除/读取（reservation default work shift）")
@RestController("reservationDefaultWorkShiftAdminV1")
@RequestMapping("/api/v1")
public class DefaultWorkShiftController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ReservationRoutePermissionPort reservationRoutePermissionPort;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final DefaultWorkShiftUpsertService defaultWorkShiftUpsertService;
	private final DefaultWorkShiftDeleteService defaultWorkShiftDeleteService;
	private final WorkShiftListService workShiftListService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final ObjectMapper objectMapper;

	public DefaultWorkShiftController(
			ReservationRoutePermissionPort reservationRoutePermissionPort,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			DefaultWorkShiftUpsertService defaultWorkShiftUpsertService,
			DefaultWorkShiftDeleteService defaultWorkShiftDeleteService,
			WorkShiftListService workShiftListService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ObjectMapper objectMapper) {
		this.reservationRoutePermissionPort = reservationRoutePermissionPort;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.defaultWorkShiftUpsertService = defaultWorkShiftUpsertService;
		this.defaultWorkShiftDeleteService = defaultWorkShiftDeleteService;
		this.workShiftListService = workShiftListService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "新增门店默认排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.default.create）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：shop_id（shopId 回退）必填 long；defaultData 必填非空数组"
							+ "（元素 name 非空星期键、value 标量 -1 或整数；Map/List 拒绝）。门店查无/过期 422；"
							+ "**每个非休息班次须在门店 hour 营业窗内**（超出 → 422「{周N}的排班时间超出门店开店时间:{hour}」）；类型查无按休息时段保留原值。"
							+ "**upsert 整包覆盖**（PHP 序列化 work_shift_data；无 @Transactional）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**，status=回显 Map（name → {typeId 字符串}）。另写操作员日志（失败忽略）。"
							+ "@Activated(shift.default.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.default.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DefaultWorkShiftCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "周一早班/周二休息",
													value =
													"{\"shop_id\":5,\"defaultData\":[{\"name\":\"monday\",\"value\":\"2\"},{\"name\":\"tuesda"
															+ "y\",\"value\":\"-1\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（回显 Map）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 DefaultWorkShiftCreateBizFailData）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DefaultWorkShiftCreateSuccessEnvelopeDoc.class,
													DefaultWorkShiftCreateBizFailEnvelopeDoc.class,
													DefaultWorkShiftCreateForbiddenDingoEnvelopeDoc.class,
													DefaultWorkShiftCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status 回显）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"monday\":{\"typeId\":\"2\"},\""
															+ "tuesday\":{\"typeId\":\"-1\"}}}}"),
									@ExampleObject(
											name = "fail-data",
											summary = "defaultData 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"排班数据不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-window",
											summary = "周一班次超出营业窗（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"周一的排班时间超出门店开店时间:09:00-18:00\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.default.create】\","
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
	@Activated(routeAlias = "shift.default.create")
	@PostMapping(value = "/workshift/default", name = "新增门店默认排班")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDefaultWorkShift(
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
		validateCreateDefaultWorkShiftInput(input);

		Object shopRaw =
				input.get("shop_id") != null ? input.get("shop_id") : input.get("shopId");
		long shopId = parseShopId(shopRaw);

		@SuppressWarnings("unchecked")
		List<Object> defaultDataList = (List<Object>) input.get("defaultData");
		Map<String, Map<String, String>> workShiftData = new LinkedHashMap<>();
		for (Object o : defaultDataList) {
			@SuppressWarnings("unchecked")
			Map<String, Object> item = (Map<String, Object>) o;
			String nameStr = item.get("name").toString().trim();
			String valueStr = validateAndStringifyDefaultDataValue(item.get("value"));
			workShiftData.put(nameStr, Map.of("typeId", valueStr));
		}

		Map<String, Object> statusPayload =
				defaultWorkShiftUpsertService.upsertDefaultWorkShift(
						companyId, shopId, workShiftData);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/workshift/default");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "新增门店默认排班");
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

	private static void validateCreateDefaultWorkShiftInput(Map<String, Object> input) {
		Object shopRaw = input.get("shop_id") != null ? input.get("shop_id") : input.get("shopId");
		if (isBlank(shopRaw)) {
			throw new BadRequestException("门店id必填");
		}
		if (!input.containsKey("defaultData") || input.get("defaultData") == null) {
			throw new BadRequestException("排班数据不能为空");
		}

		Object dd = input.get("defaultData");
		if (!(dd instanceof List<?> list)) {
			throw new BadRequestException("排班数据格式无效");
		}
		if (list.isEmpty()) {
			throw new BadRequestException("排班数据不能为空");
		}
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> item)) {
				throw new BadRequestException("排班数据项格式无效");
			}
			if (!item.containsKey("name") || isBlank(item.get("name"))) {
				throw new BadRequestException("排班数据项 name 不能为空");
			}
			if (!item.containsKey("value")) {
				throw new BadRequestException("排班数据项 value 不能为空");
			}
			validateAndStringifyDefaultDataValue(item.get("value"));
		}
	}

	private static String validateAndStringifyDefaultDataValue(Object value) {
		if (value == null) {
			throw new BadRequestException("排班数据项 value 不能为空");
		}
		if (value instanceof Map<?, ?> || value instanceof List<?>) {
			throw new BadRequestException("排班数据项 value 格式无效");
		}
		String s = value.toString().trim();
		if (s.isEmpty()) {
			throw new BadRequestException("排班数据项 value 不能为空");
		}
		if (!"-1".equals(s)) {
			try {
				Long.parseLong(s);
			} catch (NumberFormatException ex) {
				throw new BadRequestException("排班数据项 value 格式无效");
			}
		}
		return s;
	}

	private static long parseShopId(Object raw) {
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("shop_id 格式无效");
		}
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body) {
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

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@Operation(
			summary = "删除门店默认排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.default.delete）+ 公司激活校验。"
							+ "入参双命名 query：shop_id 优先、shopId 回退（均空白 → 422「门店id必填」；非数字 → 422「shop_id 格式无效」）。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 ApiResult 信封）**。"
							+ "查无/DELETE 0 行 → 422「修改默认排班不存在」。副作用（@Transactional）：DELETE default_work_shift（company+shop）+ 操作员日志（失败忽略）。"
							+ "@Activated(shift.default.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.default.delete")
	@Parameter(
			name = "shop_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（下划线命名优先；均空白 → 422「门店id必填」；非数字 → 422「shop_id 格式无效」）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（驼峰命名回退，shop_id 空白时读取）",
			schema = @Schema(type = "string"),
			example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"成功：**HTTP 200 空响应体（无信封）**。业务/参数失败：Dingo {data:{message,status_code:422}}；"
								+ "权限/激活失败：status_code=403；@Activated 失败：status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DefaultWorkShiftDeleteBizFailEnvelopeDoc.class,
													DefaultWorkShiftDeleteForbiddenDingoEnvelopeDoc.class,
													DefaultWorkShiftDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-found",
											summary = "默认排班查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"修改默认排班不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "门店 id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"门店id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.default.delete】\","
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
	@Activated(routeAlias = "shift.default.delete")
	@DeleteMapping(value = "/workshift/default", name = "删除门店默认排班")
	public ResponseEntity<Void> deleteDefaultWorkShift(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false) String shopIdUnderscore,
			@Parameter(hidden = true) @RequestParam(value = "shopId", required = false) String shopIdCamel) {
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

		reservationRoutePermissionPort.assertShiftDefaultDeleteAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String shopIdStr = firstNonBlank(shopIdUnderscore, shopIdCamel);
		if (!StringUtils.hasText(shopIdStr)) {
			shopIdStr = request.getParameter("shop_id");
		}
		if (!StringUtils.hasText(shopIdStr)) {
			shopIdStr = request.getParameter("shopId");
		}
		String trimmed = shopIdStr == null ? "" : shopIdStr.trim();
		if (!StringUtils.hasText(trimmed)) {
			throw new BadRequestException("门店id必填");
		}
		long shopId = parseShopId(trimmed);

		defaultWorkShiftDeleteService.deleteDefaultWorkShift(companyId, shopId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/workshift/default");
		logCtx.put("ip", clientIp(request));
		Map<String, Object> params = Map.of("shop_id", shopId);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(params));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(shopId));
		}
		logCtx.put("operator_name", "删除门店默认排班");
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

		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "获取门店默认排班",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（shift.default.getlist）+ 公司激活校验。"
							+ "入参双命名 query：shop_id 优先、shopId 回退（均空白 → 422「门店id，」**原文含尾「，」**；非数字 → 422「门店id格式无效」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 星期键控根 Map"
							+ "（monday..sunday → {typeId 字符串，-1=休息}；存储 JSON/PHP 序列化解析，历史别名键透传）；**查无/数据空白/解析为空 → 空数组 []**。只读。"
							+ "@Activated(shift.default.getlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shift.default.getlist")
	@Parameter(
			name = "shop_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（下划线命名优先；均空白 → 422「门店id，」；非数字 → 422「门店id格式无效」）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（驼峰命名回退，shop_id 空白时读取）",
			schema = @Schema(type = "string"),
			example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中星期根 Map / 查无 → []。"
								+ "参数失败：data.status_code=422；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DefaultWorkShiftGetSuccessEnvelopeDoc.class,
													DefaultWorkShiftGetBizFailEnvelopeDoc.class,
													DefaultWorkShiftGetForbiddenDingoEnvelopeDoc.class,
													DefaultWorkShiftGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "周一早班/周二休息（键仅已设置的星期）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"monday\":{\"typeId\":\"2\"},\"tuesday\":{"
															+ "\"typeId\":\"-1\"}}}"),
									@ExampleObject(
											name = "empty",
											summary = "查无/数据空白（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "门店 id 缺失（嵌入 422，原文尾「，」）",
											value = "{\"data\":{\"message\":\"门店id，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shift.default.getlist】\","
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
	@Activated(routeAlias = "shift.default.getlist")
	@GetMapping(value = "/workshift/default", name = "获取门店默认排班")
	public ResponseEntity<ApiResult<Object>> getDefaultWorkShift(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false) String shopIdUnderscore,
			@Parameter(hidden = true) @RequestParam(value = "shopId", required = false) String shopIdCamel) {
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

		reservationRoutePermissionPort.assertShiftDefaultGetListAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String shopIdStr = firstNonBlank(shopIdUnderscore, shopIdCamel);
		if (!StringUtils.hasText(shopIdStr)) {
			shopIdStr = request.getParameter("shop_id");
		}
		if (!StringUtils.hasText(shopIdStr)) {
			shopIdStr = request.getParameter("shopId");
		}
		String trimmed = shopIdStr == null ? "" : shopIdStr.trim();
		if (!StringUtils.hasText(trimmed)) {
			throw new ResourceException("门店id，");
		}
		long shopId;
		try {
			shopId = Long.parseLong(trimmed);
		} catch (NumberFormatException ex) {
			throw new ResourceException("门店id格式无效");
		}

		Map<String, Object> root = workShiftListService.getDefaultWorkShiftRootForApi(companyId, shopId);
		if (root == null || root.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(root));
	}

	private static String firstNonBlank(String a, String b) {
		if (StringUtils.hasText(a)) {
			return a;
		}
		if (StringUtils.hasText(b)) {
			return b;
		}
		return "";
	}
}
