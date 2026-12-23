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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostDetailEmbedService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostFavoriteService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostListService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostLikeService;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostFavoriteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostFavoriteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostFavoriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostLikeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostLikeBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostLikeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontParamTypeMismatch400EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostShareBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostShareBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontPostShareSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostCreateService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostDeleteService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostShareService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-UGC笔记", description = "H5/wxapp 笔记发布、编辑、删除、列表、详情与互动")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@RestController("wsugcFrontV1Post")
@RequestMapping("/api/v1/h5app")
public class PostController {

	private static final String[] CREATE_POST_WHITELIST = {
		"post_id", "topic_id", "title", "content", "cover", "images", "image_tag", "image_path",
		"topics", "video", "video_ratio", "video_place", "video_thumb", "is_draft", "is_top",
		"p_order", "badges", "user_id", "goods"
	};

	private final FrontUgcPostFavoriteService frontUgcPostFavoriteService;
	private final FrontUgcPostLikeService frontUgcPostLikeService;
	private final FrontUgcPostShareService frontUgcPostShareService;
	private final FrontUgcPostDetailEmbedService frontUgcPostDetailEmbedService;
	private final FrontUgcPostListService frontUgcPostListService;
	private final FrontUgcPostDeleteService frontUgcPostDeleteService;
	private final FrontUgcPostCreateService frontUgcPostCreateService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final MemberAccountService memberAccountService;
	private final ObjectMapper objectMapper;
	private final Environment environment;

	public PostController(
			FrontUgcPostFavoriteService frontUgcPostFavoriteService,
			FrontUgcPostLikeService frontUgcPostLikeService,
			FrontUgcPostShareService frontUgcPostShareService,
			FrontUgcPostDetailEmbedService frontUgcPostDetailEmbedService,
			FrontUgcPostListService frontUgcPostListService,
			FrontUgcPostDeleteService frontUgcPostDeleteService,
			FrontUgcPostCreateService frontUgcPostCreateService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			MemberAccountService memberAccountService,
			ObjectMapper objectMapper,
			Environment environment) {
		this.frontUgcPostFavoriteService = frontUgcPostFavoriteService;
		this.frontUgcPostLikeService = frontUgcPostLikeService;
		this.frontUgcPostShareService = frontUgcPostShareService;
		this.frontUgcPostDetailEmbedService = frontUgcPostDetailEmbedService;
		this.frontUgcPostListService = frontUgcPostListService;
		this.frontUgcPostDeleteService = frontUgcPostDeleteService;
		this.frontUgcPostCreateService = frontUgcPostCreateService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.memberAccountService = memberAccountService;
		this.objectMapper = objectMapper;
		this.environment = environment;
	}

