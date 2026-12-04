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

package cn.shopex.ecshopx.wsugc.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBadgeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.badge.BadgeCreateService;
import cn.shopex.ecshopx.wsugc.service.badge.BadgeDeleteService;
import cn.shopex.ecshopx.wsugc.service.badge.BadgeDetailService;
import cn.shopex.ecshopx.wsugc.service.badge.BadgeListService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-UGC角标", description = "UGC 角标管理（ugc badge）")
@RestController("wsugcAdminV1Badge")
@RequestMapping("/api/v1/ugc/badge")
public class BadgeController {

	private final BadgeCreateService badgeCreateService;
	private final BadgeDeleteService badgeDeleteService;
	private final BadgeDetailService badgeDetailService;
	private final BadgeListService badgeListService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public BadgeController(
			BadgeCreateService badgeCreateService,
			BadgeDeleteService badgeDeleteService,
			BadgeDetailService badgeDetailService,
			BadgeListService badgeListService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.badgeCreateService = badgeCreateService;
		this.badgeDeleteService = badgeDeleteService;
		this.badgeDetailService = badgeDetailService;
		this.badgeListService = badgeListService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "新建角标",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **Unauth"
					+ "orizedException「未登录」；类级 Dingo 未开 unauthorized → 真实 401 标准 ApiResult {code:401,msg:未登录}**）。**无"
					+ " @Activated**。@FlexibleBody(required=false) Map：**Content-Type 含 application/json 时 query 非空白值先入、body"
					+ " 全键覆盖；否则仅 body**；JSON body 非法 → 真实 400。"
					+ "badge_id 缺席/null/空白 → 新建；整数 → 更新（行不存在 → 422「未查询到更新数据」；他租户 → 422「无权访问该角标」；非整数 → 422「badge_id 格式无"
					+ "效」）。badge_name 必填（422「角标名称不能为空」；本租户同名且非本行 → 422「同名角标已存在」）。badge_memo 可 null。新建/更新恒重置 p_order=0/so"
					+ "urce=2/is_top=0/status=1（enabled 新建 1 更新保留）；operator_id/mobile/company_id 取 JWT（company_id 缺省 1）。"
					+ "副作用：INSERT/UPDATE badge + 操作日志（失败忽略）。成功 data 恒 19 键（行 18 字段 + message=创建角标成功/更新角标成功）。POST 触发类级 @Sh"
					+ "opLog。",
			operationId = "ugc.badge.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "badge_name 必填；badge_id 有值走更新；JSON CT 时 query 先入 body 覆盖",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcBadgeCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "badge-create-body",
															summary = "新建角标",
															value = "{\"badge_name\":\"新品\",\"badge_memo\":\"新品上架角标\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=角标行 19 键（含 message）。业务失败：data.status_code=422（badge_id 格式无效 / 角标名称不能为空 / 同名角标已存在 / 未查询到更新数据 / 无权访问该角标）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcBadgeCreateSuccessEnvelopeDoc.class,
													WsugcBadgeCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（19 键；message=创建角标成功）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"badge_id\":1,\"badge_name\":\"新品\",\"badge"
													+ "_memo\":\"新品上架角标\",\"created\":1767225600,\"p_order\":0,\"is_top\":0,\"user_id\":0,\"com"
													+ "pany_id\":1,\"enabled\":1,\"status\":1,\"operator_id\":1001,\"source\":2,\"updated\":176"
													+ "7225600,\"ai_verify_time\":null,\"manual_verify_time\":null,\"manual_refuse_reason\":nul"
													+ "l,\"ai_refuse_reason\":null,\"mobile\":\"\",\"message\":\"创建角标成功\"}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同名角标已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"同名角标已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "角标名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"角标名称不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map（类级 Dingo 未开 unauthorized）→ 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（操作日志异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/create", name = "新建角标")
	public ResponseEntity<ApiResult<Map<String, Object>>> createBadge(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = badgeCreateService.createOrUpdate(merged, operatorJwt);

		long companyId = readLong(ud, "company_id", 1L);
		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/badge/create");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "新建角标");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long readLong(Map<?, ?> ud, String key, long defaultVal) {
		Object v = ud.get(key);
		if (v == null) {
			return defaultVal;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	@Operation(
			summary = "角标列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 取 JWT 缺省 1；语言=country_code 缺省 zh-CN）。"
					+ "过滤：badge_name（**语言表命中 → 仅 data_id IN 不走主表 LIKE**；否则 LIKE 转义）、badge_memo LIKE、is_top 整数（非法→0）、**mobi"
					+ "le 优先于 nickname**（各自解析 user_id IN）。sort=\"field asc|desc\"（白名单 p_order/created/updated/badge_id/us"
					+ "er_id/is_top/status；非法 → 422「sort 参数格式无效」；非 p_order 追加 p_order asc）；缺省 p_order asc + created desc。"
					+ "**data 多态：无数据 → data=[]（非 {list,total_count}）**；命中 → {list,total_count}（行键 ksort：基础 11 键 + created_text"
					+ "/status_text + 4 个 *_lang/userInfo 条件键 + **rank 条件键（badge_name 搜索时：名称全等 -1 否则 badge_id，行按 rank,badge_id 升序）**"
					+ "）。只读；GET 不触发类级 @ShopLog。@Activated(ugc.badge.list) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "ugc.badge.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 30）", example = "30", schema = @Schema(type = "integer", defaultValue = "30")),
				@Parameter(name = "badge_name", in = ParameterIn.QUERY,
						description = "名称过滤（语言表命中走 data_id IN；否则 LIKE；触发 rank 排序键）", example = "新品", schema = @Schema(type = "string")),
				@Parameter(name = "badge_memo", in = ParameterIn.QUERY,
						description = "备注 LIKE 过滤", example = "上架", schema = @Schema(type = "string")),
				@Parameter(name = "is_top", in = ParameterIn.QUERY,
						description = "置顶过滤（整数；非法 → 0）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "nickname", in = ParameterIn.QUERY,
						description = "昵称过滤（解析 user_id IN；mobile 提供时被忽略）", example = "用户A", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（优先于 nickname；解析 user_id IN）", example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "sort", in = ParameterIn.QUERY,
						description = "排序（field asc|desc；白名单 p_order/created/updated/badge_id/user_id/is_top/status；非法 → 422）", example = "created desc", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list,total_count} 或 []（无数据）。参数失败：data.status_code=422（sort 参数格式无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcBadgeListSuccessEnvelopeDoc.class,
													WsugcBadgeListBizFailEnvelopeDoc.class,
													WsugcBadgeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（13 键基础形态；条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [{\"badge_id\": 1, \"badge_me"
													+ "mo\": \"新品上架角标\", \"badge_name\": \"新品\", \"company_id\": 1, \"created\": 1767225600, \""
													+ "created_text\": \"2026-01-01 00:00:00\", \"is_top\": 0, \"p_order\": 0, \"source\": 2, "
													+ "\"status\": 1, \"status_text\": \"审核通过\", \"updated\": 1767225600, \"user_id\": 0}], \"t"
													+ "otal_count\": 1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（data 直接为 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 参数格式无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"sort 参数格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.badge.list】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map → 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.badge.list")
	@GetMapping(value = "/list", name = "角标列表")
	public ResponseEntity<ApiResult<Object>> getBadgeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "badge_name", required = false) String badgeName,
			@Parameter(hidden = true) @RequestParam(value = "badge_memo", required = false) String badgeMemo,
			@Parameter(hidden = true) @RequestParam(value = "is_top", required = false) String isTop,
			@Parameter(hidden = true) @RequestParam(value = "nickname", required = false) String nickname,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "sort", required = false) String sort) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readLong(operatorJwt, "company_id", 1L);
		String langTag = resolveAdminLangTag(operatorJwt);
		Object data = badgeListService.buildList(
				companyId, langTag, page, pageSize, badgeName, badgeMemo, isTop, nickname, mobile, sort);
		if (data instanceof List<?> list && list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> body = (Map<String, Object>) data;
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "角标详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}，类级 Dingo 未开 unauthorized）。query badge_id：**缺失/空白/非整数/查无本租户行 → data.ba"
					+ "dge_info=null 不报错**（company_id 取 JWT 缺省 1）。"
					+ "命中 → badge_info 键按字母序（ksort）：基础 18 键 + created_text（created>0，yyyy-MM-dd HH:mm:ss 系统时区）+ status"
					+ "_text（0 待审核/1 审核通过/2 机器拒绝/3 待人工审核/4 人工拒绝，其他空串）+ **4 个 *_lang 条件键**（badge_name/badge_memo/ai_refus"
					+ "e_reason/manual_refuse_reason；请求语言=JWT country_code 缺省 zh-CN，outside 语言表有非空译文才出现并覆盖原字段）+ **userInf"
					+ "o 条件键**（user_id 非 0：会员服务合并后仅 avatar/headimgurl/nickname/user_id/username 存在者）。ai/manual_verify_time "
					+ "0/null → null。只读；GET 不触发类级 @ShopLog。@Activated(ugc.badge.detail) 失败 → HTTP 200 + data.status_c"
					+ "ode=500 + data.code（400500/400002/42014）。",
			operationId = "ugc.badge.detail",
			parameters = {
				@Parameter(name = "badge_id", in = ParameterIn.QUERY,
						description = "角标 id（缺失/空白/非整数/查无 → badge_info=null 不报错）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={badge_info}（命中 → 键排序详情行；未命中 → null）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcBadgeDetailSuccessEnvelopeDoc.class,
													WsugcBadgeDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（20 键基础形态；*_lang/userInfo 条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"badge_info\": {\"ai_refuse_reason\": "
													+ "null, \"ai_verify_time\": null, \"badge_id\": 1, \"badge_memo\": \"新品上架角标\", \"badge_nam"
													+ "e\": \"新品\", \"company_id\": 1, \"created\": 1767225600, \"created_text\": \"2026-01-01 "
													+ "00:00:00\", \"enabled\": 1, \"is_top\": 0, \"manual_refuse_reason\": null, \"manual_veri"
													+ "fy_time\": null, \"mobile\": \"\", \"operator_id\": 1001, \"p_order\": 0, \"source\": 2,"
													+ " \"status\": 1, \"status_text\": \"审核通过\", \"updated\": 1767225600, \"user_id\": 0}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缺失/查无（badge_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"badge_info\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.badge.detail】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map → 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.badge.detail")
	@GetMapping(value = "/detail", name = "角标详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBadgeDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "badge_id", required = false) String badgeId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		String langTag = resolveAdminLangTag(operatorJwt);
		Map<String, Object> inner = badgeDetailService.buildResponse(badgeId, operatorJwt, langTag);
		return ResponseEntity.ok(ApiResult.ok(inner));
	}

	private static String resolveAdminLangTag(Map<String, Object> operatorJwt) {
		Object cc = operatorJwt.get("country_code");
		if (cc != null && StringUtils.hasText(cc.toString())) {
			return cc.toString().trim();
		}
		return "zh-CN";
	}

	@Operation(
			summary = "删除角标",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}，类级 Dingo 未开 unauthorized）。**无 @Activated**。@FlexibleBody(required=fals"
					+ "e) Map：JSON CT 时 query 非空白值先入、body 全键覆盖；否则仅 body；JSON body 非法 → 真实 400。"
					+ "badge_id 必填（null/空数组 → 422「badge_id参数不能为空」）；标量或数组；**可解析 long 的元素去重参与删除，不可解析元素仅回显不删除**；待删 id 无行/行数不匹配/他租户行 →"
					+ " 422「无权访问该角标」；全部不可解析 → 不删除仍成功。副作用：DELETE badge 批量 + 操作日志（失败忽略）。"
					+ "成功 data 恒 2 键：badge_id=**请求 token 原样回显数组**（Long 或 trim 字符串；标量也回显单元素数组）+ message=删除成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.badge.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "badge_id 标量或数组（可解析整数参与删除，其余仅回显）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcBadgeDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "badge-delete-body",
															summary = "批量删除角标",
															value = "{\"badge_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={badge_id 回显数组,message:删除成功}。业务失败：data.status_code=422（badge_id参数不能为空 / 无权访问该角标）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcBadgeDeleteSuccessEnvelopeDoc.class,
													WsugcBadgeDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（token 回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"badge_id\":[1,2],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "success-mixed",
											summary = "混合 token（abc 仅回显不删除，仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"badge_id\":[1,\"abc\"],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无权访问该角标（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该角标\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "badge_id参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"badge_id参数不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map → 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（操作日志异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/delete", name = "删除角标")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteBadge(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		// ECX-10929：删除角标须限定当前租户
		long companyId = readLong(ud, "company_id", 1L);
		Map<String, Object> data = badgeDeleteService.deleteBadges(merged, companyId);

		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/badge/delete");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "删除角标");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
