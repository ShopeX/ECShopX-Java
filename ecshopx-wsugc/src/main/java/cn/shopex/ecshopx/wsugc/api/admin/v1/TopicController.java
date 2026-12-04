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
import cn.shopex.ecshopx.common.exception.ResourceException;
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
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicSetTopBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicSetTopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicSetTopBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicVerifyBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcTopicVerifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.topic.TopicCreateService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicDeleteService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicDetailService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicListService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicSetTopService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicVerifyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
@Tag(name = "管理端-UGC话题", description = "UGC 话题管理（ugc topic）")
@RestController("wsugcAdminV1Topic")
@RequestMapping("/api/v1/ugc/topic")
public class TopicController {

	private final TopicCreateService topicCreateService;
	private final TopicDetailService topicDetailService;
	private final TopicListService topicListService;
	private final TopicSetTopService topicSetTopService;
	private final TopicVerifyService topicVerifyService;
	private final TopicDeleteService topicDeleteService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final Environment environment;

	public TopicController(
			TopicCreateService topicCreateService,
			TopicDetailService topicDetailService,
			TopicListService topicListService,
			TopicSetTopService topicSetTopService,
			TopicVerifyService topicVerifyService,
			TopicDeleteService topicDeleteService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			Environment environment) {
		this.topicCreateService = topicCreateService;
		this.topicDetailService = topicDetailService;
		this.topicListService = topicListService;
		this.topicSetTopService = topicSetTopService;
		this.topicVerifyService = topicVerifyService;
		this.topicDeleteService = topicDeleteService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.environment = Objects.requireNonNull(environment, "environment");
	}

	@Operation(
			summary = "新建话题",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1）。**无 @Activated**。@FlexibleBody(required=false) Map：JSON CT"
					+ " 时 query 非空白先入、body 覆盖；否则仅 body；JSON body 非法 → 真实 400。"
					+ "topic_name 必填（null/trim 空白 → 422「话题名称不能为空」）；**本租户同名且非本行 → 422「同名话题已存在」**。topic_id 缺席/null/空白/≤0 → 新建；正整数"
					+ " → 更新（无行 → 422「未查询到更新数据」；他租户 → 422「无权访问该话题」；非整数 → 422「topic_id 格式无效」）。新建/更新恒重置 user_id=0/p_order=0/is_top="
					+ "0/source=2。副作用：INSERT/UPDATE topic + 操作日志（失败忽略）。"
					+ "成功 data=话题行 17 字段 + message（创建话题成功/更新话题成功），恒 18 键，键按字母序。POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "topic_name 必填；topic_id 有值走更新",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTopicCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "topic-create-body",
															summary = "新建话题",
															value = "{\"topic_name\":\"秋季穿搭\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=话题行 18 键（含 message）。业务失败：data.status_code=422（话题名称不能为空 / 同名话题已存在 / topic_id 格式无效 / 未查询到更新数据 / 无权访问该话题）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTopicCreateSuccessEnvelopeDoc.class,
													WsugcTopicCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（18 键）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"ai_refuse_reason\": null, \"ai_verify"
													+ "_time\": null, \"company_id\": 1, \"created\": 1767225600, \"enabled\": 1, \"is_top\": 0"
													+ ", \"manual_refuse_reason\": null, \"manual_verify_time\": null, \"message\": \"创建话题成功\","
													+ " \"mobile\": null, \"operator_id\": 1001, \"p_order\": 0, \"source\": 2, \"status\": 1, "
													+ "\"topic_id\": 1, \"topic_name\": \"秋季穿搭\", \"updated\": 1767225600, \"user_id\": 0}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同名话题已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"同名话题已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "话题名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"话题名称不能为空\",\"status_code\":422}}")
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
	@PostMapping(value = "/create", name = "新建话题")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTopic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = topicCreateService.createOrUpdate(merged, operatorJwt);

