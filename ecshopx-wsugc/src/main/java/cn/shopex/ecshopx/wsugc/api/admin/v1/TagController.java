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
import cn.shopex.ecshopx.common.exception.BadRequestException;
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
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagVerifyBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTagVerifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.tag.TagCreateService;
import cn.shopex.ecshopx.wsugc.service.tag.TagDetailService;
import cn.shopex.ecshopx.wsugc.service.tag.TagListService;
import cn.shopex.ecshopx.wsugc.service.tag.TagVerifyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "管理端-UGC图片标签", description = "UGC 图片标签管理（ugc tag）")
@RestController("wsugcAdminV1Tag")
@RequestMapping("/api/v1/ugc/tag")
public class TagController {

	private final TagCreateService tagCreateService;
	private final TagVerifyService tagVerifyService;
	private final TagDetailService tagDetailService;
	private final TagListService tagListService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final Environment environment;

	public TagController(
			TagCreateService tagCreateService,
			TagVerifyService tagVerifyService,
			TagDetailService tagDetailService,
			TagListService tagListService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			Environment environment) {
		this.tagCreateService = tagCreateService;
		this.tagVerifyService = tagVerifyService;
		this.tagDetailService = tagDetailService;
		this.tagListService = tagListService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.environment = environment;
	}

	@Operation(
			summary = "新建图片标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}）。**无 @Activated**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、b"
					+ "ody 覆盖；否则仅 body；JSON body 非法 → 真实 400。"
					+ "tag_name 必填（null/trim 空白 → 422「tag名称不能为空」）；**同名查重全局不限租户（代码原样）**→ 422「同名标签已存在」。恒置 user_id=0/p_order"
					+ "=0/source=2；operator_id/mobile/company_id 取 JWT（mobile 缺省字符串0、company_id 缺省 1；local profile 可用 body.user_id 兜底操作人）。"
					+ "副作用：INSERT tag + 操作日志（失败忽略）。成功 data=标签行 16 字段 + message=创建成功（恒 17 键，键按字母序）。POST 触发类级 @ShopLog。",
			operationId = "ugc.tag.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "tag_name 必填（全局唯一）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTagCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tag-create-body",
															summary = "新建图片标签",
															value = "{\"tag_name\":\"秋季新品\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=标签行 17 键（含 message=创建成功）。业务失败：data.status_code=422（tag名称不能为空 / 同名标签已存在）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTagCreateSuccessEnvelopeDoc.class,
													WsugcTagCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（17 键）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"ai_refuse_reason\": null, \"ai_verify"
													+ "_time\": null, \"company_id\": 1, \"created\": 1767225600, \"enabled\": 1, \"manual_refu"
													+ "se_reason\": null, \"manual_verify_time\": null, \"message\": \"创建成功\", \"mobile\": \"0"
													+ "\", \"operator_id\": 1001, \"p_order\": 0, \"source\": 2, \"status\": 1, \"tag_id\": 1, "
													+ "\"tag_name\": \"秋季新品\", \"updated\": 1767225600, \"user_id\": 0}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同名标签已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"同名标签已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tag名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"tag名称不能为空\",\"status_code\":422}}")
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
	@PostMapping(value = "/create", name = "新建图片标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		boolean local = environment.acceptsProfiles(Profiles.of("local"));
		Map<String, Object> data = tagCreateService.create(merged, operatorJwt, local);

		long companyId = readLong(ud, "company_id", 1L);
		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/tag/create");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "新建图片标签");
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

	@Operation(
			summary = "审核标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；方法内 JWT 缺失取空 Map（company_id 缺省 1）。"
					+ "**无 @Activated**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；form 时 tag_id/tag_id[] 可解析"
					+ " long 去重覆盖；JSON body 非法 → 真实 400。"
					+ "status 必填非 0 整数（缺席/null/0 → 422「status参数不能为空」；小数/Boolean/非整数串 → 422「status参数格式无效」）。tag_id 必填（null/空集合 → 422"
					+ "「tag_id参数不能为空」；元素全部须可解析整数否则 422「tag_id 格式无效」）。refuse_reason 可 null（落库空串）。"
					+ "**拒绝式租户守卫**：无行/行数不匹配/他租户 → 422「无权访问该标签」。副作用：UPDATE tag.status/manual_refuse_reason/**manual_verify_tim"
					+ "e=当前秒** + 操作日志（失败忽略）；无积分/消息联动；无事务注解。"
					+ "成功 data 恒 5 键：tag_id 回显（数组 → Long 数组；标量 → Long）+ **status 请求原值回显（字符串输入回显字符串）** + refuse_reason 原值 + manual_refu"
					+ "se_reason + message=审核成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.tag.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "status 非 0 整数 + tag_id 标量/数组（全部可解析）；refuse_reason 可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTagVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tag-verify-body",
															summary = "人工拒绝两个标签",
															value = "{\"status\":4,\"tag_id\":[1,2],\"refuse_reason\":\"包含违规内容\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键（message=审核成功）。失败：data.status_code=422（status・tag_id 系文案 / 无权访问该标签）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTagVerifySuccessEnvelopeDoc.class,
													WsugcTagVerifyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "拒绝成功（数组回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":[1,2],\"status\":4,\"refuse_reaso"
													+ "n\":\"包含违规内容\",\"manual_refuse_reason\":\"包含违规内容\",\"message\":\"审核成功\"}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无权访问该标签（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该标签\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"status参数不能为空\",\"status_code\":422}}")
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺失取空 Map 不抛 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
	@PostMapping(value = "/verify", name = "审核标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> verifyTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeVerifyTagInput(request, body);
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		Map<String, Object> operatorJwt;
		if (raw instanceof Map<?, ?> m) {
			@SuppressWarnings("unchecked")
			Map<String, Object> cast = (Map<String, Object>) m;
			operatorJwt = cast;
		} else {
			operatorJwt = Collections.emptyMap();
		}
		boolean local = environment.acceptsProfiles(Profiles.of("local"));
		Map<String, Object> data = tagVerifyService.verify(merged, operatorJwt, local);

		Map<String, Object> ud = operatorJwt;
		long companyId = readLong(ud, "company_id", 1L);
		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/tag/verify");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "审核标签");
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

	private Map<String, Object> mergeVerifyTagInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(parameterMapToMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		List<Long> formIds = dedupeFormTagIds(request);
		if (!formIds.isEmpty()) {
			if (formIds.size() > 1) {
				merged.put("tag_id", formIds);
			} else {
				merged.put("tag_id", formIds.get(0));
			}
		}
		return merged;
	}

	private static List<Long> dedupeFormTagIds(HttpServletRequest request) {
		Set<Long> set = new LinkedHashSet<>();
		set.addAll(collectFormLongs(request, "tag_id"));
		set.addAll(collectFormLongs(request, "tag_id[]"));
		return new ArrayList<>(set);
	}

	private static List<Long> collectFormLongs(HttpServletRequest request, String paramName) {
		String[] vals = request.getParameterValues(paramName);
		if (vals == null) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String v : vals) {
			if (!StringUtils.hasText(v)) {
				continue;
			}
			try {
				out.add(Long.parseLong(v.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("tag_id 格式无效");
			}
		}
		return out;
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
			summary = "发布标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**无 @Activated**；类级 DINGO/DINGO_422（unauthor"
					+ "ized 未开）；POST 触发类级 @ShopLog。",
			operationId = "ugc.tag.enable"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/enable", name = "发布标签")
	public ResponseEntity<Void> enableTag() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1）。**恒过滤 enabled=1**。tag_name **前缀 LIKE**（触发 rank 排序键：名称全等 -1 否"
					+ "则 tag_id，行按 rank,tag_id 升序）；mobile 优先 nickname（解析 user_id IN）；status/source 整数（非数字忽略）。"
					+ "sort 白名单 11 字段（p_order/created/updated/tag_id/user_id/status/enabled/source/operator_id/c"
					+ "ompany_id/tag_name；非法 → 422「sort 参数格式无效」；非 p_order 追加 p_order asc）；缺省 p_order asc + created desc。"
					+ "**data 多态：无数据 → data=[]**；命中 → {list,total_count}。行键 ksort：详情同款 16 键 + created_text/updated_text（同值）/status"
					+ "_text/userInfo 条件键 + **mobile 恒保留（详情才移除）** + rank 条件键；verify_time 规则同详情。只读；GET 不触发类级 @ShopLog。"
					+ "@Activated(ugc.tag.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/420"
					+ "14）。",
			operationId = "ugc.tag.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 30）", example = "30", schema = @Schema(type = "integer", defaultValue = "30")),
				@Parameter(name = "tag_name", in = ParameterIn.QUERY,
						description = "标签名前缀过滤（LIKE name%；触发 rank 排序键）", example = "秋季", schema = @Schema(type = "string")),
				@Parameter(name = "nickname", in = ParameterIn.QUERY,
						description = "昵称过滤（解析 user_id IN；mobile 提供时被忽略）", example = "用户A", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（优先于 nickname）", example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态过滤（整数；非数字忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "source", in = ParameterIn.QUERY,
						description = "来源过滤（整数；非数字忽略）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "sort", in = ParameterIn.QUERY,
						description = "排序（field asc|desc；白名单 11 字段；非法 → 422）", example = "created desc", schema = @Schema(type = "string"))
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
													WsugcTagListSuccessEnvelopeDoc.class,
													WsugcTagListBizFailEnvelopeDoc.class,
													WsugcTagListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（19 键；mobile 恒保留；rank 条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [{\"ai_refuse_reason\": null,"
													+ " \"ai_verify_time\": null, \"company_id\": 1, \"created\": 1767225600, \"created_text\":"
													+ " \"2026-01-01 00:00:00\", \"enabled\": 1, \"manual_refuse_reason\": null, \"manual_verif"
													+ "y_time\": 0, \"mobile\": \"0\", \"operator_id\": 1001, \"p_order\": 0, \"source\": 2, \""
													+ "status\": 1, \"status_text\": \"审核通过\", \"tag_id\": 1, \"tag_name\": \"秋季新品\", \"updated"
													+ "\": 1767225600, \"updated_text\": \"2026-01-01 00:00:00\", \"user_id\": 0}], \"total_cou"
													+ "nt\": 1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 参数格式无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"sort 参数格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.tag.list】\",\"status_code\":500,\"code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.tag.list")
	@GetMapping(value = "/list", name = "标签列表")
	public ResponseEntity<ApiResult<Object>> getTagList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "tag_name", required = false) String tagName,
			@Parameter(hidden = true) @RequestParam(value = "nickname", required = false) String nickname,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "source", required = false) String source,
			@Parameter(hidden = true) @RequestParam(value = "sort", required = false) String sort) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readLong(operatorJwt, "company_id", 1L);
		Object data =
				tagListService.buildList(
						companyId, page, pageSize, tagName, nickname, mobile, status, source, sort);
		if (data instanceof List<?> list && list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> body = (Map<String, Object>) data;
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "标签详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1）。query tag_id：**缺失/空白/非整数/查无本租户行 → data.tag_info=null 不报"
					+ "错**。命中 → tag_info 键 ksort：基础 16 键 + created_text/updated_text（**同值**，created>0）+ status_text（5 枚举）+ userInfo 条"
					+ "件键（user_id 非 0：admin 白名单 username/avatar/headimgurl/nickname/user_id/mobile 存在者）。**user_id=0/null 时 mobile 键移除**；manua"
					+ "l_verify_time null→0、>0 → 时间文本；ai_verify_time null→null、0→字符串0、其他→数值。无语言切片。只读；GET 不触发类级 @ShopLog。"
					+ "@Activated(ugc.tag.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42"
					+ "014）。",
			operationId = "ugc.tag.detail",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.QUERY,
						description = "标签 id（缺失/空白/非整数/查无 → tag_info=null 不报错）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={tag_info}（命中 → 键排序行；未命中 → null）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTagDetailSuccessEnvelopeDoc.class,
													WsugcTagDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（user_id=0：mobile 已移除；18 键）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"tag_info\": {\"ai_refuse_reason\": nu"
													+ "ll, \"ai_verify_time\": null, \"company_id\": 1, \"created\": 1767225600, \"created_text"
													+ "\": \"2026-01-01 00:00:00\", \"enabled\": 1, \"manual_refuse_reason\": null, \"manual_ve"
													+ "rify_time\": 0, \"operator_id\": 1001, \"p_order\": 0, \"source\": 2, \"status\": 1, \"s"
													+ "tatus_text\": \"审核通过\", \"tag_id\": 1, \"tag_name\": \"秋季新品\", \"updated\": 1767225600, "
													+ "\"updated_text\": \"2026-01-01 00:00:00\", \"user_id\": 0}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缺失/查无（tag_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_info\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.tag.detail】\",\"status_code\":500,\"code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.tag.detail")
	@GetMapping(value = "/detail", name = "标签详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "tag_id", required = false) String tagId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		String langTag = resolveAdminLangTag(operatorJwt);
		Map<String, Object> data = tagDetailService.buildResponse(tagId, operatorJwt, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveAdminLangTag(Map<String, Object> operatorJwt) {
		Object cc = operatorJwt.get("country_code");
		if (cc != null && StringUtils.hasText(cc.toString())) {
			return cc.toString().trim();
		}
		return "zh-CN";
	}

	@Operation(
			summary = "删除标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**无 @Activated**；类级 DINGO/DINGO_422（unauthor"
					+ "ized 未开）；类级 @ShopLog（DELETE 是否记录随拦截器实现）。",
			operationId = "ugc.tag.delete"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/delete", name = "删除标签")
	public ResponseEntity<Void> deleteTag() {
		return ResponseEntity.ok().build();
	}
}
