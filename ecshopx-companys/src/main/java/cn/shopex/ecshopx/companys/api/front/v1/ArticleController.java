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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.article.ArticleCategoryQueryService;
import cn.shopex.ecshopx.companys.service.article.ArticleDetailQueryService;
import cn.shopex.ecshopx.companys.service.article.ArticleListQueryService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleFocusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleFocusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleFocusParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleFocusNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleFocusNumParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleListParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseBatchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticleProvinceSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseNumParamFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseCheckParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysArticlePraiseParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-文章", description = "H5 文章栏目与内容（companys article front）")
@RestController("companysFrontV1ArticleWxapp")
@RequestMapping("/api/v1/h5app/wxapp/article")
public class ArticleController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final ArticleCategoryQueryService articleCategoryQueryService;
	private final LangueProperties langueProperties;
	private final ArticleListQueryService articleListQueryService;
	private final ArticleDetailQueryService articleDetailQueryService;

	public ArticleController(
			ArticleCategoryQueryService articleCategoryQueryService,
			LangueProperties langueProperties,
			ArticleListQueryService articleListQueryService,
			ArticleDetailQueryService articleDetailQueryService) {
		this.articleCategoryQueryService = articleCategoryQueryService;
		this.langueProperties = langueProperties;
		this.articleListQueryService = articleListQueryService;
		this.articleDetailQueryService = articleDetailQueryService;
	}

	@Operation(
			summary = "文章关注",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：company_id 双源（H5_COMPANY_ID 优先 → query company"
					+ "_id；均无效 → **嵌入 400 参数错误**，非 401）。path article_id 严格 ≥1 整数（空白/0/非数字/<1 → 嵌入 400 获取关注信息错误!"
					+ "）。守卫：本租户无文章行 → 422 文章不存在。**GET 但有副作用**：Redis HINCRBY articleFocus:{companyId} field=arti"
					+ "cle_id +1（每次调用递增，无幂等/去重）。成功 data 恒 1 键 {count}（递增后计数）。",
			operationId = "h5app.wxapp.article.focus",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（≥1 整数；否则 400 获取关注信息错误!）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（H5_COMPANY_ID 优先；均无效 → 400 参数错误）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={count}（递增后）。失败：data.status_code=422（文章不存在）或 400（获取关注信息错误! / 参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleFocusSuccessEnvelopeDoc.class,
													CompanysArticleFocusBizFailEnvelopeDoc.class,
													CompanysArticleFocusParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关注计数递增",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "文章不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"文章不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "article_id 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"获取关注信息错误!\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 双源无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器匿名解析全失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。注：本方法 company_id 双源兜底，拦截器失败即 401 先于方法。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/focus/{article_id}", name = "文章关注")
	public ResponseEntity<ApiResult<Map<String, Object>>> articleFocus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdParam) {
		if (articleIdRaw == null) {
			throw new BadRequestException("获取关注信息错误!");
		}
		String t = articleIdRaw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new BadRequestException("获取关注信息错误!");
		}
		long articleId;
		try {
			articleId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("获取关注信息错误!");
		}
		if (articleId < 1L) {
			throw new BadRequestException("获取关注信息错误!");
		}
		long companyId = resolveMergedCompanyId(request, companyIdParam);
		Map<String, Object> data = articleListQueryService.articleFocus(companyId, articleId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "文章关注数",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：company_id 双源（H5_COMPANY_ID → query；均无效 → 嵌入 4"
					+ "00 参数错误）。path article_id：空白/0 → 400 参数错误；**非数字不拦截**（trim 原串作 Redis hash field 查询 → 通常 0）"
					+ "；**不校验文章存在**（与 focus 递增端点不同）。只读：HGET articleFocus:{companyId}，无值/非法数字 → 0。成功 data 恒 1 键 "
					+ "{count}。无 422 分支。",
			operationId = "h5app.wxapp.article.focus.num",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（空白/0 → 400；非数字按原串查询 → 0）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（双源兜底；均无效 → 400 参数错误）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={count}（无计数 0）。失败：data.status_code=400（参数错误）。无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleFocusNumSuccessEnvelopeDoc.class,
													CompanysArticleFocusNumParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有计数",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":5}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "无计数/文章不存在（count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 空白/0 或 company 双源无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器匿名解析全失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/focus/num/{article_id}", name = "文章关注数")
	public ResponseEntity<ApiResult<Map<String, Object>>> articleFocusNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleId,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdParam) {
		long companyId = resolveMergedCompanyId(request, companyIdParam);
		Map<String, Object> data = articleListQueryService.articleFocusNum(companyId, articleId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "文章点赞数",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：company_id 双源（H5_COMPANY_ID → query；均无效 → 嵌入 4"
					+ "00 参数错误）。path article_id：空白 → 400 参数错误；**0 → ResourceException 嵌入 422 参数错误（同文案双形态）**；非数字"
					+ "不拦截（trim 原串查询 → 通常 0）；不校验文章存在。只读 HGET articlePraise:{companyId}（无/非法 → 0）。成功 data 恒 1 键 "
					+ "{count}。",
			operationId = "h5app.wxapp.article.praise.num",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（空白 → 400；**0 → 422**；非数字按原串查询）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（双源兜底；均无效 → 400）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={count}。失败：data.status_code=422（path=0）或 400（path 空白/company 无效），同文案「参数错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticlePraiseNumSuccessEnvelopeDoc.class,
													CompanysArticlePraiseNumParamFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有计数",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":3}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "无计数（count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":0}}"),
									@ExampleObject(
											name = "fail-zero-id",
											summary = "path=0（**嵌入 422**）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 空白/company 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器匿名解析全失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/praise/num/{article_id}", name = "文章点赞数")
	public ResponseEntity<ApiResult<Map<String, Object>>> articlePraiseNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleId,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdParam) {
		long companyId = resolveMergedCompanyId(request, companyIdParam);
		Map<String, Object> data = articleListQueryService.articlePraiseNum(companyId, articleId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "文章栏目",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：匿名 company_id 解析链全失败或 H5_COMPANY_ID 缺失/非数字/≤0 "
					+ "→ 真实 401 Dingo 401001（unauthorized=true）。category_type 缺省 bring（trim 空白同）；语言=RequestLang"
					+ "Tag（Accept-Language）。**data 直接为树节点数组**：本租户+类型过滤（上限 1000 行；sort DESC → created ASC → cate"
					+ "gory_id ASC）；节点基础 8 键 + level 恒写入 + category_name_lang 条件键 + children 条件键（顶层恒有可 []；非顶层仅有"
					+ "子级才出现；自引用 ref）。category_name 请求语言译文覆盖。只读无业务失败分支。",
			operationId = "h5app.wxapp.article.category",
			parameters = {
				@Parameter(name = "category_type", in = ParameterIn.QUERY,
						description = "栏目类型（缺省 bring；trim 空白同）", example = "bring", schema = @Schema(type = "string", defaultValue = "bring")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名解析第一优先）", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（匿名解析第三优先）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=栏目树数组（节点 11 键上限）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticleCategorySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（顶层节点 children=[]；category_name_lang 条件键本例无）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":1,\"company_id\":1,\"catego"
					+ "ry_name\":\"帮助中心\",\"parent_id\":0,\"category_level\":1,\"path\":\"0-1\",\"sort\":0,\"ca"
					+ "tegory_type\":\"bring\",\"level\":0,\"children\":[]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无栏目（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/category", name = "文章栏目")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "category_type", required = false) String categoryType) {
		long companyId = requirePositiveH5CompanyId(request);
		String trimmedCategoryType = categoryType == null ? "" : categoryType.trim();
		String normalizedType = StringUtils.hasText(trimmedCategoryType) ? trimmedCategoryType : "bring";
		String requestLang = RequestLangTag.current(langueProperties);
		List<Map<String, Object>> tree =
				articleCategoryQueryService.getCategory(companyId, normalizedType, requestLang, true);
		return ResponseEntity.ok(ApiResult.ok(tree));
	}

	private static Long parsePositiveCompanyIdOrNull(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? Long.valueOf(v) : null;
		}
		if (value instanceof String s) {
			return parsePositiveCompanyIdOrNull(s);
		}
		return null;
	}

	private static Long parsePositiveCompanyIdOrNull(String raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return null;
		}
		try {
			long v = Long.parseLong(t);
			return v > 0 ? Long.valueOf(v) : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long resolveMergedCompanyId(HttpServletRequest request, String companyIdQueryParam) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		Long fromAuth = parsePositiveCompanyIdOrNull(attr);
		if (fromAuth != null) {
			return fromAuth.longValue();
		}
		Long fromParam = parsePositiveCompanyIdOrNull(companyIdQueryParam);
		if (fromParam != null) {
			return fromParam.longValue();
		}
		throw new BadRequestException("参数错误");
	}

	private static long resolveMergedUserId(HttpServletRequest request, String userIdQueryParam) {
		long fromClaims = parseH5UserIdForArticleList(request);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		Long fromParam = parsePositiveCompanyIdOrNull(userIdQueryParam);
		if (fromParam != null) {
			return fromParam.longValue();
		}
		throw new BadRequestException("参数错误");
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}

	@Operation(
			summary = "文章省份",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参。**da"
					+ "ta 直接为省对象数组**：本租户文章 regions_id 分组 → 每行 JSON 数组首元素（动态省对象；空白/非法跳过；无 → []）。与列表 province_lis"
					+ "t 同源。只读无业务失败分支。",
			operationId = "h5app.wxapp.article.province",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名解析第一优先）", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（匿名解析第三优先）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=省对象数组（无 → []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticleProvinceSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无文章省份（data=[]；省对象为 regions_id 首元素动态结构）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/province", name = "文章省份")
	public ResponseEntity<ApiResult<List<Object>>> getAllProvince(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		List<Object> data = articleListQueryService.getAllProvince(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@FrontAuth
	@Operation(
			summary = "文章点赞",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（H5 Bearer JWT 必需，沿用分组默认 FrontToken；拦截器 40"
					+ "1 Dingo 401001 / 403 disabled 403001）。company_id/user_id 双源（JWT 优先 → query；均无效 → 嵌入 400 "
					+ "参数错误）。path article_id ≥1 整数（否则 400 参数错误）。守卫：本租户无文章行 → 422 文章不存在。**GET 但副作用为点赞切换**：已赞 → H"
					+ "INCRBY articlePraise:{companyId} -1 + 删 articlePraiseUser 标记（status=false，计数无下限可为负）；未赞 →"
					+ " +1 + 写时间戳（status=true）。成功 data 恒 2 键 {count,status}。",
			operationId = "h5app.wxapp.article.praise",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（≥1 整数；否则 400 参数错误）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（JWT 优先；均无效 → 400）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "user_id", in = ParameterIn.QUERY,
						description = "用户 id（JWT 优先；均无效 → 400）", example = "1001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={count,status}（切换后）。失败：data.status_code=422（文章不存在）或 400（参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticlePraiseSuccessEnvelopeDoc.class,
													CompanysArticlePraiseBizFailEnvelopeDoc.class,
													CompanysArticlePraiseParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-praise",
											summary = "点赞（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":1,\"status\":true}}"),
									@ExampleObject(
											name = "success-cancel",
											summary = "取消点赞（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":0,\"status\":false}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "文章不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"文章不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path/id 双源非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器）：JWT 缺失/无效 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/praise/{article_id}", name = "文章点赞")
	public ResponseEntity<ApiResult<Map<String, Object>>> articlePraise(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdParam,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam) {
		if (articleIdRaw == null) {
			throw new BadRequestException("参数错误");
		}
		String t = articleIdRaw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new BadRequestException("参数错误");
		}
		long articleId;
		try {
			articleId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
		if (articleId < 1L) {
			throw new BadRequestException("参数错误");
		}
		long companyId = resolveMergedCompanyId(request, companyIdParam);
		long userId = resolveMergedUserId(request, userIdParam);
		Map<String, Object> data = articleListQueryService.articlePraise(companyId, articleId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@FrontAuth
	@Operation(
			summary = "文章点赞校验",
			description =
					"鉴权面 front：方法级 @FrontAuth（JWT 必需，沿用分组默认 FrontToken；拦截器 401 Dingo 401001 / 403 disabled 40"
					+ "3001）。company_id/user_id 双源（JWT 优先 → query；均无效/≤0 → 嵌入 400 参数错误）。path article_id 空白/0 → "
					+ "400；**非数字不拦截**（trim 原串作 Redis hash key）。只读 HGET articlePraiseUser:{companyId}:{article_i"
					+ "d} field=user_id；**不校验文章存在**（无 422）。成功 data 恒 1 键 {status}。",
			operationId = "h5app.wxapp.article.praise.check",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（空白/0 → 400；非数字按原串查询）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（JWT 优先；均无效 → 400）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "user_id", in = ParameterIn.QUERY,
						description = "用户 id（JWT 优先；均无效 → 400）", example = "1001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status}。失败：data.status_code=400（参数错误）。无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticlePraiseCheckSuccessEnvelopeDoc.class,
													CompanysArticlePraiseCheckParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "未赞（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "success-praised",
											summary = "已赞（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path/id 双源非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器）：JWT 缺失/无效 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/praise/check/{article_id}", name = "文章点赞校验")
	public ResponseEntity<ApiResult<Map<String, Object>>> articlePraiseCheck(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdParam,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam) {
		if (articleIdRaw == null) {
			throw new BadRequestException("参数错误");
		}
		String articleIdPath = articleIdRaw.trim();
		if (articleIdPath.isEmpty()) {
			throw new BadRequestException("参数错误");
		}
		if ("0".equals(articleIdPath)) throw new BadRequestException("参数错误");
		long companyId = resolveMergedCompanyId(request, companyIdParam);
		long userId = resolveMergedUserId(request, userIdParam);
		Map<String, Object> data =
				articleDetailQueryService.articlePraiseCheck(companyId, articleIdPath, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@FrontAuth
	@Operation(
			summary = "批量点赞状态",
			description =
					"鉴权面 front：方法级 @FrontAuth（JWT 必需，沿用分组默认 FrontToken；拦截器 401 Dingo 401001 / 403 disabled 40"
					+ "3001）；H5_COMPANY_ID 缺陷 → 401。article_ids 多值（trim/Long.parseLong 归一，非法元素跳过；**全空/全非法 → dat"
					+ "a=[]** 不报错）。JWT user_id>0 → 单元附加 status；匿名 → 仅 count。**data 为动态 id 键 map**：{归一化 id 串: {c"
					+ "ount[,status]}}（count=HGET articlePraise；status=HGET articlePraiseUser）。只读；service 内 com"
					+ "panyId≤0/参数不一致守卫在本路径不可达（controller 已前置）。",
			operationId = "h5app.wxapp.article.praises.getcountresult",
			parameters = {
				@Parameter(name = "article_ids", in = ParameterIn.QUERY,
						description = "文章 id 多值（article_ids=1&article_ids=2 或逗号；非法元素跳过；全空 → data=[]）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=动态 id 键 map（{count[,status]}）或 []。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticlePraiseBatchSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录用户（单元含 status；键为归一化 id 串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"1\":{\"count\":2,\"status\":false},\"2\":{\"count\":0,\"status\":true}}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名（单元仅 count）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"1\":{\"count\":2}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无有效 id（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/praises/getcountresult", name = "批量点赞状态")
	public ResponseEntity<ApiResult<Object>> getArticlePraiseData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "article_ids", required = false) String[] articleIdsParam) {
		long companyId = requirePositiveH5CompanyId(request);
		long parsedUserId = parseH5UserIdForArticleList(request);
		boolean includeUserStatus = parsedUserId > 0L;
		long userId = includeUserStatus ? parsedUserId : 0L;
		List<String> ids = parseArticleIdsForPraiseBatch(articleIdsParam);
		if (ids.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		Map<String, Object> data =
				articleListQueryService.getArticlePraiseResult(
						companyId, ids, includeUserStatus, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取文章列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺失/非数字/≤0 → 401 Dingo 401001。JWT"
					+ " user_id 宽松解析（匿名 0 → isPraise 恒 false）。恒过滤 release_status=true + article_type（缺省 general"
					+ "）；category_id 非空白非数字 → 嵌入 400 参数错误；province/city/area trim 精确过滤；article_id 多值（非法元素跳过）；ti"
					+ "tle 先语言表 contains（命中与 article_id 并集 IN），否则 escapeLike contains LIKE。page/pageSize ≤0 → 1"
					+ "/100。排序 sort ASC + release_time DESC。data 恒 3 键 {total_count,list,province_list}；行 35 键上"
					+ "限（24 基础〔**content 恒空串**〕+ 8 个 *_lang 条件键 + bring 类型 articleFocusNum/articlePraiseNum/isP"
					+ "raise 3 条件键）；province_list=regions_id 首元素聚合。只读。同方法别名 /usermanagement（@FrontAuth 需登录）共享内部"
					+ "实现，本条仅覆盖 /management。",
			operationId = "h5app.wxapp.article.management",
			parameters = {
				@Parameter(name = "title", in = ParameterIn.QUERY,
						description = "标题搜索（先语言表 contains，否则 LIKE %name%；与 article_id 并集）", example = "示例", schema = @Schema(type = "string")),
				@Parameter(name = "article_id", in = ParameterIn.QUERY,
						description = "文章 id 多值（非法元素跳过；全非法视为未提供）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "article_type", in = ParameterIn.QUERY,
						description = "文章类型（缺省 general；bring 行附加关注/点赞键）", example = "general", schema = @Schema(type = "string", defaultValue = "general")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 100；≤0 → 100）", example = "100", schema = @Schema(type = "integer", defaultValue = "100")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；≤0 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "category_id", in = ParameterIn.QUERY,
						description = "栏目 id（非空白非数字 → 400 参数错误）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "province", in = ParameterIn.QUERY,
						description = "省精确过滤（trim 非空才生效）", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = ParameterIn.QUERY,
						description = "市精确过滤", schema = @Schema(type = "string")),
				@Parameter(name = "area", in = ParameterIn.QUERY,
						description = "区精确过滤", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list,province_list}（行 35 键上限）。失败：data.status_code=400（参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleListSuccessEnvelopeDoc.class,
													CompanysArticleListParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（24 键 general 行；*_lang 与 bring 条件键本例无）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"article_id\":"
					+ "1,\"company_id\":1,\"title\":\"示例文章\",\"summary\":null,\"content\":\"\",\"sort\":0,\"ima"
					+ "ge_url\":null,\"share_image_url\":null,\"created\":1767225600,\"updated\":null,\"author"
					+ "\":null,\"operator_id\":null,\"release_status\":true,\"release_time\":1767225600,\"artic"
					+ "le_type\":\"general\",\"distributor_id\":0,\"head_portrait\":null,\"province\":null,\"ci"
					+ "ty\":null,\"area\":null,\"regions\":[],\"regions_id\":[],\"category_id\":null,\"is_ai\":"
					+ "false}],\"province_list\":[]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]，province_list 仍可非空）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"province_list\":[]}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "category_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/management", name = "获取文章列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "title", required = false) String title,
			@Parameter(hidden = true) @RequestParam(value = "article_id", required = false) String[] articleIdParams,
			@Parameter(hidden = true) @RequestParam(value = "article_type", required = false, defaultValue = "general") String articleType,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "100") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "category_id", required = false) String categoryIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "province", required = false) String province,
			@Parameter(hidden = true) @RequestParam(value = "city", required = false) String city,
			@Parameter(hidden = true) @RequestParam(value = "area", required = false) String area) {
		return listDataArticleInternal(
				request,
				title,
				articleIdParams,
				articleType,
				pageSize,
				page,
				categoryIdRaw,
				province,
				city,
				area);
	}

	@FrontAuth
	@Operation(
			summary = "获取文章列表（需登录）",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（H5 Bearer JWT 必需，沿用分组默认 FrontToken；拦截器 40"
					+ "1 Dingo 401001 / 403 disabled 403001）；H5_COMPANY_ID 缺陷 → 401。与 /management 共享 listDataAr"
					+ "ticleInternal（参数/过滤/响应完全同源）：恒过滤 release_status=true + article_type（缺省 general）；category_"
					+ "id 非数字 → 嵌入 400 参数错误；title 语言表 contains 与 article_id 并集，否则 LIKE；page/pageSize ≤0 → 1/100"
					+ "；sort ASC + release_time DESC。data 恒 3 键 {total_count,list,province_list}；行 35 键上限（schem"
					+ "a 复用 CompanysArticleListRow）。登录用户 bring 行 isPraise 实算。只读。",
			operationId = "h5app.wxapp.article.usermanagement",
			parameters = {
				@Parameter(name = "title", in = ParameterIn.QUERY,
						description = "标题搜索（先语言表 contains，否则 LIKE；与 article_id 并集）", example = "示例", schema = @Schema(type = "string")),
				@Parameter(name = "article_id", in = ParameterIn.QUERY,
						description = "文章 id 多值（非法元素跳过）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "article_type", in = ParameterIn.QUERY,
						description = "文章类型（缺省 general；bring 行附加关注/点赞键）", example = "general", schema = @Schema(type = "string", defaultValue = "general")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 100；≤0 → 100）", example = "100", schema = @Schema(type = "integer", defaultValue = "100")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；≤0 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "category_id", in = ParameterIn.QUERY,
						description = "栏目 id（非空白非数字 → 400 参数错误）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "province", in = ParameterIn.QUERY,
						description = "省精确过滤", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = ParameterIn.QUERY,
						description = "市精确过滤", schema = @Schema(type = "string")),
				@Parameter(name = "area", in = ParameterIn.QUERY,
						description = "区精确过滤", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list,province_list}（行 35 键上限，schema 复用 /management）。失败：data.status_code=400（参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleListSuccessEnvelopeDoc.class,
													CompanysArticleListParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]；行键集见 CompanysArticleListRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"province_list\":[]}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "category_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/usermanagement", name = "获取文章列表（需登录）")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataArticleUserManagement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "title", required = false) String title,
			@Parameter(hidden = true) @RequestParam(value = "article_id", required = false) String[] articleIdParams,
			@Parameter(hidden = true) @RequestParam(value = "article_type", required = false, defaultValue = "general") String articleType,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "100") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "category_id", required = false) String categoryIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "province", required = false) String province,
			@Parameter(hidden = true) @RequestParam(value = "city", required = false) String city,
			@Parameter(hidden = true) @RequestParam(value = "area", required = false) String area) {
		return listDataArticleInternal(
				request,
				title,
				articleIdParams,
				articleType,
				pageSize,
				page,
				categoryIdRaw,
				province,
				city,
				area);
	}

	private ResponseEntity<ApiResult<Map<String, Object>>> listDataArticleInternal(
			HttpServletRequest request,
			String title,
			String[] articleIdParams,
			String articleType,
			int pageSize,
			int page,
			String categoryIdRaw,
			String province,
			String city,
			String area) {
		long companyId = requirePositiveH5CompanyId(request);
		long userIdForPraise = parseH5UserIdForArticleList(request);
		boolean titleSearchPresent = title != null && !title.isBlank();
		String titleNeedle = titleSearchPresent ? title.trim() : "";
		List<Long> requestedArticleIds = null;
		if (articleIdParams != null && articleIdParams.length > 0) {
			requestedArticleIds = new ArrayList<>();
			for (String s : articleIdParams) {
				if (s == null) {
					continue;
				}
				String t = s.trim();
				if (t.isEmpty()) {
					continue;
				}
				try {
					requestedArticleIds.add(Long.parseLong(t));
				} catch (NumberFormatException ignored) {
					// skip invalid id
				}
			}
			if (requestedArticleIds.isEmpty()) {
				requestedArticleIds = null;
			}
		}
		Long categoryIdOrNull = null;
		if (categoryIdRaw != null && !categoryIdRaw.isBlank()) {
			try {
				categoryIdOrNull = Long.parseLong(categoryIdRaw.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数错误");
			}
		}
		String provinceParam =
				province != null && StringUtils.hasText(province.trim()) ? province.trim() : null;
		String cityParam = city != null && StringUtils.hasText(city.trim()) ? city.trim() : null;
		String areaParam = area != null && StringUtils.hasText(area.trim()) ? area.trim() : null;
		int usePage = page <= 0 ? 1 : page;
		int usePageSize = pageSize <= 0 ? 100 : pageSize;
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				articleListQueryService.listDataArticle(
						companyId,
						userIdForPraise,
						titleSearchPresent,
						titleNeedle,
						requestedArticleIds,
						categoryIdOrNull,
						provinceParam,
						cityParam,
						areaParam,
						articleType,
						usePage,
						usePageSize,
						requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<String> parseArticleIdsForPraiseBatch(String[] articleIdsParam) {
		if (articleIdsParam == null || articleIdsParam.length == 0) {
			return Collections.emptyList();
		}
		List<String> ordered = new ArrayList<>();
		for (String s : articleIdsParam) {
			if (s == null) {
				continue;
			}
			String t = s.trim();
			if (t.isEmpty()) {
				continue;
			}
			try {
				long parsedLong = Long.parseLong(t);
				ordered.add(String.valueOf(parsedLong));
			} catch (NumberFormatException ignored) {
				// skip invalid id
			}
		}
		if (ordered.isEmpty()) {
			return Collections.emptyList();
		}
		return ordered;
	}

	private static long parseH5UserIdForArticleList(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claims)) {
			return 0L;
		}
		if (!claims.containsKey("user_id")) {
			return 0L;
		}
		Object v = claims.get("user_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return 0L;
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		String t = String.valueOf(v).trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "获取文章详情",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。JWT user_i"
					+ "d/woa_appid 宽松解析（匿名 0/空串）。path article_id 空白/0/非数字/<1 → **422 种草不存在**（文案原样，非「文章」）；**查无行不"
					+ "报错 → data=[]**。**详情不过滤 release_status**（未发布可查，与列表不同）；content 解码正文（列表恒空串）；author/head_por"
					+ "trait 空白回填运营账号（username 语言译文；头像无 → Integer 0）；8 个 *_lang 条件键；bring 类型：content 商品内容处理（woa"
					+ "_appid/userId 参与）+ articleFocusNum/articlePraiseNum/isPraise 3 条件键（35 键上限）。只读。同方法别名 /use"
					+ "rmanagement/{article_id}（@FrontAuth）共享内部实现，本条仅覆盖 /management/{article_id}。",
			operationId = "h5app.wxapp.article.management.detail",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（≥1 整数；否则 422 种草不存在；查无行 → data=[]）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情行 35 键上限或 []（查无行）。失败：data.status_code=422（种草不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleDetailSuccessEnvelopeDoc.class,
													CompanysArticleDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（关键字段截选；完整 35 键上限见 CompanysArticleDetailRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":1,\"company_id\":1,\"title\":\"示例文章\",\"content\":\"<p>正文</p>\",\"article_type\":\"general\",\"release_status\":true,\"is_ai\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无行（data=[] 不报错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path 非法（嵌入 422，文案原样）",
											value = "{\"data\":{\"message\":\"种草不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/management/{article_id}", name = "获取文章详情")
	public ResponseEntity<ApiResult<Object>> infoDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleId) {
		return infoDataArticleInternal(request, articleId);
	}

	@FrontAuth
	@Operation(
			summary = "获取文章详情（需登录）",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（JWT 必需，沿用分组默认 FrontToken；拦截器 401 Dingo 40"
					+ "1001 / 403 disabled 403001）；H5_COMPANY_ID 缺陷 → 401。与 /management/{article_id} 共享 infoDat"
					+ "aArticleInternal（1577 已穷尽）：path 空白/0/非数字/<1 → 422 种草不存在；查无行 → data=[]；详情不过滤 release_stat"
					+ "us；content 解码正文；author/head_portrait 运营账号回填（头像无 → Integer 0）；8 个 *_lang 条件键；bring 类型 con"
					+ "tent 商品处理 + 3 个 Redis 条件键（登录 isPraise 实算）。data 35 键上限（schema 复用）。只读。",
			operationId = "h5app.wxapp.article.usermanagement.detail",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 id（≥1 整数；否则 422 种草不存在；查无行 → data=[]）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情行 35 键上限或 []（schema 复用 /management/{article_id}）。失败：data.status_code=422（种草不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleDetailSuccessEnvelopeDoc.class,
													CompanysArticleDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "查无行（data=[] 不报错；命中行键集见 CompanysArticleDetailRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"种草不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/usermanagement/{article_id}", name = "获取文章详情（需登录）")
	public ResponseEntity<ApiResult<Object>> infoDataArticleUserManagement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleId) {
		return infoDataArticleInternal(request, articleId);
	}

	private static String resolveWoaAppidFromH5Claims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claims)) {
			return "";
		}
		Object v = claims.get("woa_appid");
		if (v == null) {
			return "";
		}
		return String.valueOf(v).trim();
	}

	private static void validateH5ArticleIdPathOrThrow(String articleIdRaw) {
		if (articleIdRaw == null) {
			throw new ResourceException("种草不存在");
		}
		String t = articleIdRaw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new ResourceException("种草不存在");
		}
		try {
			long id = Long.parseLong(t);
			if (id < 1L) {
				throw new ResourceException("种草不存在");
			}
		} catch (NumberFormatException e) {
			throw new ResourceException("种草不存在");
		}
	}

	private ResponseEntity<ApiResult<Object>> infoDataArticleInternal(
			HttpServletRequest request, String articleIdPath) {
		long companyId = requirePositiveH5CompanyId(request);
		validateH5ArticleIdPathOrThrow(articleIdPath);
		String woa = resolveWoaAppidFromH5Claims(request);
		long userId = parseH5UserIdForArticleList(request);
		String requestLang = RequestLangTag.current(langueProperties);
		Optional<Map<String, Object>> body =
				articleDetailQueryService.infoDataArticle(
						companyId, woa, articleIdPath, requestLang, userId);
		if (body.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(body.get()));
	}
}
