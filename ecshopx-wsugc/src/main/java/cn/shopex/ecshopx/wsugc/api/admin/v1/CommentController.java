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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.comment.CommentDeleteService;
import cn.shopex.ecshopx.wsugc.service.comment.CommentDetailService;
import cn.shopex.ecshopx.wsugc.service.comment.CommentListService;
import cn.shopex.ecshopx.wsugc.service.comment.CommentVerifyService;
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
@Tag(name = "管理端-UGC评论", description = "UGC 评论管理（ugc comment）")
@RestController("wsugcAdminV1Comment")
@RequestMapping("/api/v1/ugc/comment")
public class CommentController {

	private final CommentVerifyService commentVerifyService;
	private final CommentDeleteService commentDeleteService;
	private final CommentDetailService commentDetailService;
	private final CommentListService commentListService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final Environment environment;

	public CommentController(
			CommentVerifyService commentVerifyService,
			CommentDeleteService commentDeleteService,
			CommentDetailService commentDetailService,
			CommentListService commentListService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			Environment environment) {
		this.commentVerifyService = commentVerifyService;
		this.commentDeleteService = commentDeleteService;
		this.commentDetailService = commentDetailService;
		this.commentListService = commentListService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.environment = environment;
	}

	@PostMapping(value = "/verify", name = "审核评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> verifyComment(
			HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeVerifyCommentInput(request, body);
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		Map<String, Object> operatorJwt;
		if (raw instanceof Map<?, ?> m) {
			@SuppressWarnings("unchecked")
			Map<String, Object> cast = (Map<String, Object>) m;
			operatorJwt = cast;
		} else {
			operatorJwt = Collections.emptyMap();
		}
		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		Map<String, Object> data = commentVerifyService.verify(merged, operatorJwt, local);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Map<String, Object> mergeVerifyCommentInput(HttpServletRequest request, Map<String, Object> body) {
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
		List<String> formIds = dedupeFormCommentIdStrings(request);
		if (!formIds.isEmpty()) {
			if (formIds.size() > 1) {
				merged.put("comment_id", formIds);
			} else {
				merged.put("comment_id", formIds.get(0));
			}
		}
		return merged;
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

	/** Form 表单项保留原始非空串，不在此处做数值解析（与 JSON 分支统一在 Service 内规范化）。 */
	private static List<String> dedupeFormCommentIdStrings(HttpServletRequest request) {
		Set<String> set = new LinkedHashSet<>();
		addTrimmedNonBlank(request, "comment_id", set);
		addTrimmedNonBlank(request, "comment_id[]", set);
		return new ArrayList<>(set);
	}

	private static void addTrimmedNonBlank(HttpServletRequest request, String paramName, Set<String> into) {
		String[] vals = request.getParameterValues(paramName);
		if (vals == null) {
			return;
		}
		for (String v : vals) {
			if (StringUtils.hasText(v)) {
				into.add(v.trim());
			}
		}
	}

	@Activated(routeAlias = "ugc.comment.list")
	@GetMapping(value = "/list", name = "评论列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCommentList(
			HttpServletRequest request,
			@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "nickname", required = false) String nickname,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "content", required = false) String content,
			@RequestParam(value = "sort", required = false) String sort) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readLong(operatorJwt.get("company_id"), 1L);
		String langTag = resolveAdminLangTag(operatorJwt);
		List<Long> postIds = collectPostIds(request);
		Map<String, Object> data =
				commentListService.buildList(
						companyId, langTag, page, pageSize, status, postIds, nickname, mobile, content, sort);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<Long> collectPostIds(HttpServletRequest request) {
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		addParsedLongs(request.getParameterValues("post_id"), ids);
		addParsedLongs(request.getParameterValues("post_id[]"), ids);
		return new ArrayList<>(ids);
	}

	private static void addParsedLongs(String[] values, LinkedHashSet<Long> into) {
		if (values == null) {
			return;
		}
		for (String v : values) {
			if (!StringUtils.hasText(v)) {
				continue;
			}
			try {
				into.add(Long.parseLong(v.trim()));
			} catch (NumberFormatException ignored) {
				// drop invalid token
			}
		}
	}

	private static long readLong(Object v, long defaultVal) {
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

	@Activated(routeAlias = "ugc.comment.detail")
	@GetMapping(value = "/detail", name = "评论详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCommentDetail(
			HttpServletRequest request,
			@RequestParam(value = "comment_id", required = false) String commentId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		String langTag = resolveAdminLangTag(operatorJwt);
		Map<String, Object> data = commentDetailService.buildResponse(commentId, operatorJwt, langTag);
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
			summary = "删除评论",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map 或 **company_id"
					+ " 缺失/非数字/≤0 → 真实 401 标准 ApiResult {code:401,msg:未登录}**，类级 Dingo 未开 unauthorized）。**无 @Activated**。"
					+ "@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；**form 时 comment_id/comment_id[] 原始非空串去重覆盖**"
					+ "（多值 → 数组，单值 → 标量）；JSON body 非法 → 真实 400。"
					+ "comment_id 必填（null/空数组 → 422「comment_id参数不能为空」）；标量或数组；可解析 long 去重后**仅删除本租户拥有的行（他租户/不存在 id 静默跳过不报错，与角标删除的拒绝式守卫不同）**；不可解"
					+ "析元素仅回显。副作用：评论多语言行删除 + DELETE comment 批量 + 操作日志（失败忽略）。"
					+ "成功 data 恒 2 键：comment_id=请求 token 原样回显数组 + message=删除成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.comment.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "comment_id 标量或数组（仅本租户可解析 id 被删除）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcCommentDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "comment-delete-body",
															summary = "批量删除评论",
															value = "{\"comment_id\":[101,102]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={comment_id 回显数组,message:删除成功}（他租户 id 跳过也成功）。业务失败：data.status_code=422（comment_id参数不能为空）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcCommentDeleteSuccessEnvelopeDoc.class,
													WsugcCommentDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（token 回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":[101,102],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "comment_id参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"comment_id参数不能为空\",\"status_code\":422}}")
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
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map 或 company_id 缺失・非数字・≤0 → 标准 ApiResult {code:401,msg:未登录}。",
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
												summary = "方法内 JWT/company_id 缺陷（标准 ApiResult 形态）",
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
	@PostMapping(value = "/delete", name = "删除评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readLongFromMap(ud, "company_id", 0L);
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeVerifyCommentInput(request, body);
		Map<String, Object> data = commentDeleteService.deleteComments(merged, companyId);

		long operatorId = readLongFromMap(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/comment/delete");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "删除评论");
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

	private static long readLongFromMap(Map<?, ?> ud, String key, long defaultVal) {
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
}
