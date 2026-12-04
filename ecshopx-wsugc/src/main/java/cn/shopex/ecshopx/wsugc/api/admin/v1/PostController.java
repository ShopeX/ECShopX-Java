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
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostDeleteBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostEditBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostEditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostEditBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostSetBadgesBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostSetBadgesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostSetBadgesBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostVerifyBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPostVerifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.post.PostCreateService;
import cn.shopex.ecshopx.wsugc.service.post.PostDeleteService;
import cn.shopex.ecshopx.wsugc.service.post.PostDetailService;
import cn.shopex.ecshopx.wsugc.service.post.PostEditService;
import cn.shopex.ecshopx.wsugc.service.post.PostListService;
import cn.shopex.ecshopx.wsugc.service.post.PostSetBadgesService;
import cn.shopex.ecshopx.wsugc.service.post.PostVerifyService;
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
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-UGC笔记", description = "UGC 笔记管理（ugc post）")
@RestController("wsugcAdminV1Post")
@RequestMapping("/api/v1/ugc/post")
public class PostController {

	private final PostCreateService postCreateService;
	private final PostEditService postEditService;
	private final PostSetBadgesService postSetBadgesService;
	private final PostVerifyService postVerifyService;
	private final PostDetailService postDetailService;
	private final PostListService postListService;
	private final PostDeleteService postDeleteService;
	private final Environment environment;

	public PostController(
			PostCreateService postCreateService,
			PostEditService postEditService,
			PostSetBadgesService postSetBadgesService,
			PostVerifyService postVerifyService,
			PostDetailService postDetailService,
			PostListService postListService,
			PostDeleteService postDeleteService,
			Environment environment) {
		this.postCreateService = postCreateService;
		this.postEditService = postEditService;
		this.postSetBadgesService = postSetBadgesService;
		this.postVerifyService = postVerifyService;
		this.postDetailService = postDetailService;
		this.postListService = postListService;
		this.postDeleteService = postDeleteService;
		this.environment = environment;
	}

