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

package cn.shopex.ecshopx.comments.api.front.v1;

import cn.shopex.ecshopx.comments.service.ShopCommentCreateService;
import cn.shopex.ecshopx.comments.service.ShopCommentListService;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontCreateBodyDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontParam400EnvelopeDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.comments.api.front.v1.doc.CommentsFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@FrontAuth
@DingoResponse(
    resource = DingoResponse.ResourceStyle.DINGO,
    badRequest = DingoResponse.BadRequestStyle.DINGO_400,
    unauthorized = true
)
@Tag(name = "H5-店铺评论", description = "店铺评论发表与查询（comments front）")
@RestController("commentsFrontV1")
@RequestMapping("/api/v1/h5app")
public class CommentsController {

	private final ShopCommentCreateService shopCommentCreateService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final ShopCommentListService shopCommentListService;

	public CommentsController(
			ShopCommentCreateService shopCommentCreateService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			ShopCommentListService shopCommentListService) {
		this.shopCommentCreateService = shopCommentCreateService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.shopCommentListService = shopCommentListService;
	}

	@Operation(
			summary = "发表评论",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器：缺失/无效 → 真实 401 Dingo 401001；disabled → 真实 403 "
					+ "Dingo 403001）；方法内再次 verify（无效 → 401 Dingo 401001；disabled → 401 Dingo 401002「该账号已被禁用.」——"
					+ "拦截器先拒实际不可达）。**company_id/user_id 恒 JWT 覆盖**：company_id 缺失/非数字/≤0 → HTTP 200 **嵌入 411**「无"
					+ "相关企业信息！」；user_id 空白/0 → **嵌入 411**「成为会员才能评论！」（DINGO_400 + BadRequest 嵌入码 411，无 code 键）。@"
					+ "FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；否则仅 body；非法 JSON 不报错。cont"
					+ "ent 必填（缺失/null → 嵌入 400「content 必填」；UTF-8 字节 <15 → 422 评论内容必须大于5个汉字或15个字母！；>15000 → 422 "
					+ "评论内容不超过500个汉字！）。pics 可选（缺省 []；数组或 JSON 字符串解析失败 → []；>3 → 422 最多添加三张评论图片！）；shop_id 空白 → 0"
					+ "；source 非空白才落库。副作用：INSERT shop_comments（stuck/hid/is_reply=false，created/updated=now）。成功"
					+ " data 恒 11 键（company_id/user_id/shop_id 字符串；pics 回读数组）。",
			operationId = "h5app.wxapp.comment.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "content 必填；pics/shop_id/source 可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommentsFrontCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "comment-body",
															summary = "带图评论",
															value = "{\"content\":\"这件商品质量非常好，值得购买！\",\"pics\":[\"https://img.example.com/1.jpg\"],\"shop_id"
					+ "\":\"0\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=落库评论行恒 11 键。失败：data.status_code=422（内容长度/图片数量三文案）或 400（content 必填）或 **411**（无相关企业信息！/成为会员才能评论！，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsFrontCreateSuccessEnvelopeDoc.class,
													CommentsFrontCreateBizFailEnvelopeDoc.class,
													CommentsFrontParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发表成功（11 键；id 字符串形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":1,\"company_id\":\"1\",\"user"
					+ "_id\":\"1001\",\"shop_id\":\"0\",\"content\":\"这件商品质量非常好，值得购买！\",\"pics\":[\"https://img"
					+ ".example.com/1.jpg\"],\"stuck\":false,\"hid\":false,\"source\":null,\"created\":17672256"
					+ "00,\"updated\":1767225600}}"),
									@ExampleObject(
											name = "fail-content-short",
											summary = "内容 <15 字节（嵌入 422）",
											value = "{\"data\":{\"message\":\"评论内容必须大于5个汉字或15个字母！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pics-limit",
											summary = "图片 >3（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多添加三张评论图片！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content-required",
											summary = "content 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"content 必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-company-411",
											summary = "JWT company_id 无效（**嵌入 411**，无 code 键）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-member-411",
											summary = "JWT user_id 空白/0（**嵌入 411**）",
											value = "{\"data\":{\"message\":\"成为会员才能评论！\",\"status_code\":411}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 disabled → {code:401002,message:该账号已被禁用.}（拦截器先拒，理论形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002；拦截器先拒实际不可达）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/comment")
	public ResponseEntity<ApiResult<Map<String, Object>>> createComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyIdLong = readCompanyIdForComment(claims);
		String userIdStr = normalizeUserIdOrThrow(claims.get("user_id"));
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("company_id", String.valueOf(companyIdLong));
		merged.put("user_id", userIdStr);
		if (!merged.containsKey("pics")) {
			merged.put("pics", Collections.emptyList());
		}
		if (!merged.containsKey("content") || merged.get("content") == null) {
			throw new BadRequestException("content 必填");
		}
		Map<String, Object> data = shopCommentCreateService.create(companyIdLong, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@GetMapping("/wxapp/comments")
	public ResponseEntity<ApiResult<Map<String, Object>>> getComments(HttpServletRequest request) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyIdLong = readCompanyIdForComment(claims);
		Map<String, Object> mergedQuery = parameterMapToMap(request);
		Map<String, Object> filterParams = new LinkedHashMap<>();
		if (mergedQuery.containsKey("is_hide") && mergedQuery.get("is_hide") != null) {
			filterParams.put("hid", mergedQuery.get("is_hide"));
		}
		if (mergedQuery.containsKey("shop_id") && isTruthyShopId(mergedQuery.get("shop_id"))) {
			filterParams.put("shop_id", mergedQuery.get("shop_id").toString().trim());
		}
		int pageNo = parsePageNo(mergedQuery);
		int pageSize = parsePageSize(mergedQuery);
		Map<String, Object> data = shopCommentListService.list(companyIdLong, filterParams, pageNo, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static long readCompanyIdForComment(Map<?, ?> claims) {
		Object v = claims.get("company_id");
		if (v == null) {
			throw new BadRequestException("无相关企业信息！", 411);
		}
		long id;
		if (v instanceof Number n) {
			id = n.longValue();
		} else {
			try {
				id = Long.parseLong(v.toString());
			} catch (NumberFormatException e) {
				throw new BadRequestException("无相关企业信息！", 411);
			}
		}
		if (id <= 0) {
			throw new BadRequestException("无相关企业信息！", 411);
		}
		return id;
	}

	private static String normalizeUserIdOrThrow(Object raw) {
		String s = raw == null ? "" : raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("成为会员才能评论！", 411);
		}
		return s;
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

	private static boolean isTruthyShopId(Object shopIdRaw) {
		if (shopIdRaw == null) {
			return false;
		}
		String t = shopIdRaw.toString().trim();
		if (!StringUtils.hasText(t) || "0".equals(t)) {
			return false;
		}
		return true;
	}

	private static int parsePageNo(Map<String, Object> mergedQuery) {
		if (mergedQuery.containsKey("page_no")) {
			Object v = mergedQuery.get("page_no");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int p = Integer.parseInt(v.toString().trim());
					if (p > 0) {
						return p;
					}
					throw new BadRequestException("页码必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("页码格式无效");
				}
			}
		}
		if (mergedQuery.containsKey("pageNo")) {
			Object v = mergedQuery.get("pageNo");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int p = Integer.parseInt(v.toString().trim());
					if (p > 0) {
						return p;
					}
					throw new BadRequestException("页码必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("页码格式无效");
				}
			}
		}
		return 1;
	}

	/** ECX-10918：每页条数上限（对齐 PHP Comments MAX_PAGE_SIZE）。 */
	static final int MAX_PAGE_SIZE = 50;

	static int parsePageSizeForTest(Map<String, Object> mergedQuery) {
		return parsePageSize(mergedQuery);
	}

	private static int parsePageSize(Map<String, Object> mergedQuery) {
		if (mergedQuery.containsKey("pageSize")) {
			Object v = mergedQuery.get("pageSize");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int s = Integer.parseInt(v.toString().trim());
					if (s > 0) {
						// ECX-10918：裁剪到上限，防超大 pageSize 拉全量
						return Math.min(s, MAX_PAGE_SIZE);
					}
					throw new BadRequestException("每页条数必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("每页条数格式无效");
				}
			}
		}
		return MAX_PAGE_SIZE;
	}
}
