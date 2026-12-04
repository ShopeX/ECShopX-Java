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
import cn.shopex.ecshopx.reservation.service.ResourceLevelCreateService;
import cn.shopex.ecshopx.reservation.service.ResourceLevelDeleteService;
import cn.shopex.ecshopx.reservation.service.ResourceLevelGetService;
import cn.shopex.ecshopx.reservation.service.ResourceLevelListService;
import cn.shopex.ecshopx.reservation.service.ResourceLevelSetStatusService;
import cn.shopex.ecshopx.reservation.service.ResourceLevelUpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelDeleteForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelCreateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelUpdateBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelUpdateForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelGetForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelListForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelSetStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelSetStatusBodyDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelSetStatusForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelSetStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.admin.v1.doc.ResourceLevelUpdateSuccessEnvelopeDoc;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-资源位", description = "预约资源位增删改查/列表（reservation resource level）")
@RestController("reservationResourceLevelAdminV1")
@RequestMapping("/api/v1")
public class ResourceLevelController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ReservationRoutePermissionPort reservationRoutePermissionPort;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final ResourceLevelCreateService resourceLevelCreateService;
	private final ResourceLevelUpdateService resourceLevelUpdateService;
	private final ResourceLevelSetStatusService resourceLevelSetStatusService;
	private final ResourceLevelGetService resourceLevelGetService;
	private final ResourceLevelListService resourceLevelListService;
	private final ResourceLevelDeleteService resourceLevelDeleteService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final ObjectMapper objectMapper;

	public ResourceLevelController(
			ReservationRoutePermissionPort reservationRoutePermissionPort,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			ResourceLevelCreateService resourceLevelCreateService,
			ResourceLevelUpdateService resourceLevelUpdateService,
			ResourceLevelSetStatusService resourceLevelSetStatusService,
			ResourceLevelGetService resourceLevelGetService,
			ResourceLevelListService resourceLevelListService,
			ResourceLevelDeleteService resourceLevelDeleteService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ObjectMapper objectMapper) {
		this.reservationRoutePermissionPort = reservationRoutePermissionPort;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.resourceLevelCreateService = resourceLevelCreateService;
		this.resourceLevelUpdateService = resourceLevelUpdateService;
		this.resourceLevelSetStatusService = resourceLevelSetStatusService;
		this.resourceLevelGetService = resourceLevelGetService;
		this.resourceLevelListService = resourceLevelListService;
		this.resourceLevelDeleteService = resourceLevelDeleteService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "新增资源位",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.add）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：shopId/name(≤10 字)/description(≤100 字)/materialIds(数组) 必填"
							+ "（批全角「，」连接无尾逗号）；**shopId 服务层无条件 parseLong——非数字 → 真实 500 回滚**；materialIds 空数组合法（不建关联）；"
							+ "imageUrl 空白/缺省 → null；status 强制 active。**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（@Transactional）：INSERT resource_level（created=now、updated=null）+ 按 materialIds INSERT rel_service + 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ResourceLevelCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "门店 5 新增包厢A 挂 2 个服务项目",
															value =
																	"{\"shopId\":5,\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"description\":\"可容纳 6 人\","
																			+ "\"materialIds\":[10,11],\"imageUrl\":\"https://cdn.example.com/room.jpg\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "参数失败：data.status_code=422（批文案见 ResourceLevelCreateBizFailData）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelCreateSuccessEnvelopeDoc.class,
													ResourceLevelCreateBizFailEnvelopeDoc.class,
													ResourceLevelCreateForbiddenDingoEnvelopeDoc.class,
													ResourceLevelCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（全角「，」连接无尾逗号；嵌入 422）",
											value =
													"{\"data\":{\"message\":\"门店必选，资源位名称必填，简介必填，服务项目必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name-length",
											summary = "名称超 10 字（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多10字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.add】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**shopId 非数字（服务层 parseLong NFE，事务回滚）**/"
								+ "ID 未回填（IllegalStateException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "resource.level.add")
	@PostMapping(value = "/resource/level", name = "新增资源位")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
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

		reservationRoutePermissionPort.assertResourceLevelAddAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		List<Long> materialIds = validateCreateResourceLevelInput(input);

		Map<String, Object> post = buildPostData(input);
		resourceLevelCreateService.createResourceLevel(companyId, post, materialIds);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/level");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "新增资源位");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private Map<String, Object> buildPostData(Map<String, Object> input) {
		Map<String, Object> post = new LinkedHashMap<>();
		post.put("shopId", Objects.toString(input.get("shopId"), "").trim());
		post.put("shopName", Objects.toString(input.get("shopName"), ""));
		String name = input.get("name") != null ? input.get("name").toString().trim() : "";
		String description = input.get("description") != null ? input.get("description").toString().trim() : "";
		post.put("name", name);
		post.put("description", description);
		if (input.containsKey("imageUrl")) {
			Object iu = input.get("imageUrl");
			if (iu == null) {
				post.put("image_url", null);
			} else {
				String s = iu.toString().trim();
				post.put("image_url", s.isEmpty() ? null : s);
			}
		} else {
			post.put("image_url", null);
		}
		post.put("status", "active");
		return post;
	}

	/**
	 * 校验顺序：shopId → name → description → materialIds；多字段错误时用全角逗号拼接为一条消息。
	 */
	private static List<Long> validateCreateResourceLevelInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		if (isBlank(input.get("shopId"))) {
			parts.add("门店必选");
		}
		String name = input.get("name") != null ? input.get("name").toString().trim() : "";
		if (name.isEmpty()) {
			parts.add("资源位名称必填");
		} else if (name.length() > 10) {
			parts.add("最多10字");
		}
		String description = input.get("description") != null ? input.get("description").toString().trim() : "";
		if (description.isEmpty()) {
			parts.add("简介必填");
		} else if (description.length() > 100) {
			parts.add("最多100字");
		}

		List<Long> materialIds = null;
		if (!input.containsKey("materialIds")) {
			parts.add("服务项目必填");
		} else {
			Object mv = input.get("materialIds");
			if (mv == null) {
				parts.add("服务项目必填");
			} else if (mv instanceof String s && !StringUtils.hasText(s.trim())) {
				parts.add("服务项目必填");
			} else if (!isArrayOrCollection(mv)) {
				parts.add("服务项目必填");
			} else {
				List<Object> elems = materialIdsToElementList(mv);
				List<Long> parsed = parseMaterialIdElements(elems);
				if (parsed == null) {
					parts.add("服务项目格式错误");
				} else {
					materialIds = parsed;
				}
			}
		}

		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
		return materialIds != null ? materialIds : List.of();
	}

	private static boolean isArrayOrCollection(Object v) {
		if (v instanceof Collection<?>) {
			return true;
		}
		return v instanceof Object[]
				|| v instanceof int[]
				|| v instanceof long[]
				|| v instanceof Integer[]
				|| v instanceof Long[];
	}

	private static List<Object> materialIdsToElementList(Object v) {
		if (v instanceof Collection<?> c) {
			return new ArrayList<>(c);
		}
		if (v instanceof Object[] arr) {
			return new ArrayList<>(Arrays.asList(arr));
		}
		if (v instanceof int[] arr) {
			List<Object> out = new ArrayList<>(arr.length);
			for (int x : arr) {
				out.add(x);
			}
			return out;
		}
		if (v instanceof long[] arr) {
			List<Object> out = new ArrayList<>(arr.length);
			for (long x : arr) {
				out.add(x);
			}
			return out;
		}
		if (v instanceof Integer[] arr) {
			return new ArrayList<>(Arrays.asList(arr));
		}
		if (v instanceof Long[] arr) {
			return new ArrayList<>(Arrays.asList(arr));
		}
		return List.of();
	}

	/** 元素无法解析为 long 时返回 null；空列表返回空 List。 */
	private static List<Long> parseMaterialIdElements(List<Object> elems) {
		List<Long> out = new ArrayList<>(elems.size());
		for (Object elem : elems) {
			if (elem == null) {
				return null;
			}
			try {
				if (elem instanceof Number n) {
					out.add(n.longValue());
				} else {
					out.add(Long.parseLong(elem.toString().trim()));
				}
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return out;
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

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@Operation(
			summary = "更新资源位",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.update）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：name/description/materialIds 必填（批全角「，」连接无尾逗号；"
							+ "materialIds 须数组，元素整数，空数组=清空关联）；resourceLevelId 缺失/空白 → status=false，非数字 → 422；"
							+ "shopId 字符串作 **UPDATE WHERE 精确匹配**（缺省空串；materialIds 非空时须可 parse Long 否则真实 500）；"
							+ "imageUrl 缺省置 null（覆盖）；status 强制 active。id+company 查无 → status=false。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**（**UPDATE 0 行也 true**）。"
							+ "副作用（@Transactional）：UPDATE resource_level + DELETE 全部 rel_service（不带 shop 条件）+ 按 materialIds 重建 INSERT + 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ResourceLevelUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名并挂 2 个服务项目",
													value =
													"{\"resourceLevelId\":3,\"name\":\"包厢A\",\"description\":\"可容纳 6 人\",\"materialIds\":[10,"
															+ "11],\"shopId\":\"5\",\"imageUrl\":\"https://cdn.example.com/room.jpg\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（true 已更新/false id 无效或查无）。"
								+ "参数失败：data.status_code=422（批文案/resourceLevelId 格式错误）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelUpdateSuccessEnvelopeDoc.class,
													ResourceLevelUpdateBizFailEnvelopeDoc.class,
													ResourceLevelUpdateForbiddenDingoEnvelopeDoc.class,
													ResourceLevelUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "not-updated",
											summary = "id 缺失/查无（status=false，仍成功信封）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填批（全角「，」连接无尾逗号；嵌入 422）",
											value =
													"{\"data\":{\"message\":\"资源位名称必填，简介必填，服务项目必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "resourceLevelId 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"resourceLevelId 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.update】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；materialIds 非空且 shopId 非数字"
								+ "（NumberFormatException，事务回滚）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "resource.level.update")
	@PatchMapping(value = "/resource/level", name = "更新资源位")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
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

		reservationRoutePermissionPort.assertResourceLevelUpdateAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		List<Long> materialIds = validateUpdateResourceLevelInput(input);
		Long resourceLevelId = parseResourceLevelIdForUpdate(input);
		String shopIdStr = Objects.toString(input.get("shopId"), "").trim();
		Map<String, Object> post = buildUpdatePostData(companyId, input);

		boolean ok = resourceLevelUpdateService.updateResourceLevel(
				companyId, resourceLevelId, shopIdStr, post, materialIds);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/level");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "更新资源位");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", ok)));
	}

	/**
	 * 校验顺序：name → description → materialIds；多字段错误时用全角逗号拼接；不对 name/description 做长度上限（与 PATCH 一致）。
	 */
	private static List<Long> validateUpdateResourceLevelInput(Map<String, Object> input) {
		List<String> parts = new ArrayList<>();
		String name = input.get("name") != null ? input.get("name").toString().trim() : "";
		if (name.isEmpty()) {
			parts.add("资源位名称必填");
		}
		String description = input.get("description") != null ? input.get("description").toString().trim() : "";
		if (description.isEmpty()) {
			parts.add("简介必填");
		}

		List<Long> materialIds = null;
		if (!input.containsKey("materialIds")) {
			parts.add("服务项目必填");
		} else {
			Object mv = input.get("materialIds");
			if (mv == null) {
				parts.add("服务项目必填");
			} else if (mv instanceof String s && !StringUtils.hasText(s.trim())) {
				parts.add("服务项目必填");
			} else if (!isArrayOrCollection(mv)) {
				parts.add("服务项目必填");
			} else {
				List<Object> elems = materialIdsToElementList(mv);
				List<Long> parsed = parseMaterialIdElements(elems);
				if (parsed == null) {
					parts.add("服务项目格式错误");
				} else {
					materialIds = parsed;
				}
			}
		}

		if (!parts.isEmpty()) {
			throw new BadRequestException(String.join("\uFF0C", parts));
		}
		return materialIds != null ? materialIds : List.of();
	}

	/**
	 * 缺失或空白返回 null（查无行 → status false）；非空白但非法 long 抛 BadRequestException。
	 */
	private static Long parseResourceLevelIdForUpdate(Map<String, Object> input) {
		if (!input.containsKey("resourceLevelId")) {
			return null;
		}
		Object v = input.get("resourceLevelId");
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException("resourceLevelId 格式错误");
		}
	}

	private Map<String, Object> buildUpdatePostData(long companyId, Map<String, Object> input) {
		Map<String, Object> post = new LinkedHashMap<>();
		post.put("companyId", String.valueOf(companyId));
		post.put("shopId", Objects.toString(input.get("shopId"), "").trim());
		post.put("shopName", Objects.toString(input.get("shopName"), ""));
		String name = input.get("name") != null ? input.get("name").toString().trim() : "";
		String description = input.get("description") != null ? input.get("description").toString().trim() : "";
		post.put("name", name);
		post.put("description", description);
		if (input.containsKey("imageUrl")) {
			Object iu = input.get("imageUrl");
			if (iu == null) {
				post.put("image_url", null);
			} else {
				String s = iu.toString().trim();
				post.put("image_url", s.isEmpty() ? null : s);
			}
		} else {
			post.put("image_url", null);
		}
		post.put("status", "active");
		return post;
	}

	@Operation(
			summary = "删除资源位",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.delete）+ 公司激活校验。"
							+ "入参 2 query：resource_level_id（**缺失/空白/非数字 → 不报错 status=false**）、shop_id（**null → IS NULL；空串 → =0；"
							+ "数字 → eq；非数字 → 原样字符串 eq**；作用于排班/记录校验与主表删除条件）。"
							+ "删除前校验：已有排班 → 422「该资源位已有排班，不可删除」；已有预约记录 → 422「该资源位已有预约记录，不可删除」；id+company 查无 → status=false。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status}}**（true 已删/false 未删）。"
							+ "副作用（@Transactional）：DELETE resource_level + resource_level_rel_service（**rel 不带 shop 条件**）+ 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.delete")
	@Parameter(
			name = "resource_level_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "资源位 ID（缺失/空白/非数字 → 不报错，status=false）",
			schema = @Schema(type = "string"),
			example = "3")
	@Parameter(
			name = "shop_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（**缺省 null → shop_id IS NULL（平台资源位）**；空串 → =0；数字 → 精确；非数字 → 原样字符串匹配）",
			schema = @Schema(type = "string"),
			example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（true 已删/false id 无效或查无）。"
								+ "业务失败：data.status_code=422（已有排班/预约记录不可删除）；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelDeleteSuccessEnvelopeDoc.class,
													ResourceLevelDeleteBizFailEnvelopeDoc.class,
													ResourceLevelDeleteForbiddenDingoEnvelopeDoc.class,
													ResourceLevelDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "not-deleted",
											summary = "id 无效/查无（status=false，仍成功信封）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-shift",
											summary = "已有排班（嵌入 422）",
											value = "{\"data\":{\"message\":\"该资源位已有排班，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-record",
											summary = "已有预约记录（嵌入 422）",
											value = "{\"data\":{\"message\":\"该资源位已有预约记录，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.delete】\","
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
	@Activated(routeAlias = "resource.level.delete")
	@DeleteMapping(value = "/resource/level", name = "删除资源位")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteData(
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

		reservationRoutePermissionPort.assertResourceLevelDeleteAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, String> queryMap = toQueryStringMap(request);
		String resourceLevelId = queryMap.get("resource_level_id");
		String shopId = queryMap.get("shop_id");
		boolean result = resourceLevelDeleteService.deleteResourceLevel(companyId, resourceLevelId, shopId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/level");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(queryMap));
		} catch (Exception e) {
			logCtx.put("params", queryMap.toString());
		}
		logCtx.put("operator_name", "删除资源位");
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
			summary = "获取资源位详细信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.get）+ 公司激活校验。"
							+ "入参 1 path：id（空白/非数字不报错）。**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "命中且有关联 → 恒 12 键（驼峰；companyId/shopId/quantity **字符串**；materialIds 按 shop_id/material_id 升序）；"
							+ "**id 无效/主行查无/rel_service 无行 → 空数组 []（均不报错）**。只读 + 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.get")
	@Parameter(
			name = "id",
			in = ParameterIn.PATH,
			required = true,
			description = "资源位 ID（路径段；空白/非数字/查无/无关联 → 不报错，data=[]）",
			schema = @Schema(type = "string"),
			example = "3")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 12 键 / 无效/查无/无关联 → []。"
								+ "权限/激活失败：data.status_code=403。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelGetSuccessEnvelopeDoc.class,
													ResourceLevelGetForbiddenDingoEnvelopeDoc.class,
													ResourceLevelGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（12 键含 materialIds）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"resourceLevelId\":3,\"companyId\":\"1\",\""
															+ "shopId\":\"5\",\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"description\":\"可容纳 6 人\",\"stat"
															+ "us\":\"active\",\"imageUrl\":\"https://cdn.example.com/room.jpg\",\"quantity\":\"1\",\"c"
															+ "reated\":1764806400,\"updated\":null,\"materialIds\":[10,11]}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 无效/查无/无关联（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.get】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.get】\","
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
	@Activated(routeAlias = "resource.level.get")
	@GetMapping(value = "/resource/level/{id}", name = "获取资源位详细信息")
	public ResponseEntity<ApiResult<Object>> getData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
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

		reservationRoutePermissionPort.assertResourceLevelGetAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Object result = resourceLevelGetService.getResourceLevel(companyId, id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/level/" + id);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", id)));
		} catch (Exception e) {
			logCtx.put("params", Map.of("id", id).toString());
		}
		logCtx.put("operator_name", "获取资源位详细信息");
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

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取资源位列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.list）+ 公司激活校验。"
							+ "入参 3 query：page/pageSize **必填仅校验**（page ≥1 整数；pageSize 1..50 整数；错误块全角「，」连接末尾带「，」422）；"
							+ "**实际查询固定第 1 页 100 条（page/pageSize 不参与）**，resource_level_id DESC，不过滤 status；shopId 可选（空白 → 全部门店，字符串精确）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**，行恒 12 键（companyId/shopId/quantity 字符串；"
							+ "**materialIds 无关联 → null**）。只读 + 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.list")
	@Parameter(
			name = "shopId",
			in = ParameterIn.QUERY,
			required = false,
			description = "门店 ID（可选；空白 → 全部门店；字符串精确匹配 shop_id）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "page",
			in = ParameterIn.QUERY,
			required = true,
			description = "页码（**必填仅校验不参与查询**：缺失 → 422「page 字段是必须的」；＜1 → 「page 必须至少为 1」；非整数 → 「page 必须是一个整数」）",
			schema = @Schema(type = "string"),
			example = "1")
	@Parameter(
			name = "pageSize",
			in = ParameterIn.QUERY,
			required = true,
			description = "每页条数（**必填仅校验不参与查询（实际固定 100）**：缺失 → 422「pageSize 字段是必须的」；＜1 → 至少为 1；>50 → 「pageSize 不能大于 50」；非整数 → 必须是一个整数）",
			schema = @Schema(type = "string"),
			example = "50")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（12 键行，固定前 100 条）。"
								+ "参数失败：data.status_code=422；权限/激活失败：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelListSuccessEnvelopeDoc.class,
													ResourceLevelListBizFailEnvelopeDoc.class,
													ResourceLevelListForbiddenDingoEnvelopeDoc.class,
													ResourceLevelListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（materialIds 有值）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"resourceLevel"
															+ "Id\":3,\"companyId\":\"1\",\"shopId\":\"5\",\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"des"
															+ "cription\":\"可容纳 6 人\",\"status\":\"active\",\"imageUrl\":\"https://cdn.example.com/room"
															+ ".jpg\",\"quantity\":\"1\",\"created\":1764806400,\"updated\":null,\"materialIds\":[10,11"
															+ "]}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无资源位",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page/pageSize 缺失（块「，」连接末尾带「，」；嵌入 422）",
											value =
													"{\"data\":{\"message\":\"page 字段是必须的，pageSize 字段是必须的，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.list】\","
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
	@Activated(routeAlias = "resource.level.list")
	@GetMapping(value = "/resource/levellist", name = "获取资源位列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getListData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "shopId", required = false) String shopId) {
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

		reservationRoutePermissionPort.assertResourceLevelListAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, String> queryMap = toQueryStringMap(request);
		validateResourceLevelListQuery(queryMap);

		String shopFilter = shopId == null ? null : shopId.trim();
		if (shopFilter != null && shopFilter.isEmpty()) {
			shopFilter = null;
		}
		Map<String, Object> data = resourceLevelListService.listResourceLevels(companyId, shopFilter);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/levellist");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(queryMap));
		} catch (Exception e) {
			logCtx.put("params", queryMap.toString());
		}
		logCtx.put("operator_name", "获取资源位列表");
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

	/**
	 * 与校验规则一致：page、pageSize 必填；page≥1；pageSize 1～50。多字段错误按字段块用全角逗号连接，整体末尾保留全角逗号。
	 */
	private static void validateResourceLevelListQuery(Map<String, String> queryMap) {
		List<String> fieldBlocks = new ArrayList<>();
		List<String> pageErrs = new ArrayList<>();
		String pageRaw = queryMap.get("page");
		if (!StringUtils.hasText(pageRaw == null ? "" : pageRaw.trim())) {
			pageErrs.add("page 字段是必须的");
		} else {
			try {
				int p = Integer.parseInt(pageRaw.trim());
				if (p < 1) {
					pageErrs.add("page 必须至少为 1");
				}
			} catch (NumberFormatException e) {
				pageErrs.add("page 必须是一个整数");
			}
		}
		if (!pageErrs.isEmpty()) {
			fieldBlocks.add(String.join("\uFF0C", pageErrs));
		}

		List<String> pageSizeErrs = new ArrayList<>();
		String psRaw = queryMap.get("pageSize");
		if (!StringUtils.hasText(psRaw == null ? "" : psRaw.trim())) {
			pageSizeErrs.add("pageSize 字段是必须的");
		} else {
			try {
				int ps = Integer.parseInt(psRaw.trim());
				if (ps < 1) {
					pageSizeErrs.add("pageSize 必须至少为 1");
				} else if (ps > 50) {
					pageSizeErrs.add("pageSize 不能大于 50");
				}
			} catch (NumberFormatException e) {
				pageSizeErrs.add("pageSize 必须是一个整数");
			}
		}
		if (!pageSizeErrs.isEmpty()) {
			fieldBlocks.add(String.join("\uFF0C", pageSizeErrs));
		}

		if (!fieldBlocks.isEmpty()) {
			StringBuilder sb = new StringBuilder();
			for (String block : fieldBlocks) {
				sb.append(block).append("\uFF0C");
			}
			throw new ResourceException(sb.toString());
		}
	}

	@Operation(
			summary = "修改资源状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失 →「未登录」→ 真实 401 固定文案包装；"
							+ "company_id null/≤0 →「未激活」→ 嵌入 403）+ 路由权限（resource.level.set.status）+ 公司激活校验。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：resourceLevelId（缺失/空白/非数字 → 不报错 data=[]）；"
							+ "status（**String.valueOf 后精确等于字符串 true → active；其他一切值（含 Boolean true/1）→ invalid**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 更新后重查恒 11 键（无 materialIds；status=本次写入值）；"
							+ "id 无效/查无/重查消失 → 空数组 []。副作用（@Transactional）：UPDATE 仅 status 列（**不写 updated**）+ 操作员日志（失败忽略）。"
							+ "@Activated(resource.level.set.status) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "resource.level.set.status",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ResourceLevelSetStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-status-body",
															summary = "下架（status 非 true 字符串 → invalid）",
															value = "{\"resourceLevelId\":3,\"status\":\"false\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 11 键更新行 / id 无效或查无 → []。"
								+ "权限/激活失败：data.status_code=403。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ResourceLevelSetStatusSuccessEnvelopeDoc.class,
													ResourceLevelSetStatusForbiddenDingoEnvelopeDoc.class,
													ResourceLevelSetStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下架成功（status=invalid）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"resourceLevelId\":3,\"companyId\":\"1\",\""
															+ "shopId\":\"5\",\"shopName\":\"示例门店\",\"name\":\"包厢A\",\"description\":\"可容纳 6 人\",\"stat"
															+ "us\":\"invalid\",\"imageUrl\":\"https://cdn.example.com/room.jpg\",\"quantity\":\"1\",\""
															+ "created\":1764806400,\"updated\":null}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 无效/查无（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限失败（嵌入 403）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.set.status】\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【resource.level.set.status】\","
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
	@Activated(routeAlias = "resource.level.set.status")
	@PutMapping(value = "/resource/setlevelstatus", name = "修改资源状态")
	public ResponseEntity<ApiResult<Object>> updateResourceLevelStatus(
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

		reservationRoutePermissionPort.assertResourceLevelSetStatusAllowed(user);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);
		String newStatus = resolveSetLevelStatus(input);
		Long resourceLevelId = parseResourceLevelIdForSetStatus(input);
		Object result = resourceLevelSetStatusService.updateResourceLevelStatus(companyId, resourceLevelId, newStatus);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/resource/setlevelstatus");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(input));
		} catch (Exception e) {
			logCtx.put("params", input.toString());
		}
		logCtx.put("operator_name", "修改资源状态");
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

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String resolveSetLevelStatus(Map<String, Object> input) {
		Object raw = input.get("status");
		if (raw == null) {
			return "invalid";
		}
		String s = String.valueOf(raw);
		return "true".equals(s) ? "active" : "invalid";
	}

	/** 非法 long 返回 null（查无行 → 空数组），不抛校验异常。 */
	private static Long parseResourceLevelIdForSetStatus(Map<String, Object> input) {
		if (!input.containsKey("resourceLevelId")) {
			return null;
		}
		Object v = input.get("resourceLevelId");
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