		long companyId = readLong(ud, "company_id", 1L);
		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/topic/create");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "新建话题");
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
			summary = "审核话题",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 "
					+ "标准 ApiResult {code:401,msg:未登录}；company_id 缺省 1）。**无 @Activated**。@FlexibleBody(required"
					+ "=false) Map：JSON CT 时 query 非空白先入、body 覆盖；否则仅 body。status 必填非 0 整数（**无枚举白名单**；小数/超 int/B"
					+ "oolean true/非数字串 → 422「status参数格式无效」；null/false/0/\"0\"/空白 → 422「status参数不能为空」）。topic_id"
					+ " 必填（null/false/空白/0/空集合 → 422「topic_id参数不能为空」）；标量或数组；元素 Number longValue 截断（负数/0 元素不拦截）、"
					+ "字符串非数字/空白/null → 422「topic_id 格式无效」；**无去重**。refuse_reason 可选：非 null → toString 落库 manual"
					+ "_refuse_reason；缺失/null → 空串（**通过审核也覆盖清空拒绝原因**）。**非法 JSON body 不产生真实 400**（required=false"
					+ " → null，落到 status 缺失 422）。副作用（**无事务**）：单条 UPDATE 本租户 topic_id IN → status/manual_refuse_"
					+ "reason/manual_verify_time=now；**影响行数 < id 个数 → 422「未查询到更新数据」（UPDATE 已生效不回滚；重复 id 也触发；拒绝式"
					+ "守卫）** + 操作日志（失败忽略）。无积分/消息联动（与笔记/评论审核不同）。成功 data 恒 6 键：topic_id 回显（集合 → long 数组，标量 → 单个）+"
					+ " status 原样 + refuse_reason 原样（缺失 → null）+ manual_refuse_reason + manual_verify_time + me"
					+ "ssage=审核成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "status + topic_id 必填；refuse_reason 可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTopicVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "topic-verify-body",
															summary = "批量审核通过",
															value = "{\"topic_id\":[1,2],\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键。业务失败：data.status_code=422（status参数不能为空 / status参数格式无效 / topic_id参数不能为空 / topic_id 格式无效 / 未查询到更新数据）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTopicVerifySuccessEnvelopeDoc.class,
													WsugcTopicVerifyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量通过（数组回显；refuse_reason 缺失 → null，落库空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_id\":[1,2],\"status\":1,\"refuse_rea"
					+ "son\":null,\"manual_refuse_reason\":\"\",\"manual_verify_time\":1767225600,\"message\":"
					+ "\"审核成功\"}}"),
									@ExampleObject(
											name = "success-reject",
											summary = "标量拒绝（status 字符串原样回显；拒绝原因落库）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_id\":1,\"status\":\"4\",\"refuse_rea"
					+ "son\":\"内容不合规\",\"manual_refuse_reason\":\"内容不合规\",\"manual_verify_time\":1767225600,\"m"
					+ "essage\":\"审核成功\"}}"),
									@ExampleObject(
											name = "fail-status-empty",
											summary = "status 缺失/0/false（嵌入 422）",
											value = "{\"data\":{\"message\":\"status参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status-format",
											summary = "status 小数/非数字串/Boolean true（嵌入 422）",
											value = "{\"data\":{\"message\":\"status参数格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-topic-empty",
											summary = "topic_id 缺失/0/空集合（嵌入 422）",
											value = "{\"data\":{\"message\":\"topic_id参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-topic-format",
											summary = "topic_id 元素非数字串/空白/null（嵌入 422）",
											value = "{\"data\":{\"message\":\"topic_id 格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "影响行数 < id 个数（他租户/不存在/重复 id；嵌入 422，UPDATE 已生效）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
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
	@PostMapping(value = "/verify", name = "审核话题")
	public ResponseEntity<ApiResult<Map<String, Object>>> verifyTopic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) rawJwt;
		boolean local = environment.acceptsProfiles(Profiles.of("local"));
		Map<String, Object> data = topicVerifyService.verify(merged, operatorJwt, local);

		long companyId = readLong(ud, "company_id", 1L);
		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/topic/verify");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "审核话题");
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
			summary = "置顶话题",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用（真实置顶走 POST /settop，ugc.topic.settop）。**无 @"
					+ "Activated**；类级 DINGO/DINGO_422（unauthorized 未开）；POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.top"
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
	@PostMapping(value = "/top", name = "置顶话题")
	public ResponseEntity<Void> topTopic() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "发布话题",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**无 @Activated**；类级 DINGO/DINGO_422（unauthor"
					+ "ized 未开）；POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.enable"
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
	@PostMapping(value = "/enable", name = "发布话题")
	public ResponseEntity<Void> enableTopic() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "话题列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 "
					+ "标准 ApiResult {code:401,msg:未登录}；company_id 缺省 1；语言=country_code 缺省 zh-CN）。仅过滤 company_id"
					+ "（**无 enabled=1，与标签列表不同**）。topic_name 先查语言表 contains（命中 → topic_id IN），否则前缀 LIKE（触发 rank "
					+ "排序键：显示名全等 -1 否则 topic_id，行按 rank,topic_id 升序，覆盖 sort）；is_top 非空才生效（整数解析失败按 0）；mobile 优先 "
					+ "nickname（解析 user_id IN）；status/source 整数（非数字忽略）。sort 白名单 12 字段（p_order/created/updated/t"
					+ "opic_id/user_id/status/source/is_top/enabled/operator_id/company_id/topic_name；非法 → 422「"
					+ "sort 参数格式无效」；非 p_order 追加 p_order asc）；缺省 p_order asc + created desc。**data 多态：无数据 → dat"
					+ "a=[]**；命中 → {list,total_count}。行键 ksort：详情同款 17 键 + created_text（无 updated_text）/status_"
					+ "text/userInfo 条件键 + **mobile 恒保留（详情才移除）** + 3 个 *_lang 条件键 + rank 条件键；verify_time 规则同详情。"
					+ "只读；GET 不触发类级 @ShopLog。@Activated(ugc.topic.list) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "ugc.topic.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 30）", example = "30", schema = @Schema(type = "integer", defaultValue = "30")),
				@Parameter(name = "topic_name", in = ParameterIn.QUERY,
						description = "话题名过滤（先语言表 contains 命中 → topic_id IN，否则前缀 LIKE name%；触发 rank 排序键）", example = "秋季", schema = @Schema(type = "string")),
				@Parameter(name = "is_top", in = ParameterIn.QUERY,
						description = "置顶过滤（非空才生效；整数解析失败按 0）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态过滤（整数；非数字忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "source", in = ParameterIn.QUERY,
						description = "来源过滤（整数；非数字忽略）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "nickname", in = ParameterIn.QUERY,
						description = "昵称过滤（解析 user_id IN；mobile 提供时被忽略）", example = "用户A", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（优先于 nickname）", example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "sort", in = ParameterIn.QUERY,
						description = "排序（field asc|desc；白名单 12 字段；非法 → 422）", example = "created desc", schema = @Schema(type = "string"))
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
													WsugcTopicListSuccessEnvelopeDoc.class,
													WsugcTopicListBizFailEnvelopeDoc.class,
													WsugcTopicListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（21 键：17 基础 + created_text + status_text + 2 个 *_lang；mobile 恒保留；rank/userInfo 条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [{\"ai_refuse_reason\": null,"
					+ " \"ai_refuse_reason_lang\": {\"zh-CN\": \"含敏感词\"}, \"ai_verify_time\": 0, \"company_id\""
					+ ": 1, \"created\": 1767225600, \"created_text\": \"2026-01-01 00:00:00\", \"enabled\": 1,"
					+ " \"is_top\": 0, \"manual_refuse_reason\": null, \"manual_verify_time\": 0, \"mobile\": "
					+ "\"13800138000\", \"operator_id\": 1001, \"p_order\": 0, \"source\": 2, \"status\": 1, \""
					+ "status_text\": \"审核通过\", \"topic_id\": 1, \"topic_name\": \"秋季穿搭\", \"topic_name_lang\":"
					+ " {\"zh-CN\": \"秋季穿搭\"}, \"updated\": 1767225600, \"user_id\": 0}], \"total_count\": 1}}"),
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
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.topic.list】\",\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "ugc.topic.list")
	@GetMapping(value = "/list", name = "话题列表")
	public ResponseEntity<ApiResult<Object>> getTopicList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "topic_name", required = false) String topicName,
			@Parameter(hidden = true) @RequestParam(value = "is_top", required = false) String isTop,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "source", required = false) String source,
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
		Object data =
				topicListService.buildList(
						companyId, langTag, page, pageSize, topicName, isTop, status, source, nickname, mobile, sort);
		if (data instanceof List<?> list && list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> body = (Map<String, Object>) data;
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "话题详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1；语言=country_code 缺省 zh-CN）。query topic_id：**缺失/空白/非整数/查无本租户"
					+ "行 → data.topic_info=null 不报错**。命中 → topic_info 键 ksort：基础 17 键 + created_text（created>0；**无 updated_text，与标签详情不同**）"
					+ "+ status_text（5 枚举）+ userInfo 条件键（user_id 非 0：admin 白名单 6 键）+ **3 个 *_lang 条件键**（topic_name/ai_refuse_reason/manu"
					+ "al_refuse_reason 语言译文覆盖原字段）。**user_id=0/null 时 mobile 键移除**；manual_verify_time >0 → 时间文本（0/null 原样）；ai_verify_tim"
					+ "e DB 原值。只读；GET 不触发类级 @ShopLog。@Activated(ugc.topic.detail) 失败 → HTTP 200 + data.status_code=500"
					+ " + data.code（400500/400002/42014）。",
			operationId = "ugc.topic.detail",
			parameters = {
				@Parameter(name = "topic_id", in = ParameterIn.QUERY,
						description = "话题 id（缺失/空白/非整数/查无 → topic_info=null 不报错）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={topic_info}（命中 → 键排序行；未命中 → null）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTopicDetailSuccessEnvelopeDoc.class,
													WsugcTopicDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（user_id=0：mobile 已移除；18 键；*_lang 条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"topic_info\": {\"ai_refuse_reason\": "
													+ "null, \"ai_verify_time\": null, \"company_id\": 1, \"created\": 1767225600, \"created_te"
													+ "xt\": \"2026-01-01 00:00:00\", \"enabled\": 1, \"is_top\": 0, \"manual_refuse_reason\": "
													+ "null, \"manual_verify_time\": null, \"operator_id\": 1001, \"p_order\": 0, \"source\": 2"
													+ ", \"status\": 1, \"status_text\": \"审核通过\", \"topic_id\": 1, \"topic_name\": \"秋季穿搭\", "
													+ "\"updated\": 1767225600, \"user_id\": 0}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缺失/查无（topic_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_info\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【ugc.topic.detail】\",\"status_code\":500,\"code\":400500"
													+ "}}")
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
	@Activated(routeAlias = "ugc.topic.detail")
	@GetMapping(value = "/detail", name = "话题详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTopicDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "topic_id", required = false) String topicId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		String langTag = resolveAdminLangTag(operatorJwt);
		Map<String, Object> data = topicDetailService.buildResponse(topicId, operatorJwt, langTag);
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
			summary = "删除话题",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map 或 **company_id"
					+ " 缺失/非数字/≤0 → 真实 401 标准 ApiResult {code:401,msg:未登录}**）。**无 @Activated**。@FlexibleBody(required=false)"
					+ " Map：JSON CT 时 query 先入、body 覆盖；form 时 topic_id/topic_id[] 原始非空串去重覆盖；JSON body 非法 → 真实 400。"
					+ "topic_id 必填（null/空集合 → 422「topic_id参数不能为空」）；标量或数组；可解析 long 去重后**仅删除本租户拥有的行（他租户/不存在 id 静默跳过，与评论删除同模式、与笔记删除的拒绝式守卫不同）**；不可解析元素仅回显。"
					+ "副作用（**事务**）：话题多语言行删除 + DELETE topic 批量 + 操作日志（失败忽略）。"
					+ "成功 data 恒 2 键：topic_id 回显（集合 → token 数组；标量 → 单个 token）+ message=删除成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "topic_id 标量或数组（仅本租户可解析 id 被删除）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTopicDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "topic-delete-body",
															summary = "批量删除话题",
															value = "{\"topic_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={topic_id 回显,message:删除成功}（他租户 id 跳过也成功）。业务失败：data.status_code=422（topic_id参数不能为空）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTopicDeleteSuccessEnvelopeDoc.class,
													WsugcTopicDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量删除成功（数组回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_id\":[1,2],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "success-scalar",
											summary = "标量删除成功（标量回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_id\":1,\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "topic_id参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"topic_id参数不能为空\",\"status_code\":422}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（事务回滚；操作日志异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/delete", name = "删除话题")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTopic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readLong(ud, "company_id", 0L);
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeDeleteTopicInput(request, body);
		Map<String, Object> data = topicDeleteService.deleteTopics(merged, companyId);

		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/topic/delete");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "删除话题");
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

	private Map<String, Object> mergeDeleteTopicInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapForTopicDelete(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(parameterMapToMapForTopicDelete(request));
		if (body != null) {
			merged.putAll(body);
		}
		List<String> formIds = dedupeFormTopicIdStrings(request);
		if (!formIds.isEmpty()) {
			if (formIds.size() > 1) {
				merged.put("topic_id", formIds);
			} else {
				merged.put("topic_id", formIds.get(0));
			}
		}
		return merged;
	}

	private static Map<String, Object> parameterMapToMapForTopicDelete(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static List<String> dedupeFormTopicIdStrings(HttpServletRequest request) {
		Set<String> set = new LinkedHashSet<>();
		addTrimmedNonBlank(request, "topic_id", set);
		addTrimmedNonBlank(request, "topic_id[]", set);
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

	@Operation(
			summary = "话题置顶",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 "
					+ "标准 ApiResult {code:401,msg:未登录}；company_id 缺省 1）。**无 @Activated**。@FlexibleBody(required"
					+ "=false) Map：JSON CT 时 query 非空白先入、body 覆盖；否则仅 body。topic_id 必填（缺失/null/空白串/空集合 → 422「top"
					+ "ic_id参数不能为空」）；标量或数组；**无去重**。元素正整数（Number longValue 截断小数）：≤0/非字符串非数字 → 422「topic_id 参数格式错"
					+ "误」；字符串非数字 → 422「未查询到更新数据」。**非法 JSON body 不产生真实 400**（required=false → null，落到 topic_id 缺"
					+ "失 422）。副作用（**无事务**）：先清本租户全部 is_top=1 → 0/p_order=0（**先于逐 id 校验，失败时清置顶与已处理行仍持久化**）；再逐 id "
					+ "本租户 select LIMIT 1（无行 → 422 未查询到更新数据，**拒绝式守卫，与删除静默跳过不同**），命中 → is_top=1、p_order=(n-k)*-1"
					+ "（首个 -n … 末个 -1）、updated=now + 操作日志（失败忽略）。成功 data 恒 2 键：allUpdate（每 id 一项 {is_top:1,p_ord"
					+ "er}）+ message=置顶成功。POST 触发类级 @ShopLog。",
			operationId = "ugc.topic.settop",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "topic_id 标量或数组（正整数；按输入顺序置顶，无去重）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcTopicSetTopBodyDoc.class),
											examples =
													@ExampleObject(
															name = "topic-settop-body",
															summary = "批量置顶话题",
															value = "{\"topic_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={allUpdate,message:置顶成功}。业务失败：data.status_code=422（topic_id参数不能为空 / topic_id 参数格式错误 / 未查询到更新数据）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcTopicSetTopSuccessEnvelopeDoc.class,
													WsugcTopicSetTopBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量置顶成功（allUpdate 每项 is_top=1，p_order 首个 -n … 末个 -1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"allUpdate\":[{\"is_top\":1,\"p_order\":-2}"
					+ ",{\"is_top\":1,\"p_order\":-1}],\"message\":\"置顶成功\"}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "topic_id 缺失/空白/空集合（嵌入 422）",
											value = "{\"data\":{\"message\":\"topic_id参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "topic_id 元素 ≤0/非数字类型（嵌入 422）",
											value = "{\"data\":{\"message\":\"topic_id 参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "字符串元素非数字/本租户无匹配行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（清置顶已持久化，无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/settop", name = "话题置顶")
	public ResponseEntity<ApiResult<Map<String, Object>>> setTopTopic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		List<Long> topicIds = parseTopicIdListForSetTop(merged);
		long companyId = readLong(ud, "company_id", 1L);
		Map<String, Object> data = topicSetTopService.setTop(companyId, topicIds);

		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/topic/settop");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "话题置顶");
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

	private static List<Long> parseTopicIdListForSetTop(Map<String, Object> input) {
		if (!input.containsKey("topic_id") || input.get("topic_id") == null) {
			throw new ResourceException("topic_id参数不能为空");
		}
		Object raw = input.get("topic_id");
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new ResourceException("topic_id参数不能为空");
			}
			return List.of(parseTopicIdElementForSetTop(t));
		}
		if (raw instanceof Number n) {
			return List.of(parseTopicIdElementForSetTop(n));
		}
		if (raw instanceof Collection<?> c) {
			// 空集合视为未提供有效 topic_id
			if (c.isEmpty()) {
				throw new ResourceException("topic_id参数不能为空");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : c) {
				out.add(parseTopicIdElementForSetTop(el));
			}
			return out;
		}
		throw new BadRequestException("topic_id 参数格式错误");
	}

	private static Long parseTopicIdElementForSetTop(Object el) {
		if (el instanceof Number n) {
			long v = n.longValue();
			if (v <= 0) {
				throw new BadRequestException("topic_id 参数格式错误");
			}
			return v;
		}
		if (el instanceof String s) {
			String t = s.trim();
			try {
				long v = Long.parseLong(t);
				if (v <= 0) {
					throw new BadRequestException("topic_id 参数格式错误");
				}
				return v;
			} catch (NumberFormatException e) {
				// 非数字 id 与下游「无匹配行」统一为资源类错误语义
				throw new ResourceException("未查询到更新数据");
			}
		}
		throw new BadRequestException("topic_id 参数格式错误");
	}
}
