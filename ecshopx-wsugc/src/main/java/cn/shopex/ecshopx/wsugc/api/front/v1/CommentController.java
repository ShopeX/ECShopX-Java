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

package cn.shopex.ecshopx.wsugc.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentLikeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentLikeBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentLikeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontCommentListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentCreateService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentDeleteService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentLikeService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentListService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-UGC评论", description = "H5/wxapp 笔记评论的发表、列表、点赞与删除")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true)
@RestController("wsugcFrontV1Comment")
@RequestMapping("/api/v1/h5app")
public class CommentController {

	private final FrontUgcCommentCreateService frontUgcCommentCreateService;
	private final FrontUgcCommentDeleteService frontUgcCommentDeleteService;
	private final FrontUgcCommentLikeService frontUgcCommentLikeService;
	private final FrontUgcCommentListService frontUgcCommentListService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final Environment environment;

	public CommentController(
			FrontUgcCommentCreateService frontUgcCommentCreateService,
			FrontUgcCommentDeleteService frontUgcCommentDeleteService,
			FrontUgcCommentLikeService frontUgcCommentLikeService,
			FrontUgcCommentListService frontUgcCommentListService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			Environment environment) {
		this.frontUgcCommentCreateService = frontUgcCommentCreateService;
		this.frontUgcCommentDeleteService = frontUgcCommentDeleteService;
		this.frontUgcCommentLikeService = frontUgcCommentLikeService;
		this.frontUgcCommentListService = frontUgcCommentListService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.environment = environment;
	}