	@Operation(
			summary = "发布笔记",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；方法内 JWT 缺失取空 Map（company_id 缺省 1，不抛 401）。"
					+ "**无 @Activated、无类级 @ShopLog**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；否则仅 body；JS"
					+ "ON body 非法 → 真实 400。18 键白名单。cover 必填（422「封面图不能为空」）；image_path 必填**非空数组**（逗号拼接）；images 提供时不可空（数组 JSON 序列化）；topics/b"
					+ "adges/goods 逗号拼接（空 → null）；image_tag JSON 序列化。post_id 正整数=更新（无行 422「未查询到更新数据」；他租户 422「无权访问该笔记」；非整数 422「post_id"
					+ " 格式无效」），否则新建。恒重置 source=2/user_id=0/enabled=1/status=1；**is_top=1 → 落库 0 并触发置顶上限 2 篇淘汰**（created 倒序保留最新 2）。"
					+ "副作用：INSERT/UPDATE post + 重建 post_topic/post_badge 关联（非法 badge 段跳过）+ 置顶淘汰；无事务注解（代码原样）。operator_id 取 JWT（local"
					+ " profile 可用 body.user_id 兜底）；ip=X-Forwarded-For 首段。成功 data=重查行 42 键 + message（创建/更新笔记成功），键 ksort。",
			operationId = "ugc.post.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "cover/image_path 必填；post_id 有值走更新；18 键白名单",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPostCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-create-body",
															summary = "发布图文笔记",
															value =
													"{\"title\": \"秋季穿搭分享\", \"content\": \"今天分享一套秋季穿搭\", \"cover\": \"https://cdn.example.co"
													+ "m/cover.jpg\", \"image_path\": [\"ugc/2026/1.jpg\"], \"images\": [\"https://cdn.example."
													+ "com/1.jpg\"], \"topics\": [1, 2], \"badges\": [1]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=笔记行 42 键+message（恒 43 键）。业务失败：data.status_code=422（封面/image_path/images/image_tag/post_id 系文案 / 未查询到更新数据 / 无权访问该笔记）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostCreateSuccessEnvelopeDoc.class,
													WsugcPostCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（43 键；示例值为构造样例）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"address\": null, \"ai_refuse_reason\""
													+ ": null, \"ai_verify_time\": null, \"badges\": \"1\", \"company_id\": 1, \"content\": \"今"
													+ "天分享一套秋季穿搭\", \"content_status\": null, \"cover\": \"https://cdn.example.com/cover.jpg\","
													+ " \"created\": 1767225600, \"disabled\": null, \"enabled\": 1, \"goods\": null, \"image_p"
													+ "ath\": \"ugc/2026/1.jpg\", \"image_status\": null, \"image_tag\": null, \"images\": \"["
													+ "\\\"https://cdn.example.com/1.jpg\\\"]\", \"ip\": \"203.0.113.1\", \"is_draft\": null, "
													+ "\"is_top\": 0, \"likes\": null, \"manual_refuse_reason\": null, \"manual_verify_time\": "
													+ "null, \"mediacheck_traceid\": null, \"message\": \"创建笔记成功\", \"mobile\": \"0\", \"operat"
													+ "or_id\": 1001, \"p_order\": 0, \"position\": null, \"post_id\": 10, \"share_nums\": null"
													+ ", \"source\": 2, \"status\": 1, \"title\": \"秋季穿搭分享\", \"title_status\": null, \"topics"
													+ "\": \"1,2\", \"trace_ids\": null, \"updated\": 1767225600, \"user_id\": 0, \"video\": nu"
													+ "ll, \"video_place\": null, \"video_ratio\": null, \"video_thumb\": null, \"view_auth\": "
													+ "null}}"),
									@ExampleObject(
											name = "fail-cover",
											summary = "封面图不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"封面图不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-image-path",
											summary = "image_path参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"image_path参数不能为空\",\"status_code\":422}}")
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
	@PostMapping(value = "/create", name = "发布笔记")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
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
		String ip = clientIp(request);
		Map<String, Object> data = postCreateService.createOrUpdate(merged, operatorJwt, ip, local);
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

