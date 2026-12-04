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
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentVerifyBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcCommentVerifyBizFailEnvelopeDoc;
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

	@Operation(
			summary = "审核评论",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；**方法内 JWT 缺失不抛 401**（operatorJwt 取空 Map），"
					+ "company_id 缺失/非数字/≤0 → **422「无相关企业信息！」**。**无 @Activated**。@FlexibleBody(required=false) Map：JSON CT 时 quer"
					+ "y 非空白先入、body 覆盖；form 时 comment_id/comment_id[] 原始非空串去重覆盖；JSON body 非法 → 真实 400。"
					+ "status 必填非 0 整数（缺席/null/0 → 422「status参数不能为空」；小数/Boolean/非整数串 → 422「status参数格式无效」）。comment_id 必填（null/空集合"
					+ " → 422「comment_id参数不能为空」；元素 null/Boolean/空白 → 422「comment_id 格式无效」；非整数串保留参与 IN 并回显）。refuse_reason 可 null（落库空串）。"
					+ "副作用：UPDATE comment（company_id 限定，**不校验影响行数**）+ **status=4 逐条给本租户评论作者发站内拒绝消息**（system/refuseComment，标题「您的评论包含违规内容,他人将不可见」，失败忽"
					+ "略）。operator_id 缺省 0（local profile 可用 body.user_id 兜底）；发件昵称=JWT username 缺省「系统管理员」。"
					+ "成功 data 恒 5 键（comment_id 规范化数组/status/refuse_reason 原值/manual_refuse_reason/message=审核成功）。POST 触发类级 @ShopLog。",
			operationId = "ugc.comment.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "status 非 0 整数 + comment_id 标量/数组；refuse_reason 可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcCommentVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "comment-verify-body",
															summary = "人工拒绝两条评论",
															value = "{\"status\":4,\"comment_id\":[101,102],\"refuse_reason\":\"包含违规内容\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键（message=审核成功）。参数失败：data.status_code=422（无相关企业信息！/ status・comment_id 系文案）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcCommentVerifySuccessEnvelopeDoc.class,
													WsugcCommentVerifyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "拒绝成功（站内消息已发）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":[101,102],\"status\":4,\"refu"
													+ "se_reason\":\"包含违规内容\",\"manual_refuse_reason\":\"包含违规内容\",\"message\":\"审核成功\"}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"status参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "无相关企业信息！（嵌入 422）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":422}}")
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺失走 422「无相关企业信息！」非 401。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（站内消息异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/verify", name = "审核评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> verifyComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "评论列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 取 JWT 缺省 1；语言=country_code 缺省 zh-CN）。"
					+ "过滤：status 整数（**非数字忽略不加条件**）、post_id/post_id[]（可解析 long 去重 IN，非法 token 丢弃）、**mobile 优先于 nickname**、c"
					+ "ontent（语言表命中 → comment_id IN 否则 LIKE 转义）。sort=\"field asc|desc\"（白名单 12 字段，大小写不敏感；非法 → 422「sort"
					+ " 参数格式无效」；无追加次序）；缺省 p_order asc + created desc。"
					+ "data 恒 3 键 list/pager/total_count（**空结果仍返回结构非 []**；pager={count,page_no,page_size}）。行键 ksort：全量 23 行键 + cre"
					+ "ated 相对时间覆盖 + created_text/nickname/headimgurl/status_text/userInfo（同评论详情，含 nickanme 拼写原样）+ content_lang/re"
					+ "ply_nickname 条件键。只读；GET 不触发类级 @ShopLog。@Activated(ugc.comment.list) 失败 → HTTP 200 + data.statu"
					+ "s_code=500 + data.code（400500/400002/42014）。",
			operationId = "ugc.comment.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 30）", example = "30", schema = @Schema(type = "integer", defaultValue = "30")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态过滤（整数；非数字忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "post_id", in = ParameterIn.QUERY,
						description = "帖子 id 过滤（可重复或 post_id[]；可解析 long 去重 IN）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "nickname", in = ParameterIn.QUERY,
						description = "昵称过滤（解析 user_id IN；mobile 提供时被忽略）", example = "用户A", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（优先于 nickname）", example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "content", in = ParameterIn.QUERY,
						description = "内容过滤（语言表命中走 comment_id IN；否则 LIKE）", example = "好物", schema = @Schema(type = "string")),
				@Parameter(name = "sort", in = ParameterIn.QUERY,
						description = "排序（field asc|desc；白名单 12 字段；非法 → 422）", example = "created desc", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list,pager,total_count}（空结果仍返回结构）。参数失败：data.status_code=422（sort 参数格式无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcCommentListSuccessEnvelopeDoc.class,
													WsugcCommentListBizFailEnvelopeDoc.class,
													WsugcCommentListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行 28 键；userInfo 无会员行 4 键形态）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [{\"ai_refuse_reason\": null,"
													+ " \"ai_verify_time\": null, \"city\": null, \"comment_id\": 101, \"company_id\": 1, \"con"
													+ "tent\": \"好物推荐\", \"created\": \"刚刚\", \"created_text\": \"2026-01-01 00:00:00\", \"disa"
													+ "bled\": null, \"district\": null, \"enable\": null, \"headimgurl\": \"\", \"ip\": null, "
													+ "\"likes\": \"0\", \"manual_refuse_reason\": null, \"manual_verify_time\": null, \"nickna"
													+ "me\": \"用户A\", \"p_order\": null, \"parent_comment_id\": null, \"post_id\": 10, \"provin"
													+ "ce\": null, \"reply_comment_id\": null, \"reply_user_id\": null, \"status\": 1, \"status"
													+ "_text\": \"审核通过\", \"updated\": null, \"user_id\": 1001, \"userInfo\": {\"nickanme\": \""
													+ "用户A\", \"headimgurl\": \"\", \"requestFields\": [], \"datapassRequestFields\": []}}], \""
													+ "pager\": {\"count\": 1, \"page_no\": 1, \"page_size\": 30}, \"total_count\": 1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（仍返回 list=[]/pager/total_count=0）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [], \"pager\": {\"count\": 0,"
													+ " \"page_no\": 1, \"page_size\": 30}, \"total_count\": 0}}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 参数格式无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"sort 参数格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.comment.list】\",\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "ugc.comment.list")
	@GetMapping(value = "/list", name = "评论列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCommentList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "nickname", required = false) String nickname,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "content", required = false) String content,
			@Parameter(hidden = true) @RequestParam(value = "sort", required = false) String sort) {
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

	@Operation(
			summary = "评论详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 取 JWT 缺省 1；语言=country_code 缺省 zh-CN）。query comment_id：**缺失/空白/非整数"
					+ "/查无本租户行 → data.comment_info=null 不报错**。"
					+ "命中 → comment_info 键 ksort：基础 9 键（content null→空串、likes null→字符串0）+ **created 被覆盖为相对时间文本**（刚刚/N分钟前/HH:mm/昨天・前天"
					+ "HH:mm/N天前/MM-dd/yyyy-MM-dd；≤0 空串）+ created_text/nickname/headimgurl/status_text + **userInfo**（members 29 键 + info"
					+ " 18 键覆盖 + 两占位空数组 + **nickanme（拼写原样）**/headimgurl；无会员行 → 4 键；mobile/username DB 加密值原样）+ content_lang/reply_nick"
					+ "name 条件键（语言译文/reply_user_id>0）。只读；GET 不触发类级 @ShopLog。@Activated(ugc.comment.detail) 失败 → HTTP 200 +"
					+ " data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "ugc.comment.detail",
			parameters = {
				@Parameter(name = "comment_id", in = ParameterIn.QUERY,
						description = "评论 id（缺失/空白/非整数/查无 → comment_info=null 不报错）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={comment_info}（命中 → 键排序详情行；未命中 → null）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcCommentDetailSuccessEnvelopeDoc.class,
													WsugcCommentDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（userInfo 为无会员行 4 键形态；条件键本例无）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"comment_info\": {\"comment_id\": 101,"
													+ " \"company_id\": 1, \"content\": \"好物推荐\", \"created\": \"刚刚\", \"created_text\": \"2026"
													+ "-01-01 00:00:00\", \"headimgurl\": \"\", \"likes\": \"0\", \"nickname\": \"用户A\", \"post"
													+ "_id\": 10, \"reply_user_id\": null, \"status\": 1, \"status_text\": \"审核通过\", \"user_id"
													+ "\": 1001, \"userInfo\": {\"nickanme\": \"用户A\", \"headimgurl\": \"\", \"requestFields\":"
													+ " [], \"datapassRequestFields\": []}}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缺失/查无（comment_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_info\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.comment.detail】\",\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "ugc.comment.detail")
	@GetMapping(value = "/detail", name = "评论详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCommentDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "comment_id", required = false) String commentId) {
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