	@FrontAuth
	@Operation(
			summary = "发布笔记",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则**：JSON 与非 JSON 都是 **body 覆盖同名 query/form**；"
							+ "**只保留白名单 19 键**，images/image_path/topics/badges/goods 规整为字符串数组、image_tag 单独规整。"
							+ "**会员 ID 恒取 claims**（≤0 → 嵌入 422「只有会员才可以发布笔记」，**无 local 兜底**）；"
							+ "company_id 取 claims，≤0 归 1。"
							+ "**post_id 给出且可解析 → 编辑**（查无 → 422「笔记不存在」；非本人 → 422「非法操作：不能编辑别人的笔记」）；否则新建。"
							+ "**is_draft 解析为 1 才视作草稿**：跳过封面/图片校验且 status 强制 0；"
							+ "否则 cover/images/image_path 必填非空（各自 422 文案）。"
							+ "**is_top 恒写 0**（入参不生效）；p_order 解析失败 → 0。"
							+ "标题/正文送微信文本安全检测，图片走异步送审并回写 trace；"
							+ "**聚合 status**：三者皆 1 → 1；任一 4 → 4；否则 0（草稿强制 0）。"
							+ "**成功为标准 ApiResult，data = 笔记行 42 键 + message = 43 键**（键按字母序；"
							+ "**share_nums/ai_verify_time/manual_verify_time 的 0/null 归一为 null**）；"
							+ "message 四态：草稿已保存 / 发布成功 / 笔记内容违规… / 笔记已提交，人工审核中。"
							+ "**副作用**：INSERT/UPDATE post、trace 回写、topics 关联重建、"
							+ "新建非草稿且 status=1 时送积分（异常吞掉）、调用微信内容安全接口。",
			operationId = "h5app.wxapp.ugc.post.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "发布/编辑入参（白名单 19 键；post_id 决定新建或编辑）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontPostCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "post-create",
														summary = "新建已发布笔记",
														value =
																"{\"title\":\"示例笔记\",\"content\":\"正文内容\","
																		+ "\"cover\":\"https://cdn.example.com/cover.jpg\","
																		+ "\"images\":[\"https://cdn.example.com/1.jpg\"],"
																		+ "\"image_path\":[\"/1.jpg\"],\"topics\":[\"3\"]}"),
												@ExampleObject(
														name = "post-draft",
														summary = "存草稿（免封面/图片校验）",
														value = "{\"title\":\"未完成的笔记\",\"is_draft\":1}"),
												@ExampleObject(
														name = "post-edit",
														summary = "编辑本人笔记",
														value = "{\"post_id\":8001,\"title\":\"改标题\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**被 body 同名键覆盖**；给出即编辑本人笔记）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_draft", required = false,
						description = "是否草稿（**被 body 覆盖**；解析为 1 才免封面/图片校验）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "title", required = false,
						description = "标题（**被 body 覆盖**）", example = "示例笔记", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "cover", required = false,
						description = "封面图（**被 body 覆盖**；非草稿必填）",
						example = "https://cdn.example.com/cover.jpg", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 43 键（含 message）。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontPostCreateSuccessEnvelopeDoc.class,
									WsugcFrontPostCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-published",
											summary = "发布成功（节选关键字段，实际 43 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":8001,"
															+ "\"user_id\":102,\"title\":\"示例笔记\",\"status\":1,"
															+ "\"is_draft\":0,\"is_top\":0,\"share_nums\":null,"
															+ "\"ai_verify_time\":null,\"manual_verify_time\":null,"
															+ "\"message\":\"发布成功\"}}"),
									@ExampleObject(
											name = "success-draft",
											summary = "草稿（status 强制 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":8010,"
															+ "\"is_draft\":1,\"status\":0,\"message\":\"草稿已保存\"}}"),
									@ExampleObject(
											name = "fail-cover",
											summary = "非草稿缺封面（嵌入 422）",
											value = "{\"data\":{\"message\":\"封面图不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-owner",
											summary = "编辑他人笔记（嵌入 422）",
											value = "{\"data\":{\"message\":\"非法操作：不能编辑别人的笔记\",\"status_code\":422}}")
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
	@PostMapping(value = "/wxapp/ugc/post/create", name = "发布笔记")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeCreatePostInput(request, body);
		normalizeCreatePostArrayKeys(merged, objectMapper);