	@Operation(
			summary = "笔记编辑",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；方法内 JWT 缺失取空 Map（company_id 缺省 1）。"
					+ "**无 @Activated、无类级 @ShopLog**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；否则仅 body；JS"
					+ "ON body 非法 → 真实 400。**仅编辑 topics/badges/is_top/p_order/operator_id（title/content 等其余键被忽略，与发布端点不同）**。"
					+ "post_id 必填正整数（缺席/null/空白/≤0 → 422「post_id不能为空」；非整数 → 422「post_id 格式无效」；无行 → 422「未查询到更新数据」；他租户 → 422「无权访问该笔记」）。"
					+ "topics/badges 有效值才更新并重建关联（逗号拼接；非法 badge 段跳过）；**p_order/is_top 恒写入（缺省 0 会重置既有值，代码原样）**；is_top=1 → 落库 0/p_orde"
					+ "r=0 并触发置顶上限 2 篇淘汰。operator_id 取 JWT（local profile 可用 body.user_id 兜底）。无事务注解。"
					+ "成功 data=重查行 42 键 + message=更新笔记成功（恒 43 键，ksort）。",
			operationId = "ugc.post.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "post_id 必填；仅 topics/badges/is_top/p_order 生效",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPostEditBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-edit-body",
															summary = "编辑话题与角标",
															value = "{\"post_id\": 10, \"topics\": [1, 2], \"badges\": [1]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=笔记行 42 键+message=更新笔记成功。业务失败：data.status_code=422（post_id不能为空 / post_id 格式无效 / 未查询到更新数据 / 无权访问该笔记）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostEditSuccessEnvelopeDoc.class,
													WsugcPostEditBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（43 键）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"address\": null, \"ai_refuse_reason\""
													+ ": null, \"ai_verify_time\": null, \"badges\": \"1\", \"company_id\": 1, \"content\": \"今"
													+ "天分享一套秋季穿搭\", \"content_status\": null, \"cover\": \"https://cdn.example.com/cover.jpg\","
													+ " \"created\": 1767225600, \"disabled\": null, \"enabled\": 1, \"goods\": null, \"image_p"
													+ "ath\": \"ugc/2026/1.jpg\", \"image_status\": null, \"image_tag\": null, \"images\": null"
													+ ", \"ip\": \"203.0.113.1\", \"is_draft\": null, \"is_top\": 0, \"likes\": null, \"manual_"
													+ "refuse_reason\": null, \"manual_verify_time\": null, \"mediacheck_traceid\": null, \"mes"
													+ "sage\": \"更新笔记成功\", \"mobile\": \"0\", \"operator_id\": 1001, \"p_order\": 0, \"position"
													+ "\": null, \"post_id\": 10, \"share_nums\": null, \"source\": 2, \"status\": 1, \"title\""
													+ ": \"秋季穿搭分享\", \"title_status\": null, \"topics\": \"1,2\", \"trace_ids\": null, \"update"
													+ "d\": 1767225600, \"user_id\": 0, \"video\": null, \"video_place\": null, \"video_ratio\""
													+ ": null, \"video_thumb\": null, \"view_auth\": null}}"),
									@ExampleObject(
											name = "fail-post-id",
											summary = "post_id不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"post_id不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无权访问该笔记（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该笔记\",\"status_code\":422}}")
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
	@PostMapping(value = "/edit", name = "笔记编辑")
	public ResponseEntity<ApiResult<Map<String, Object>>> editPost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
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
		Map<String, Object> data = postEditService.edit(merged, operatorJwt, local);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "批量角标",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；方法内 JWT 缺失取空 Map（company_id 缺省 1）。"
					+ "**无 @Activated、无类级 @ShopLog**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；form 时 post_id"
					+ "/post_id[] 可解析 long 去重覆盖 + badges/badges[] 原始串去重覆盖为数组；JSON body 非法 → 真实 400。"
					+ "badges 必填非空（422「badges参数不能为空」）；post_id 必填（422「post_id参数不能为空」；元素须可解析整数否则 422「post_id 格式无效」）。"
					+ "**双维度拒绝式租户守卫**：post 无行/行数不匹配/他租户 → 422「无权访问该笔记」；可解析 badge id 无行/他租户 → 422「无权访问该角标」。"
					+ "副作用：逐 post 重建 post_badge（truthy 可解析元素才建关联）+ **UPDATE post.badges=全部元素逗号串（含无效段，代码原样）**/updated；无事务注解。"
					+ "成功 data 恒 3 键：post_id/badges 请求原值回显 + message=批量设置角标成功。",
			operationId = "ugc.post.setBadges",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "post_id 标量/数组 + badges 非空列表（双维度租户守卫）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPostSetBadgesBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-badges-body",
															summary = "为两篇笔记批量设置角标",
															value = "{\"post_id\":[10,11],\"badges\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={post_id,badges 原值回显,message}。业务失败：data.status_code=422（badges・post_id 系文案 / 无权访问该笔记・该角标）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostSetBadgesSuccessEnvelopeDoc.class,
													WsugcPostSetBadgesBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量设置成功（原值回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":[10,11],\"badges\":[1,2],\"message\":\"批量设置角标成功\"}}"),
									@ExampleObject(
											name = "fail-badge-scope",
											summary = "无权访问该角标（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该角标\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-badges-empty",
											summary = "badges参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"badges参数不能为空\",\"status_code\":422}}")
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
	@PostMapping(value = "/setBadges", name = "批量角标")
	public ResponseEntity<ApiResult<Map<String, Object>>> setBadges(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeSetBadgesInput(request, body);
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
		Map<String, Object> data = postSetBadgesService.setBadges(merged, operatorJwt, local);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；方法内 JWT 缺失取空 Map（company_id 缺省 1）。"
					+ "**无 @Activated、无类级 @ShopLog**。@FlexibleBody(required=false) Map：JSON CT 时 query 非空白先入、body 覆盖；form 时 post_id"
					+ "/post_id[] 可解析 long 去重覆盖；JSON body 非法 → 真实 400。"
					+ "status 必填非 0 整数（缺席/null/0 → 422「status参数不能为空」；小数/Boolean/非整数串 → 422「status参数格式无效」）。post_id 必填（null/空集合 → 422"
					+ "「post_id参数不能为空」；**元素全部须可解析整数**否则 422「post_id 格式无效」，与评论审核的字符串保留不同）。refuse_reason 可 null（落库空串）。"
					+ "**拒绝式租户守卫**：无行/行数不匹配/他租户 → 422「无权访问该笔记」。副作用：UPDATE post.status/manual_refuse_reason/updated + **stat"
					+ "us=4 逐篇扣积分 9920（reduce）+ 发站内拒绝消息（refusePost，标题「您的笔记包含违规内容,他人将不可见」）；status=1 逐篇加积分 20**（积分/消息失败均忽略）；无事务注解。"
					+ "成功 data 恒 5 键（post_id 规范化 Long 数组/status/refuse_reason 原值/manual_refuse_reason/message=审核成功）。",
			operationId = "ugc.post.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "status 非 0 整数 + post_id 标量/数组（全部可解析）；refuse_reason 可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPostVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-verify-body",
															summary = "人工拒绝两篇笔记",
															value = "{\"status\":4,\"post_id\":[10,11],\"refuse_reason\":\"包含违规内容\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键（message=审核成功）。失败：data.status_code=422（status・post_id 系文案 / 无权访问该笔记）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostVerifySuccessEnvelopeDoc.class,
													WsugcPostVerifyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "拒绝成功（扣分+消息已发）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":[10,11],\"status\":4,\"refuse_re"
													+ "ason\":\"包含违规内容\",\"manual_refuse_reason\":\"包含违规内容\",\"message\":\"审核成功\"}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无权访问该笔记（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该笔记\",\"status_code\":422}}"),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（积分/消息异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/verify", name = "审核")
	public ResponseEntity<ApiResult<Map<String, Object>>> verifyPost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeVerifyPostInput(request, body);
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
		Map<String, Object> data = postVerifyService.verify(merged, operatorJwt, local);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Map<String, Object> mergeSetBadgesInput(HttpServletRequest request, Map<String, Object> body) {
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
		List<Object> formBadges = dedupeFormBadges(request);
		if (!formBadges.isEmpty()) {
			merged.put("badges", formBadges);
		}
		return merged;
	}

	private static List<Object> dedupeFormBadges(HttpServletRequest request) {
		LinkedHashSet<String> seenKeys = new LinkedHashSet<>();
		List<Object> out = new ArrayList<>();
		appendFormBadgeParams(request, "badges", seenKeys, out);
		appendFormBadgeParams(request, "badges[]", seenKeys, out);
		return out;
	}

	private static void appendFormBadgeParams(
			HttpServletRequest request,
			String paramName,
			LinkedHashSet<String> seenKeys,
			List<Object> out) {
		String[] vals = request.getParameterValues(paramName);
		if (vals == null) {
			return;
		}
		for (String raw : vals) {
			if (!StringUtils.hasText(raw)) {
				continue;
			}
			String t = raw.trim();
			try {
				long n = Long.parseLong(t);
				String key = "n:" + n;
				if (seenKeys.add(key)) {
					out.add(n);
				}
			} catch (NumberFormatException e) {
				String key = "s:" + t;
				if (seenKeys.add(key)) {
					out.add(t);
				}
			}
		}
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

	private Map<String, Object> mergeVerifyPostInput(HttpServletRequest request, Map<String, Object> body) {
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
		set.addAll(collectFormLongs(request, "post_id"));
		set.addAll(collectFormLongs(request, "post_id[]"));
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
				throw new BadRequestException("post_id 格式无效");
			}
		}
		return out;
	}

	@Operation(
			summary = "发布上架",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**无 @Activated**；类级 DINGO/DINGO_422（unauthor"
					+ "ized 未开）；无类级 @ShopLog。",
			operationId = "ugc.post.enable"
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
	@PostMapping(value = "/enable", name = "发布上架")
	public ResponseEntity<Void> enablePost() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "笔记列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1；语言=country_code 缺省 zh-CN）。"
					+ "**恒过滤 is_draft=0、disabled=0**。source/status 整数（非数字忽略）；topics/badges（含 [] 变体，可解析 long 去重 → 关联表解析 post_id"
					+ " IN，无命中 → IN(-1) 空结果；**badges 提供时覆盖 topics 约束**）；mobile 优先 nickname；content 语言表命中走 post_id IN 否则 LIKE 转义。"
					+ "sort 白名单 21 字段（含 mobile/title/cover 等）；组合次序 **p_order asc → 用户字段 → created desc（用户字段非 created 时）→ mobile"
					+ " asc**；缺省 p_order asc + created desc + mobile asc；非法 → 422「sort 参数格式无效」。"
					+ "**data 多态：无数据 → data=[]**；命中 → {list,total_count}（无 pager）。行=SELECT 22 列经详情同款变换（POST_LIST 模式：**goods 不展开、us"
					+ "er_id_auth 恒 0**、未选列恒 null；其余键集/条件键见 WsugcPostListRow）。只读。"
					+ "@Activated(ugc.post.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/420"
					+ "14）。",
			operationId = "ugc.post.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 30）", example = "30", schema = @Schema(type = "integer", defaultValue = "30")),
				@Parameter(name = "source", in = ParameterIn.QUERY,
						description = "来源过滤（整数；非数字忽略；2=官方）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态过滤（整数；非数字忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "topics", in = ParameterIn.QUERY,
						description = "话题 id 过滤（可重复或 topics[]；badges 提供时被覆盖）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "badges", in = ParameterIn.QUERY,
						description = "角标 id 过滤（可重复或 badges[]；覆盖 topics 约束）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "nickname", in = ParameterIn.QUERY,
						description = "昵称过滤（解析 user_id IN；mobile 提供时被忽略）", example = "用户A", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（优先于 nickname）", example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "content", in = ParameterIn.QUERY,
						description = "内容过滤（语言表命中走 post_id IN；否则 LIKE）", example = "穿搭", schema = @Schema(type = "string")),
				@Parameter(name = "sort", in = ParameterIn.QUERY,
						description = "排序（field asc|desc；白名单 21 字段；非法 → 422）", example = "created desc", schema = @Schema(type = "string"))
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
													WsugcPostListSuccessEnvelopeDoc.class,
													WsugcPostListBizFailEnvelopeDoc.class,
													WsugcPostListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "官方笔记命中（未 SELECT 列 null；refuse_reason 双空已移除）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"list\": [{\"address\": null, \"ai_ver"
													+ "ify_time\": null, \"badges\": null, \"company_id\": 1, \"content\": null, \"content_stat"
													+ "us\": null, \"cover\": \"https://cdn.example.com/cover.jpg\", \"created\": 1767225600, "
													+ "\"created_text\": \"2026-01-01 00:00:00\", \"disabled\": null, \"enabled\": null, \"favo"
													+ "rite_status\": 0, \"follow_status\": 0, \"goods\": null, \"image_path\": \"ugc/2026/1.jp"
													+ "g\", \"image_status\": null, \"image_tag\": null, \"images\": null, \"is_draft\": null, "
													+ "\"is_top\": 0, \"like_status\": 0, \"likes\": null, \"manual_verify_time\": null, \"medi"
													+ "acheck_traceid\": null, \"operator_id\": null, \"p_order\": 0, \"position\": null, \"pos"
													+ "t_id\": 10, \"share_nums\": null, \"source\": 2, \"status\": 1, \"status_text\": \"审核通过"
													+ "\", \"title\": \"秋季穿搭分享\", \"title_status\": null, \"topics\": null, \"trace_ids\": null"
													+ ", \"updated\": null, \"userInfo\": {\"nickname\": \"官方账号\", \"headimgurl\": \"\"}, \"use"
													+ "r_id\": 0, \"user_id_auth\": 0, \"video\": null, \"video_place\": null, \"video_ratio\":"
													+ " null, \"video_thumb\": null, \"view_auth\": null}], \"total_count\": 1}}"),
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
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.post.list】\",\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "ugc.post.list")
	@GetMapping(value = "/list", name = "笔记列表")
	public ResponseEntity<ApiResult<Object>> getPostList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "source", required = false) String source,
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
		List<Long> topicIds = collectTopicIds(request);
		List<Long> badgeIds = collectBadgeIds(request);
		Object body =
				postListService.buildList(
						companyId,
						langTag,
						page,
						pageSize,
						source,
						status,
						topicIds,
						badgeIds,
						nickname,
						mobile,
						content,
						sort);
		if (body instanceof List<?> list && list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static List<Long> collectTopicIds(HttpServletRequest request) {
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		addParsedLongs(request.getParameterValues("topics"), ids);
		addParsedLongs(request.getParameterValues("topics[]"), ids);
		return new ArrayList<>(ids);
	}

	private static List<Long> collectBadgeIds(HttpServletRequest request) {
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		addParsedLongs(request.getParameterValues("badges"), ids);
		addParsedLongs(request.getParameterValues("badges[]"), ids);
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
			summary = "笔记详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 缺省 1；语言=country_code 缺省 zh-CN）。query post_id：**缺失/空白/非整数/查无本租户行"
					+ " → data.post_info=null 不报错**。命中 → post_info 键 ksort：postToSnakeMap 42 键经变换——**mobile/ip 非 null 移除**；topics/badges"
					+ " 有效值 → 展开对象数组（topic 4 键/badge 裁剪 9 键，仅本租户命中，badges 限 status=1）+ topics_origin/badges_origin 原串；**goods 有效值"
					+ " → goods 模块商品详情数组**；status int 化+status_text；created_text；userInfo（user_id=0 → 官方账号 2 键；非 0 → member+wechat 白名单，so"
					+ "urce=2 无 mobile）；like/favorite/follow_status 恒 0；**user_id_auth 详情恒空串**；verify_time null→null/0→字符串0/其他→字符串；images/im"
					+ "age_tag 空白→null；**refuse_reason 双空连同 _lang 移除**；5 个 *_lang 条件键（title/address/content/两 reason）。只读。"
					+ "@Activated(ugc.post.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4"
					+ "2014）。",
			operationId = "ugc.post.detail",
			parameters = {
				@Parameter(name = "post_id", in = ParameterIn.QUERY,
						description = "笔记 id（缺失/空白/非整数/查无 → post_info=null 不报错）",
						example = "10", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={post_info}（命中 → 键排序详情行；未命中 → null）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostDetailSuccessEnvelopeDoc.class,
													WsugcPostDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "官方笔记命中（topics 展开；refuse_reason 双空已移除；mobile/ip 已移除）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"post_info\": {\"address\": null, \"ai"
													+ "_verify_time\": null, \"badges\": null, \"company_id\": 1, \"content\": \"今天分享一套秋季穿搭\", "
													+ "\"content_status\": null, \"cover\": \"https://cdn.example.com/cover.jpg\", \"created\":"
													+ " 1767225600, \"created_text\": \"2026-01-01 00:00:00\", \"disabled\": null, \"enabled\":"
													+ " 1, \"favorite_status\": 0, \"follow_status\": 0, \"goods\": null, \"image_path\": \"ugc"
													+ "/2026/1.jpg\", \"image_status\": null, \"image_tag\": null, \"images\": null, \"is_draft"
													+ "\": null, \"is_top\": 0, \"like_status\": 0, \"likes\": null, \"manual_verify_time\": nu"
													+ "ll, \"mediacheck_traceid\": null, \"operator_id\": 1001, \"p_order\": 0, \"position\": n"
													+ "ull, \"post_id\": 10, \"share_nums\": null, \"source\": 2, \"status\": 1, \"status_text"
													+ "\": \"审核通过\", \"title\": \"秋季穿搭分享\", \"title_status\": null, \"topics\": [{\"topic_id\":"
													+ " 1, \"topic_name\": \"秋季穿搭\", \"status\": 1, \"created\": 1767225600}], \"topics_origin"
													+ "\": \"1\", \"trace_ids\": null, \"updated\": 1767225600, \"userInfo\": {\"nickname\": \""
													+ "官方账号\", \"headimgurl\": \"\"}, \"user_id\": 0, \"user_id_auth\": \"\", \"video\": null, "
													+ "\"video_place\": null, \"video_ratio\": null, \"video_thumb\": null, \"view_auth\": null"
													+ "}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缺失/查无（post_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"post_info\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【ugc.post.detail】\",\"status_code\":500,\"code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言表/goods 服务异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.post.detail")
	@GetMapping(value = "/detail", name = "笔记详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPostDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "post_id", required = false) String postId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		String langTag = resolveAdminLangTag(operatorJwt);
		Map<String, Object> data = postDetailService.buildResponse(postId, operatorJwt, langTag);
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
			summary = "删除笔记",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/空 Map → **真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}**；company_id 非数字 → 0 参与守卫）。**无 @Activated、无类级 @ShopLog**。@FlexibleBody(requi"
					+ "red=false) Map：JSON CT 时 query 非空白先入、body 覆盖；form 时 post_id/post_id[] 可解析 long 去重覆盖；JSON body 非法 → 真实 400。"
					+ "post_id 必填（null/空白/空集合 → 422「post_id参数不能为空」）。数组：可解析元素去重须非空；**待删 id 无行/行数不匹配/他租户/companyId≤0 → 422「无权访问该笔记」（拒绝式守卫，与评论删除的静默跳过不同）**。"
					+ "标量不可解析串 → 不删除直接成功回显。副作用：**软删除 UPDATE post.disabled=1**（非物理删除）。"
					+ "成功 data 恒 2 键：post_id 回显（数组 → token 数组；标量 → 标量）+ message=删除成功。",
			operationId = "ugc.post.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "post_id 标量或数组（拒绝式租户守卫；软删除）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPostDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "post-delete-body",
															summary = "批量软删除笔记",
															value = "{\"post_id\":[10,11]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={post_id 回显,message:删除成功}。业务失败：data.status_code=422（post_id参数不能为空 / 无权访问该笔记）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPostDeleteSuccessEnvelopeDoc.class,
													WsugcPostDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量删除成功（数组回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":[10,11],\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "success-scalar-unparsed",
											summary = "标量不可解析（不删除仍成功，trim 串回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"post_id\":\"abc\",\"message\":\"删除成功\"}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无权访问该笔记（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该笔记\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "post_id参数不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"post_id参数不能为空\",\"status_code\":422}}")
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
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map/空 Map → 标准 ApiResult {code:401,msg:未登录}。",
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
	@PostMapping(value = "/delete", name = "删除笔记")
	public ResponseEntity<ApiResult<Map<String, Object>>> deletePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeDeletePostInput(request, body);
		Object rawPostId = merged.get("post_id");
		// ECX-10909：删除笔记必须限定当前租户
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> jwtRaw) || jwtRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		Object rawCompanyId = jwtRaw.get("company_id");
		if (rawCompanyId instanceof Number n) {
			companyId = n.longValue();
		} else {
			try {
				companyId = Long.parseLong(String.valueOf(rawCompanyId).trim());
			} catch (NumberFormatException e) {
				companyId = 0L;
			}
		}
		Map<String, Object> data = postDeleteService.softDeleteByPostId(rawPostId, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "话题置顶",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**无 @Activated**；类级 DINGO/DINGO_422（unauthor"
					+ "ized 未开）；无类级 @ShopLog。",
			operationId = "ugc.post.settop"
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
	@PostMapping(value = "/settop", name = "话题置顶")
	public ResponseEntity<Void> setTopTopic() {
		return ResponseEntity.ok().build();
	}
}