	@Operation(
			summary = "发表评论",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；"
							+ "方法内再自行校验 Bearer JWT（失败 → 真实 401 固定英文文案；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 请求 **body 覆盖同名 query/form**；"
							+ "非 JSON 请求只用 body（FlexibleBody 已折叠 form）。"
							+ "**user_id/company_id 取自 claims**；≤0 → 嵌入 422「会员id不能为空！」"
							+ "（**local profile 下允许 body user_id 兜底，company_id 固定 1**）。"
							+ "post_id 缺失/非正 → 422「笔记id不能为空！」；content 非字符串/空 → 422「评论内容不能为空！」；"
							+ "**UTF-8 >15000 字节 → 422「评论内容不超过500个汉字！」**；笔记查无 → 422「关联数据不存在」；"
							+ "reply_comment_id 优先于 parent_comment_id，目标查无或跨笔记 → 422「回复的评论不存在」/「父评论不存在」。"
							+ "**成功为标准 ApiResult，data = 评论行 23 键 + message**："
							+ "多个 ID/计数为**十进制字符串**，status 由微信文本安全检测决定"
							+ "（pass→1「发表评论成功」/risky→4「评论违规」/其它→0「评论等待管理员审核」）。"
							+ "**副作用**：INSERT comment；status=1 且非回复时送积分并插入回复消息；"
							+ "写 Redis 评论计数；开启内容检测时调用微信 msg_sec_check。"
							+ "客户端 IP 取 X-Forwarded-For 首段，否则 remoteAddr。",
			operationId = "h5app.wxapp.ugc.comment.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "评论入参（post_id/content/parent_comment_id/reply_comment_id；JSON 下覆盖 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontCommentCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "comment-create",
														summary = "顶层评论",
														value = "{\"post_id\":8001,\"content\":\"写得真好\"}"),
												@ExampleObject(
														name = "comment-reply",
														summary = "回复某条评论",
														value =
																"{\"post_id\":8001,\"content\":\"同意\","
																		+ "\"reply_comment_id\":9000}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**JSON 请求下被 body 同名键覆盖**；必填语义）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "content", required = false,
						description = "评论内容（**JSON 请求下被 body 覆盖**；必填语义，UTF-8 ≤15000 字节）",
						example = "写得真好", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "parent_comment_id", required = false,
						description = "父评论 ID（可选；须属于同一笔记）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "reply_comment_id", required = false,
						description = "回复评论 ID（可选；**优先于 parent_comment_id**）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 24 键（含 message）。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontCommentCreateSuccessEnvelopeDoc.class,
									WsugcFrontCommentCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-pass",
											summary = "内容检测通过（status=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":\"9001\","
															+ "\"post_id\":8001,\"user_id\":\"102\",\"parent_comment_id\":0,"
															+ "\"reply_comment_id\":0,\"reply_user_id\":\"101\","
															+ "\"content\":\"写得真好\",\"likes\":\"0\",\"ip\":\"203.0.113.9\","
															+ "\"province\":null,\"city\":null,\"district\":null,"
															+ "\"p_order\":\"0\",\"status\":1,\"enable\":\"1\",\"disabled\":0,"
															+ "\"company_id\":\"38\",\"created\":1765123200,"
															+ "\"updated\":1765123200,\"ai_verify_time\":null,"
															+ "\"manual_verify_time\":null,\"ai_refuse_reason\":null,"
															+ "\"manual_refuse_reason\":null,\"message\":\"发表评论成功\"}}"),
									@ExampleObject(
											name = "success-review",
											summary = "未开启检测/待审核（status=0，仍是 200 成功）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":\"9002\","
															+ "\"status\":0,\"message\":\"评论等待管理员审核\"}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"笔记id不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content-length",
											summary = "内容超长（嵌入 422）",
											value = "{\"data\":{\"message\":\"评论内容不超过500个汉字！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/wxapp/ugc/comment/create", name = "发表评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> createComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		String ip = clientIp(request);
		Map<String, Object> data = frontUgcCommentCreateService.create(merged, userId, companyId, ip);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	@Operation(
			summary = "评论点赞",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "user_id/company_id 取自 claims（≤0 → 422「会员id不能为空！」；local 下允许 body user_id 兜底）。"
							+ "**post_id 与 comment_id 两键都必须存在且解析为正整数**，否则 422「笔记id不能为空！」/「评论id不能为空！」；"
							+ "评论查无 → 422「关联数据不存在」（**不校验 post_id 与评论是否匹配**）。"
							+ "**切换语义**：无点赞记录 → INSERT 并 action=like；已有未禁用 → 置 disabled=true 并 action=unlike；"
							+ "已有已禁用 → 置 disabled=false 并 action=like。"
							+ "INSERT 影响 0 行 → 422「点赞失败！」；切换回读为空或 UPDATE 影响 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data 恒 2 键 {action, likes}**（likes 为当前有效点赞总数）。"
							+ "**副作用**：写 comment_like；首次点赞插「赞了您的评论」消息（异常吞掉）；"
							+ "增减 Redis 点赞计数；**回写 comment.likes**（影响 0 行仅记日志）。",
			operationId = "h5app.wxapp.ugc.comment.like",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "点赞入参（post_id/comment_id；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontCommentLikeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "comment-like",
															value = "{\"post_id\":8001,\"comment_id\":9001}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**JSON 请求下被 body 覆盖**；必填语义，须为正整数）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "comment_id", required = false,
						description = "评论 ID（**JSON 请求下被 body 覆盖**；必填语义，须为正整数）",
						example = "9001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={action,likes}。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontCommentLikeSuccessEnvelopeDoc.class,
									WsugcFrontCommentLikeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-like",
											summary = "首次点赞",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"action\":\"like\",\"likes\":3}}"),
									@ExampleObject(
											name = "success-unlike",
											summary = "再次调用取消点赞",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"action\":\"unlike\",\"likes\":2}}"),
									@ExampleObject(
											name = "fail-comment-id",
											summary = "comment_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"评论id不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评论查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"关联数据不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/wxapp/ugc/comment/like", name = "评论点赞")
	public ResponseEntity<ApiResult<Map<String, Object>>> likeComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		if (!merged.containsKey("post_id") || parseLongFlexible(merged.get("post_id"), 0L) <= 0L) {
			throw new ResourceException("笔记id不能为空！");
		}
		if (!merged.containsKey("comment_id") || parseLongFlexible(merged.get("comment_id"), 0L) <= 0L) {
			throw new ResourceException("评论id不能为空！");
		}

		long postId = parseLongFlexible(merged.get("post_id"), 0L);
		long commentId = parseLongFlexible(merged.get("comment_id"), 0L);
		Map<String, Object> data = frontUgcCommentLikeService.like(userId, postId, commentId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除评论",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "user_id/company_id 取自 claims（≤0 → 嵌入 422「会员id不能为空！」；"
							+ "**local profile 下允许 body user_id 兜底，company_id 固定 1**）。"
							+ "**comment_id 键必须存在且解析为正整数**，否则 422「评论id不能为空！」。"
							+ "**只能删自己的评论**：按 (user_id, company_id, comment_id, disabled=false) 查，"
							+ "查无或回读为空 → 422「评论不存在或已删除」；UPDATE 影响 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data = 软删后回读的评论行恒 23 键**"
							+ "（与发表评论同构但**无 message 键**，**disabled 恒 1**，updated 为删除时间）。"
							+ "**副作用**：UPDATE comment.disabled=true + updated；减少 Redis 评论计数（软删，不物理删除）。",
			operationId = "h5app.wxapp.ugc.comment.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（comment_id；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontCommentDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "comment-delete",
															value = "{\"comment_id\":9001}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "comment_id", required = false,
						description = "评论 ID（**JSON 请求下被 body 同名键覆盖**；必填语义，须为正整数）",
						example = "9001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 23 键（disabled=1）。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontCommentDeleteSuccessEnvelopeDoc.class,
									WsugcFrontCommentDeleteBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "软删成功（disabled=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":\"9001\","
															+ "\"post_id\":8001,\"user_id\":\"102\",\"parent_comment_id\":0,"
															+ "\"reply_comment_id\":0,\"reply_user_id\":\"101\","
															+ "\"content\":\"写得真好\",\"likes\":\"0\",\"ip\":\"203.0.113.9\","
															+ "\"province\":null,\"city\":null,\"district\":null,"
															+ "\"p_order\":\"0\",\"status\":1,\"enable\":\"1\",\"disabled\":1,"
															+ "\"company_id\":\"38\",\"created\":1765123200,"
															+ "\"updated\":1765209600,\"ai_verify_time\":null,"
															+ "\"manual_verify_time\":null,\"ai_refuse_reason\":null,"
															+ "\"manual_refuse_reason\":null}}"),
									@ExampleObject(
											name = "fail-comment-id",
											summary = "comment_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"评论id不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-owned",
											summary = "非本人评论 / 已删除（嵌入 422）",
											value = "{\"data\":{\"message\":\"评论不存在或已删除\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/wxapp/ugc/comment/delete", name = "删除评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		if (!merged.containsKey("comment_id") || parseLongFlexible(merged.get("comment_id"), 0L) <= 0L) {
			throw new ResourceException("评论id不能为空！");
		}

		long commentId = parseLongFlexible(merged.get("comment_id"), 0L);
		Map<String, Object> data =
				frontUgcCommentDeleteService.deleteByMember(userId, companyId, commentId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评论列表免登",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（**JWT 缺失/非法不报错**，按匿名处理）。无 body。"
							+ "**post_id 必填**（空白或解析 ≤0 → 嵌入 422「笔记id不能为空！」）；"
							+ "parent_comment_id 缺省 0（<0 归 0）；**page_no 缺省 1**（非正/非数字回落）；"
							+ "**page_size 缺省 20，只接受 1..50**（越界/非数字回落 20）。"
							+ "**匿名时 company_id 过滤值为 0**（通常查不到数据）；有有效 JWT user_id 时用其 company_id；"
							+ "**local profile 下固定 company_id=1 且可用 query user_id 计算 like_status**。"
							+ "主查询：post_id + status=1 + enable=1 + disabled=false + company_id + parent_comment_id，"
							+ "p_order 升序、created 倒序分页。"
							+ "**成功为标准 ApiResult，data 恒 3 键 {list,pager,total_count}**（键按字母序）；"
							+ "主行 created 为**相对时间文本**、另有 created_text/status_text/nickname/headimgurl/"
							+ "userInfo（**拼写 nickanme**）/like_status/child（**最多 2 条子回复**）；"
							+ "**子查询只按 parent_comment_id + disabled=false**，不校验 status/enable/company。"
							+ "副作用：无（只读 SELECT + 语言分表 + 会员微信资料）。",
			operationId = "h5app.wxapp.ugc.comment.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = true,
						description = "笔记 ID（**必填**；空白或解析 ≤0 → 嵌入 422「笔记id不能为空！」）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "parent_comment_id", required = false,
						description = "父评论 ID（缺省 0=顶层评论；>0 取该父评论的直接回复；<0 归 0）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_no", required = false,
						description = "页码（缺省 1；非正/非数字回落 1，不报错）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（缺省 20；**只接受 1..50**，越界/非数字回落 20，不报错）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且无有效 JWT 时读取**，用于 like_status；company 固定 1）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={list,pager,total_count}。"
								+ "失败同 200：{data:{message:\"笔记id不能为空！\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontCommentListSuccessEnvelopeDoc.class,
									WsugcFrontCommentListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一条顶层评论 + 一条子回复",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"child\":[{\"comment_id\":9002,\"company_id\":38,"
															+ "\"content\":\"同意\",\"created\":\"5分钟前\","
															+ "\"headimgurl\":\"\",\"like_status\":0,\"likes\":\"1\","
															+ "\"nickname\":\"王五\",\"post_id\":8001,"
															+ "\"reply_user_id\":102,\"user_id\":103}],"
															+ "\"comment_id\":9001,\"company_id\":38,\"content\":\"写得真好\","
															+ "\"created\":\"昨天10:20\",\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"headimgurl\":\"\",\"like_status\":1,\"likes\":\"3\","
															+ "\"nickname\":\"张三\",\"post_id\":8001,\"reply_user_id\":101,"
															+ "\"status\":1,\"status_text\":\"审核通过\","
															+ "\"userInfo\":{\"nickanme\":\"张三\",\"headimgurl\":\"\"},"
															+ "\"user_id\":102}],\"pager\":{\"count\":1,\"page_no\":1,"
															+ "\"page_size\":20},\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "匿名（company 过滤 0）或无命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"pager\":{\"count\":0,\"page_no\":1,\"page_size\":20},"
															+ "\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"笔记id不能为空！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/ugc/comment/list", name = "评论列表免登")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCommentList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "post_id", required = false) String postId,
			@RequestParam(value = "parent_comment_id", required = false, defaultValue = "0") String parentCommentId,
			@RequestParam(value = "page_no", required = false) String pageNoParam,
			@RequestParam(value = "page_size", required = false) String pageSizeParam) {
		long parsedPostId = parseLongFlexible(postId, 0L);
		if (!StringUtils.hasText(postId) || parsedPostId <= 0L) {
			throw new ResourceException("笔记id不能为空！");
		}

		long parentCid = parseLongFlexible(parentCommentId, 0L);
		if (parentCid < 0L) {
			parentCid = 0L;
		}

		int pageNo = 1;
		if (StringUtils.hasText(pageNoParam)) {
			try {
				int v = Integer.parseInt(pageNoParam.trim());
				if (v > 0) {
					pageNo = v;
				}
			} catch (NumberFormatException ignored) {
			}
		}

		int pageSize = 20;
		if (StringUtils.hasText(pageSizeParam)) {
			try {
				int v = Integer.parseInt(pageSizeParam.trim());
				if (v > 0 && v <= 50) {
					pageSize = v;
				}
			} catch (NumberFormatException ignored) {
			}
		}

		long userIdForLike = 0L;
		long companyIdForFilter = 0L;

		Optional<Map<String, Object>> jwtOpt = h5BearerJwtClaimsService.verifyAndExtractClaims(request);
		boolean jwtHasRealUser = false;
		if (jwtOpt.isPresent()) {
			Map<String, Object> claims = jwtOpt.get();
			Object claimUid = claims.get("user_id");
			if (authUserIdTruthy(claimUid)) {
				jwtHasRealUser = true;
				userIdForLike = parseLongFlexible(claimUid, 0L);
				companyIdForFilter = parseLongFlexible(claims.get("company_id"), 0L);
			}
		}

		if (!jwtHasRealUser) {
			boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
			if (local) {
				companyIdForFilter = 1L;
				String uidQ = request.getParameter("user_id");
				if (StringUtils.hasText(uidQ)) {
					userIdForLike = parseLongFlexible(uidQ, 0L);
				}
			}
		}

		Map<String, Object> data =
				frontUgcCommentListService.buildList(
						parsedPostId, parentCid, pageNo, pageSize, userIdForLike, companyIdForFilter, "zh-CN");
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