		LinkedHashMap<String, Object> whitelistMap = new LinkedHashMap<>();
		for (String k : CREATE_POST_WHITELIST) {
			if (merged.containsKey(k)) {
				whitelistMap.put(k, merged.get(k));
			}
		}

		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}
		if (companyId <= 0L) {
			companyId = 1L;
		}
		if (userId <= 0L) {
			throw new ResourceException("只有会员才可以发布笔记");
		}

		int isDraft = 0;
		if (whitelistMap.containsKey("is_draft")) {
			Integer id = parseIntLoose(whitelistMap.get("is_draft"));
			if (id != null && id == 1) {
				isDraft = 1;
			}
		}
		if (isDraft != 1) {
			Object cover = whitelistMap.get("cover");
			if (cover == null || !StringUtils.hasText(cover.toString().trim())) {
				throw new ResourceException("封面图不能为空");
			}
			if (!whitelistMap.containsKey("images")) {
				throw new ResourceException("images参数不能为空");
			}
			Object imgs = whitelistMap.get("images");
			if (!(imgs instanceof List<?> list) || list.isEmpty()) {
				throw new ResourceException("images参数不能为空");
			}
			if (!whitelistMap.containsKey("image_path")) {
				throw new ResourceException("image_path参数不能为空");
			}
			Object paths = whitelistMap.get("image_path");
			if (!(paths instanceof List<?> plist) || plist.isEmpty()) {
				throw new ResourceException("image_path参数不能为空");
			}
		}

		String mobileForPost = resolveMemberMobileForUgcPost(claims, userId, companyId);
		String clientIp = request.getRemoteAddr();

		Map<String, Object> data = frontUgcPostCreateService.createOrUpdateByMember(
				whitelistMap, userId, mobileForPost, companyId, clientIp);
		Map<String, Object> sorted = new LinkedHashMap<>(new TreeMap<>(data));
		return ResponseEntity.ok(ApiResult.ok(sorted));
	}

	@Operation(
			summary = "删除笔记",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则**：JSON 与非 JSON 都是 body 覆盖同名 query/form；"
							+ "**非 JSON 时额外把表单重复/索引写法的 post_id 去重收集**（多个 → 数组，单个 → 标量）。"
							+ "会员 ID 取 claims（local 下允许 body user_id 兜底，company 固定 1）；"
							+ "仍 ≤0 → UnauthorizedException「未登录不可以删除笔记」→ **真实 401 固定英文文案**。"
							+ "**post_id 必填，支持标量或数组（数组即批量）**；null/空串/空数组/非正/非数字 → "
							+ "嵌入 422「post_id参数不能为空」。"
							+ "**归属校验只针对查得到的行**：任一属于他人 → 422「此笔记{id}不属于您，不能删除」；"
							+ "**查不到的 ID 被忽略**。"
							+ "**成功为标准 ApiResult，data 恒 2 键 {post_id, message:\"删除成功\"}**："
							+ "**标量请求回显数值、批量请求回显数组**。"
							+ "**副作用**：软删 UPDATE post SET disabled=1 WHERE post_id IN(...)，**不校验影响行数**。",
			operationId = "h5app.wxapp.ugc.post.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（post_id 标量或数组；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontPostDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "post-delete-single",
														value = "{\"post_id\":8001}"),
												@ExampleObject(
														name = "post-delete-batch",
														summary = "批量删除",
														value = "{\"post_id\":[8001,8002]}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**被 body 覆盖**；必填语义；表单可用重复/索引写法传多个）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={post_id,message}。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontPostDeleteSuccessEnvelopeDoc.class,
									WsugcFrontPostDeleteBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-single",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"post_id\":8001,\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "success-batch",
											summary = "批量：post_id 回显数组",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"post_id\":[8001,8002],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"post_id参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-owner",
											summary = "含他人笔记（嵌入 422，文案拼接 ID）",
											value =
													"{\"data\":{\"message\":\"此笔记8002不属于您，不能删除\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法，或**无有效会员**（「未登录不可以删除笔记」被固定英文覆盖）→ "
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
	@SuppressWarnings("unused")
	@PostMapping(value = "/wxapp/ugc/post/delete", name = "删除笔记")
	public ResponseEntity<ApiResult<Map<String, Object>>> deletePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeDeletePostInput(request, body);

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		if (userId <= 0L && environment.acceptsProfiles(Profiles.of("local")) && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (companyId <= 0L) {
			companyId = 1L;
		}

		if (userId <= 0L) {
			throw new UnauthorizedException("未登录不可以删除笔记");
		}

		Object rawPostId = merged.get("post_id");
		Map<String, Object> data = frontUgcPostDeleteService.deleteByMember(userId, rawPostId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "分享笔记",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "会员 ID 取 claims（≤0 → 嵌入 422「只有会员才可以分享笔记」；local 下可 body user_id 兜底）；"
							+ "company_id 取 claims，≤0 归 1。"
							+ "**post_id 键必须存在且解析为正整数**，否则 422「post_id参数不能为空」。"
							+ "**非切换语义**：每次调用 share_nums +1（**不去重、不可取消**）；"
							+ "笔记查无时按 0 起算，但随后 UPDATE 影响 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data 恒 5 键 {post_id,user_id,company_id,share_nums,message}**；"
							+ "**post_id 原样回显入参值**（字符串入参即字符串），message 恒「分享成功」。"
							+ "**副作用**：UPDATE post.share_nums；写 Redis Hash ugc_share 的 {post_id}::{user_id}=1；送积分（异常吞掉）。",
			operationId = "h5app.wxapp.ugc.post.share",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "分享入参（post_id；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontPostShareBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-share",
															value = "{\"post_id\":8001}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**JSON 请求下被 body 覆盖**；必填语义，须为正整数；原样回显）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 5 键。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontPostShareSuccessEnvelopeDoc.class,
									WsugcFrontPostShareBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":8001,"
															+ "\"user_id\":102,\"company_id\":38,\"share_nums\":4,"
															+ "\"message\":\"分享成功\"}}"),
									@ExampleObject(
											name = "success-string-echo",
											summary = "字符串入参：post_id 原样回显字符串",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":\"8001\","
															+ "\"user_id\":102,\"company_id\":38,\"share_nums\":5,"
															+ "\"message\":\"分享成功\"}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"post_id参数不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "笔记不存在导致 UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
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
	@PostMapping(value = "/wxapp/ugc/post/share", name = "分享笔记")
	public ResponseEntity<ApiResult<Map<String, Object>>> sharePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		if (userId <= 0L && environment.acceptsProfiles(Profiles.of("local")) && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (userId <= 0L) {
			throw new ResourceException("只有会员才可以分享笔记");
		}
		if (companyId <= 0L) {
			companyId = 1L;
		}

		if (!merged.containsKey("post_id") || parseLongFlexible(merged.get("post_id"), 0L) <= 0L) {
			throw new ResourceException("post_id参数不能为空");
		}
		long postId = parseLongFlexible(merged.get("post_id"), 0L);

		int shareNums = frontUgcPostShareService.share(userId, postId, companyId);

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("post_id", merged.containsKey("post_id") ? merged.get("post_id") : postId);
		data.put("user_id", userId);
		data.put("company_id", companyId);
		data.put("share_nums", shareNums);
		data.put("message", "分享成功");
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "笔记点赞",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "**user_id 与 company_id 都取自 claims**（任一 ≤0 → 嵌入 422「会员id不能为空！」；"
							+ "local 下允许 body user_id 兜底且 company 固定 1）—— **与收藏端点不同，这里 company 也参与校验**。"
							+ "**post_id 键必须存在且解析为正整数**，否则 422「笔记id不能为空！」；笔记查无 → 422「关联数据不存在」。"
							+ "**切换语义**：无记录 → INSERT 并 action=like；已赞 → disabled=true 并 unlike；"
							+ "曾取消 → disabled=false 并 like；INSERT 影响 0 行 → 422「点赞失败！」；"
							+ "切换回读为空或 UPDATE 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data 恒 2 键 {action, likes}**（likes 为该笔记有效点赞总数）。"
							+ "**副作用**：写 post_like；首次点赞送积分并插「赞了您的笔记」消息（均异常吞掉）；"
							+ "增减 Redis 点赞计数；**回写 post.likes**（影响 0 行仅记日志）。",
			operationId = "h5app.wxapp.ugc.post.like",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "点赞入参（post_id；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontPostLikeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-like",
															value = "{\"post_id\":8001}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**JSON 请求下被 body 覆盖**；必填语义，须为正整数）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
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
									WsugcFrontPostLikeSuccessEnvelopeDoc.class,
									WsugcFrontPostLikeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-like",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"like\",\"likes\":5}}"),
									@ExampleObject(
											name = "success-unlike",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"unlike\",\"likes\":4}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"笔记id不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "笔记查无（嵌入 422）",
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
	@PostMapping(value = "/wxapp/ugc/post/like", name = "笔记点赞")
	public ResponseEntity<ApiResult<Map<String, Object>>> likePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long userId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		if (userId <= 0L && environment.acceptsProfiles(Profiles.of("local")) && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
			companyId = 1L;
		}

		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		if (!merged.containsKey("post_id") || parseLongFlexible(merged.get("post_id"), 0L) <= 0L) {
			throw new ResourceException("笔记id不能为空！");
		}
		long postId = parseLongFlexible(merged.get("post_id"), 0L);

		Map<String, Object> data = frontUgcPostLikeService.like(userId, postId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "笔记详情免登",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "但 **company 上下文必需**：H5_COMPANY_ID 属性须为正整数（Integer/Long），否则 **真实 401**。"
							+ "**JWT 可选**：有有效 user_id 时作为访客 ID 计算互动状态，无则按匿名（各状态 0）。"
							+ "**post_id 解析**：缺省 → 查 post_id IS NULL；空串 → 查 0；数字 → 精确；"
							+ "**非数字 → 原样参与 SQL 比较**（通常查无）。查无 → post_info=null。"
							+ "**成功为标准 ApiResult，data 恒 1 键 post_info，三形态**：null；"
							+ "命中但 post_id 无有效值 → **原始 42 键**；否则详情形态："
							+ "语言覆盖、**移除非 null 的 mobile/ip**、topics/badges 展开对象数组并保留 *_origin、"
							+ "goods 展开商品详情数组、追加 user_id_auth/userInfo/created_text/status_text/"
							+ "like_status/favorite_status/follow_status/favorite_nums；"
							+ "**ai_verify_time/manual_verify_time 转字符串（0 → \"0\"）**；"
							+ "**空的 ai_refuse_reason/manual_refuse_reason 及其 _lang 被移除**。"
							+ "副作用：无（只读 SELECT/Redis + 会员资料）。",
			operationId = "h5app.wxapp.ugc.post.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（缺省 → 查 post_id IS NULL；空串 → 查 0；非数字原样 SQL 比较；查无 → null）",
						example = "8001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult，data.post_info 为详情对象 / 原始行 / null。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontPostDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情形态（节选关键字段）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_info\":{"
															+ "\"post_id\":8001,\"user_id\":102,\"title\":\"示例笔记\","
															+ "\"status\":1,\"status_text\":\"审核通过\","
															+ "\"created\":1765123200,\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"topics\":[{\"topic_id\":3,\"topic_name\":\"穿搭\","
															+ "\"status\":1,\"created\":1764892800}],\"topics_origin\":\"3\","
															+ "\"userInfo\":{\"nickname\":\"张三\",\"user_id\":102},"
															+ "\"user_id_auth\":102,\"like_status\":0,\"favorite_status\":0,"
															+ "\"follow_status\":0,\"favorite_nums\":2,"
															+ "\"ai_verify_time\":\"0\",\"manual_verify_time\":\"0\"}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "查无（post_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"post_info\":null}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：**company 上下文缺失或非正整数** → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**与会员登录无关**（匿名可访问）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@GetMapping(value = "/wxapp/ugc/post/detail", name = "笔记详情免登")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPostDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "post_id", required = false) String postId) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (cidAttr instanceof Integer i && i > 0) {
			companyId = i.longValue();
		} else if (cidAttr instanceof Long l && l > 0L) {
			companyId = l;
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		long visitorUserId = 0L;
		Optional<Map<String, Object>> claimsOpt = h5BearerJwtClaimsService.verifyAndExtractClaims(request);
		if (claimsOpt.isPresent()) {
			Map<String, Object> claims = claimsOpt.get();
			Object claimUid = claims.get("user_id");
			if (claimUid != null && authUserIdTruthy(claimUid)) {
				visitorUserId = parseLongFlexible(claimUid, 0L);
			}
		}

		final String langTag = "zh-CN";
		Map<String, Object> postInfo =
				frontUgcPostDetailEmbedService.buildPostInfoForH5Detail(companyId, postId, visitorUserId, langTag);

		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("post_info", postInfo);
		Map<String, Object> data = new LinkedHashMap<>(new TreeMap<>(body));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "笔记列表免登",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "**company 属性须为正整数 Integer/Long**，否则真实 401。JWT 可选（有则计算互动状态）。无 body。"
							+ "**page 缺省 1、pageSize 缺省 30（int 绑定，非数字 → 真实 400 标准 ApiResult「参数类型错误」）**；"
							+ "topics 为 List<Long> 绑定（非数字同样真实 400）。"
							+ "**sort 只接受 \"likes desc\" / \"created desc\"**，其它非空值 → 嵌入 422「排序不合法」；"
							+ "排序恒以 p_order 升序开头、mobile 升序结尾。"
							+ "**content 关键词**：标题/正文 LIKE 或命中同名话题的笔记（%/_/\\\\ 已转义）。"
							+ "**source 非数字 → 原样 SQL 比较**；user_id 非数字 → 0。"
							+ "**user_id>0 时按作者过滤**；**且 searchType=like|favorite 时改为按其点赞/收藏的笔记过滤（不限作者）**，"
							+ "此时 topics 过滤不生效。"
							+ "**is_draft 仅在访客即作者本人时生效**，否则强制 status=1 + enabled=1 + is_draft=0；"
							+ "无 user_id 时同样只取已发布上架笔记。"
							+ "**成功为标准 ApiResult，data 双形态**：本页无记录 → **空数组 []**；否则 {list,total_count}。"
							+ "**行只 select 13 列**（其余列为 null），列表不展开 topics/goods（badges 仍展开），"
							+ "**空 userInfo 转 []**。"
							+ "副作用：无（只读 SELECT/Redis + 会员资料）。",
			operationId = "h5app.wxapp.ugc.post.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**int 绑定**，缺省 1；非数字 → 真实 400）",
						example = "1", schema = @Schema(type = "integer", format = "int32", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**int 绑定**，缺省 30；非数字 → 真实 400）",
						example = "30", schema = @Schema(type = "integer", format = "int32", defaultValue = "30")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "source", required = false,
						description = "来源过滤（数字精确匹配；**非数字原样 SQL 比较**）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "content", required = false,
						description = "关键词（标题/正文 LIKE 或同名话题命中；已转义 %/_/\\\\）",
						example = "穿搭", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topics", required = false,
						description = "话题 ID 列表（**List<Long> 绑定**，可重复传；非数字 → 真实 400；"
								+ "**searchType 覆盖作者时不生效**）",
						example = "3", array = @io.swagger.v3.oas.annotations.media.ArraySchema(
								schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "作者/主页会员 ID（非数字 → 0；>0 时按作者过滤，配合 searchType 可改为点赞/收藏列表）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_draft", required = false,
						description = "草稿过滤（**仅访客即作者本人时生效**；非数字忽略）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "searchType", required = false,
						description = "搜索类型（**like|favorite 且 user_id>0 时**按其点赞/收藏的笔记过滤，不限作者）",
						example = "favorite", schema = @Schema(type = "string", allowableValues = {"like", "favorite"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sort", required = false,
						description = "排序（**只接受 likes desc / created desc**；其它非空值 → 嵌入 422「排序不合法」）",
						example = "created desc",
						schema = @Schema(type = "string", allowableValues = {"likes desc", "created desc"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={list,total_count} 或空数组 []。"
								+ "失败同 200：{data:{message:\"排序不合法\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontPostListSuccessEnvelopeDoc.class,
									WsugcFrontPostListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（未 select 的列为 null，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"post_id\":8001,\"user_id\":102,\"title\":\"示例笔记\","
															+ "\"cover\":\"https://cdn.example.com/cover.jpg\",\"status\":1,"
															+ "\"status_text\":\"审核通过\",\"created\":1765123200,"
															+ "\"created_text\":\"2026-12-07 20:00:00\",\"likes\":5,"
															+ "\"content\":null,\"images\":null,\"userInfo\":[],"
															+ "\"user_id_auth\":0,\"like_status\":0,\"favorite_status\":0,"
															+ "\"follow_status\":0,\"favorite_nums\":2}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本页无记录（**data 为空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"排序不合法\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：page/pageSize/topics 为数值绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: {参数名}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontParamTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 属性缺失或非正整数 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@GetMapping(value = "/wxapp/ugc/post/list", name = "笔记列表免登")
	public ResponseEntity<ApiResult<Object>> getPostList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "30") int pageSize,
			@RequestParam(value = "source", required = false) String source,
			@RequestParam(value = "content", required = false) String content,
			@RequestParam(value = "user_id", required = false) String profileUserIdRaw,
			@RequestParam(value = "is_draft", required = false) String isDraftRaw,
			@RequestParam(value = "searchType", required = false) String searchType,
			@RequestParam(value = "sort", required = false) String sort) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (cidAttr instanceof Integer i && i > 0) {
			companyId = i.longValue();
		} else if (cidAttr instanceof Long l && l > 0L) {
			companyId = l;
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		long visitorUserId = 0L;
		Optional<Map<String, Object>> claimsOpt = h5BearerJwtClaimsService.verifyAndExtractClaims(request);
		if (claimsOpt.isPresent()) {
			Map<String, Object> claims = claimsOpt.get();
			Object claimUid = claims.get("user_id");
			if (claimUid != null && authUserIdTruthy(claimUid)) {
				visitorUserId = parseLongFlexible(claimUid, 0L);
			}
		}

		final String langTag = "zh-CN";
		List<Long> topicIds = collectTopicIdsFlexible(request);
		Optional<Map<String, Object>> bodyOpt =
				frontUgcPostListService.buildH5List(
						companyId,
						visitorUserId,
						langTag,
						page,
						pageSize,
						source,
						content,
						topicIds,
						profileUserIdRaw,
						isDraftRaw,
						searchType,
						sort);
		if (bodyOpt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(
				ApiResult.ok(new LinkedHashMap<>(new TreeMap<>(bodyOpt.get()))));
	}

	@Operation(
			summary = "笔记收藏",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**；**JWT 可选但缺失即失败**："
							+ "有 claims 且 disabled → 真实 403；无有效 user_id（local 下可 body user_id 兜底）→ "
							+ "嵌入 422「会员id不能为空！」（**不是 401**）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "**post_id 键必须存在且解析为正整数**，否则 422「笔记id不能为空！」；笔记查无 → 422「关联数据不存在」。"
							+ "**切换语义**：无记录 → INSERT 并 action=favorite；已收藏 → disabled=true 并 unfavorite；"
							+ "曾取消 → disabled=false 并 favorite；INSERT 未成功 → 422「收藏失败！」；"
							+ "切换回读为空或 UPDATE 影响 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data 恒 2 键 {action, likes}**；"
							+ "**likes 实为该笔记有效收藏总数**（键名沿用点赞接口）。"
							+ "**副作用**：写 post_favorite；首次收藏送积分并插「收藏了您的笔记」消息（均异常吞掉）；增减 Redis 收藏计数。",
			operationId = "h5app.wxapp.ugc.post.favorite",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "收藏入参（post_id；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontPostFavoriteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-favorite",
															value = "{\"post_id\":8001}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "post_id", required = false,
						description = "笔记 ID（**JSON 请求下被 body 覆盖**；必填语义，须为正整数）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且无有效 JWT user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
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
									WsugcFrontPostFavoriteSuccessEnvelopeDoc.class,
									WsugcFrontPostFavoriteBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-favorite",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"favorite\",\"likes\":2}}"),
									@ExampleObject(
											name = "success-unfavorite",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"unfavorite\",\"likes\":1}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"笔记id不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "无有效会员（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"会员id不能为空！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：**有 claims 且 disabled 为真** → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(value = "/wxapp/ugc/post/favorite", name = "笔记收藏")
	public ResponseEntity<ApiResult<Map<String, Object>>> favoritePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long userId = 0L;
		Optional<Map<String, Object>> claimsOpt = h5BearerJwtClaimsService.verifyAndExtractClaims(request);
		if (claimsOpt.isPresent()) {
			Map<String, Object> claims = claimsOpt.get();
			if (isAccountDisabled(claims.get("disabled"))) {
				throw new UnauthorizedException("该账号已被禁用.");
			}
			Object claimUid = claims.get("user_id");
			if (claimUid != null && authUserIdTruthy(claimUid)) {
				userId = parseLongFlexible(claimUid, 0L);
			}
		}

		if (userId <= 0L && environment.acceptsProfiles(Profiles.of("local")) && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
		}

		if (userId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		if (!merged.containsKey("post_id") || parseLongFlexible(merged.get("post_id"), 0L) <= 0L) {
			throw new ResourceException("笔记id不能为空！");
		}
		long postId = parseLongFlexible(merged.get("post_id"), 0L);

		Map<String, Object> data = frontUgcPostFavoriteService.favorite(userId, postId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Map<String, Object> mergeDeletePostInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			return mergeInputLikeFlexibleResolver(request, body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(parameterMapToMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		List<Long> formIds = dedupeFormPostIds(request);
		if (!formIds.isEmpty()) {
			if (formIds.size() > 1) {
				merged.put("post_id", formIds);
			} else {
				merged.put("post_id", formIds.get(0));
			}
		}
		return merged;
	}

	private static List<Long> dedupeFormPostIds(HttpServletRequest request) {
		Set<Long> set = new LinkedHashSet<>();
		set.addAll(collectFormLongsH5(request, "post_id"));
		set.addAll(collectFormLongsH5(request, "post_id[]"));
		return new ArrayList<>(set);
	}

	/**
	 * ECX-11786：兼容旧 PHP 前端三种数组传参格式。
	 * qs indices 序列化产生 topics[0]=3&topics[1]=7；PHP 风格为 topics[]=3 或 topics=3&topics=7。
	 * 原声明 @RequestParam("topics") List<Long> 只按参数名 topics 精确取值，
	 * topics[0] 被当成另一个参数名，绑定结果为 null，话题过滤被静默跳过。
	 * 这里合并 topics / topics[] / topics[N] 全部值；元素非数字时与原 List<Long>
	 * 绑定的 400 行为对齐，抛 BadRequestException("参数类型错误: topics")（真实 HTTP 400）。
	 */
	private static List<Long> collectTopicIdsFlexible(HttpServletRequest request) {
		Set<String> raws = new LinkedHashSet<>();
		collectParamValues(request, "topics", raws);
		collectParamValues(request, "topics[]", raws);
		for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
			String name = e.getKey();
			if (name.length() > "topics".length() + 2 && name.startsWith("topics[") && name.endsWith("]")) {
				String inner = name.substring("topics".length() + 1, name.length() - 1);
				boolean digitsOnly = !inner.isEmpty();
				for (char c : inner.toCharArray()) {
					if (c < '0' || c > '9') {
						digitsOnly = false;
						break;
					}
				}
				if (digitsOnly) {
					for (String v : e.getValue()) {
						if (v != null) {
							raws.add(v);
						}
					}
				}
			}
		}
		raws.removeIf(v -> !StringUtils.hasText(v));
		if (raws.isEmpty()) {
			return List.of();
		}
		Set<Long> ids = new LinkedHashSet<>();
		for (String raw : raws) {
			try {
					ids.add(Long.parseLong(raw.trim()));
			} catch (NumberFormatException ex) {
				throw new BadRequestException("参数类型错误: topics");
			}
		}
		return new ArrayList<>(ids);
	}

	private static void collectParamValues(HttpServletRequest request, String name, Set<String> into) {
		String[] vals = request.getParameterValues(name);
		if (vals == null) {
			return;
		}
		for (String v : vals) {
			if (v != null) {
				into.add(v);
			}
		}
	}

	private static List<Long> collectFormLongsH5(HttpServletRequest request, String paramName) {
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
				throw new ResourceException("post_id参数不能为空");
			}
		}
		return out;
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

	/**
	 * JWT may omit {@code mobile}; use member profile when absent so persisted and echoed mobile matches session.
	 */
	private String resolveMemberMobileForUgcPost(Map<String, Object> claims, long userId, long companyId) {
		Object cm = claims.get("mobile");
		if (cm != null) {
			String t = cm.toString().trim();
			if (StringUtils.hasText(t)) {
				return t;
			}
		}
		Map<String, Object> info = memberAccountService.getMemberInfo(userId, companyId);
		if (info != null && !info.isEmpty()) {
			Object rm = info.get("region_mobile");
			if (rm != null) {
				String t = rm.toString().trim();
				if (StringUtils.hasText(t)) {
					return t;
				}
			}
			Object mm = info.get("mobile");
			if (mm != null) {
				String t = mm.toString().trim();
				if (StringUtils.hasText(t)) {
					return t;
				}
			}
		}
		return "0";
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

	private Map<String, Object> mergeCreatePostInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			return mergeInputLikeFlexibleResolver(request, body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(parameterMapToMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return merged;
	}

	private static void normalizeCreatePostArrayKeys(Map<String, Object> merged, ObjectMapper objectMapper) {
		String[] arrayKeys = {"images", "image_path", "topics", "badges", "goods"};
		for (String key : arrayKeys) {
			if (!merged.containsKey(key)) {
				continue;
			}
			merged.put(key, toStringListForCreate(key, merged.get(key), objectMapper));
		}
		if (merged.containsKey("image_tag")) {
			merged.put("image_tag", normalizeImageTagForCreate(merged.get("image_tag"), objectMapper));
		}
	}

	private static List<String> toStringListForCreate(String key, Object raw, ObjectMapper om) {
		if (raw == null) {
			return new ArrayList<>();
		}
		if (raw instanceof Collection<?> c) {
			List<String> out = new ArrayList<>();
			for (Object o : c) {
				if (o == null) {
					continue;
				}
				String s = String.valueOf(o).trim();
				if (s.isEmpty()) {
					continue;
				}
				out.add(s);
			}
			return out;
		}
		Class<?> cl = raw.getClass();
		if (cl.isArray()) {
			if (raw instanceof Object[] arr) {
				return toStringListForCreate(key, Arrays.asList(arr), om);
			}
			if (raw instanceof int[] arr) {
				List<String> out = new ArrayList<>();
				for (int v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof long[] arr) {
				List<String> out = new ArrayList<>();
				for (long v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof byte[] arr) {
				List<String> out = new ArrayList<>();
				for (byte v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof short[] arr) {
				List<String> out = new ArrayList<>();
				for (short v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof double[] arr) {
				List<String> out = new ArrayList<>();
				for (double v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof float[] arr) {
				List<String> out = new ArrayList<>();
				for (float v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof boolean[] arr) {
				List<String> out = new ArrayList<>();
				for (boolean v : arr) {
					String s = String.valueOf(v).trim();
					if (!s.isEmpty()) {
						out.add(s);
					}
				}
				return out;
			}
			if (raw instanceof char[] arr) {
				String s = new String(arr).trim();
				if (s.isEmpty()) {
					return new ArrayList<>();
				}
				return new ArrayList<>(List.of(s));
			}
			return new ArrayList<>();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.startsWith("[") && t.endsWith("]")) {
				try {
					return om.readValue(t, new TypeReference<List<String>>() {});
				} catch (JsonProcessingException e) {
					throw new ResourceException("参数格式无效: " + key);
				}
			}
			if (t.isEmpty()) {
				return new ArrayList<>();
			}
			return new ArrayList<>(List.of(t));
		}
		if (raw instanceof Number || raw instanceof Boolean) {
			String t = String.valueOf(raw).trim();
			if (t.isEmpty()) {
				return new ArrayList<>();
			}
			return new ArrayList<>(List.of(t));
		}
		String t = String.valueOf(raw).trim();
		if (t.isEmpty()) {
			return new ArrayList<>();
		}
		return new ArrayList<>(List.of(t));
	}

	private static Object normalizeImageTagForCreate(Object raw, ObjectMapper om) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Collection<?> || raw instanceof Map<?, ?>) {
			return raw;
		}
		Class<?> cl = raw.getClass();
		if (cl.isArray()) {
			return raw;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return null;
			}
			try {
				om.readTree(t);
				return om.readValue(t, Object.class);
			} catch (JsonProcessingException e) {
				throw new ResourceException("image_tag 格式无效");
			}
		}
		return raw;
	}

	private static Integer parseIntLoose(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
