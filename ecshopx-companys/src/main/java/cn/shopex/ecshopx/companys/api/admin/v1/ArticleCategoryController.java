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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.companys.service.article.ArticleCategoryDeleteService;
import cn.shopex.ecshopx.companys.service.article.ArticleCategoryQueryService;
import cn.shopex.ecshopx.companys.service.article.ArticleCategoryTreeSaveService;
import cn.shopex.ecshopx.companys.service.article.ArticleCategoryUpdateService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleCategoryInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleCategoryUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleCategoryUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 文章栏目（管理端）", description = "文章栏目的创建、列表、详情、修改与删除")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("companysAdminV1ArticleCategory")
@RequestMapping("/api/v1/article/category")
public class ArticleCategoryController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ArticleCategoryTreeSaveService articleCategoryTreeSaveService;
	private final ArticleCategoryUpdateService articleCategoryUpdateService;
	private final ArticleCategoryQueryService articleCategoryQueryService;
	private final ArticleCategoryDeleteService articleCategoryDeleteService;
	private final LangueProperties langueProperties;

	public ArticleCategoryController(
			ArticleCategoryTreeSaveService articleCategoryTreeSaveService,
			ArticleCategoryUpdateService articleCategoryUpdateService,
			ArticleCategoryQueryService articleCategoryQueryService,
			ArticleCategoryDeleteService articleCategoryDeleteService,
			LangueProperties langueProperties) {
		this.articleCategoryTreeSaveService = articleCategoryTreeSaveService;
		this.articleCategoryUpdateService = articleCategoryUpdateService;
		this.articleCategoryQueryService = articleCategoryQueryService;
		this.articleCategoryDeleteService = articleCategoryDeleteService;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "article.create.category")
	@PostMapping(name = "创建文章栏目")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		if (body == null || !body.containsKey("form") || body.get("form") == null) {
			throw new BadRequestException("请求体 form 无效或缺失");
		}
		articleCategoryTreeSaveService.saveArticleCategory(body.get("form"), companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	@Activated(routeAlias = "article.list.category")
	@GetMapping(name = "获取文章栏目列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getCategory(
			HttpServletRequest request,
			@RequestParam(value = "category_type", required = false) String categoryType) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String raw = categoryType == null ? "" : categoryType.trim();
		String normalizedType = StringUtils.hasText(raw) ? raw : "bring";
		String requestLang = RequestLangTag.current(langueProperties);
		List<Map<String, Object>> tree =
				articleCategoryQueryService.getCategory(companyId, normalizedType, requestLang, true);
		return ResponseEntity.ok(ApiResult.ok(tree));
	}

	@Operation(
			summary = "获取单条文章栏目",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**路径 category_id 被声明但忽略**：实际返回按 category_type"
							+ "（trim 非空生效，缺省 bring）过滤的**整棵栏目树数组**（company 维度，单页最多 1000 行）。"
							+ " 节点 9 键 + 条件 category_name_lang（语言→译名映射，有多语言行才出现）+ 条件 children"
							+ "（根恒有可 []，非根仅有子时出现；同构 ref）；category_name 按请求语言翻译覆盖；"
							+ "排序 sort 倒序→created 升序→category_id 升序；无匹配 data=[]。只读无副作用。",
			operationId = "article.info.category")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=栏目树数组（节点见"
								+ " CompanysArticleCategoryNode）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticleCategoryInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两级栏目树（含多语言与 children）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":5,"
															+ "\"company_id\":1,\"category_name\":\"行业新闻\",\"parent_id\":0,"
															+ "\"category_level\":1,\"path\":\"0\",\"sort\":0,"
															+ "\"category_type\":\"bring\",\"level\":0,"
															+ "\"category_name_lang\":{\"zh-CN\":\"行业新闻\",\"en-US\":\"Industry News\"},"
															+ "\"children\":[{\"category_id\":6,\"company_id\":1,"
															+ "\"category_name\":\"公司动态\",\"parent_id\":5,"
															+ "\"category_level\":2,\"path\":\"0,5\",\"sort\":0,"
															+ "\"category_type\":\"bring\",\"level\":1}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配类型",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.info.category】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.info.category")
	@GetMapping(value = "/{category_id}", name = "获取单条文章栏目")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "栏目 id（**声明但忽略**：实际返回整棵类型树）", example = "5")
					@PathVariable("category_id") String categoryId,
			@Parameter(description = "栏目类型（trim 非空生效，缺省 bring）", example = "bring")
					@RequestParam(value = "category_type", required = false) String categoryType) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String raw = categoryType == null ? "" : categoryType.trim();
		String normalizedType = StringUtils.hasText(raw) ? raw : "bring";
		String requestLang = RequestLangTag.current(langueProperties);
		List<Map<String, Object>> tree =
				articleCategoryQueryService.getCategory(companyId, normalizedType, requestLang, true);
		return ResponseEntity.ok(ApiResult.ok(tree));
	}

	@Operation(
			summary = "更新单条文章栏目",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：**全部 query 参数并入 merged，body 同名键覆盖**（不限 JSON）。"
							+ " 路径 category_id：空白/非数字/≤0/超 int 或查无均报「未查询到更新数据」（HTTP 200+422）。"
							+ " 8 键白名单逐键**差异比较才更新**：category_name（trim 有效值）/parent_id（数字，"
							+ "不校验父存在/环路）/category_level/path/sort（Boolean→1/0、BigDecimal 向下取整、"
							+ "0x/非数字/Map/List 报「排序必须为数字类型」）/created/updated（Unix 秒可直写，"
							+ "非法报「{key} 格式错误」）/category_type。"
							+ " country_code 选择语言：**非默认语言时 category_name 不写主表**、译名写多语言表"
							+ "（响应 category_name 为主表旧值）。"
							+ " 副作用（@Transactional）：有列变更才 UPDATE（0 行报未查询到更新数据）；"
							+ "非默认语言写 companys_article_category 多语言行。成功 data=栏目 10 键。",
			operationId = "article.update.category",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"更新字段（8 白名单键均可选 + country_code；全部 query 参数并入、body 覆盖；"
											+ "非默认语言 category_name 仅写多语言表）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysArticleCategoryUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update-name-sort",
														summary = "改名称与排序",
														value = "{\"category_name\":\"行业新闻\",\"sort\":10}"),
												@ExampleObject(
														name = "update-lang",
														summary = "英文译名（主表名称不变）",
														value =
																"{\"category_name\":\"Industry News\",\"country_code\":\"en-US\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=栏目 10 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（未查询到更新数据 / parent_id 格式错误 /"
								+ " category_level 格式错误 / created 格式错误 / updated 格式错误 / 排序必须为数字类型）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleCategoryUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 10 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":5,"
															+ "\"company_id\":1,\"category_name\":\"行业新闻\",\"parent_id\":0,"
															+ "\"category_level\":1,\"category_type\":\"bring\",\"path\":\"0\","
															+ "\"sort\":10,\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 非数字",
											value = "{\"data\":{\"message\":\"排序必须为数字类型\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.update.category】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.update.category")
	@PutMapping(value = "/{category_id}", name = "更新单条文章栏目")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "栏目 id（trim 解析 Long，1..int 上限；空白/非数字/≤0/超 int/查无均报「未查询到更新数据」HTTP 200+422）",
					required = true, example = "5")
					@PathVariable("category_id") String categoryId,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			merged.put(name, request.getParameter(name));
		}
		if (body != null) {
			merged.putAll(body);
		}
		String requestLang = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> data =
				articleCategoryUpdateService.updateCategory(categoryId, merged, companyId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除文章栏目",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/空「未登录」、company_id 缺失/≤0/非数字"
							+ "「无权访问该API,非法访问！」——均经 unauthorized=true 包装为 401001，原文案不透出）。"
							+ " 路径 category_id：空白/非数字/＜1 报「删除分类出错」（HTTP 200+422；"
							+ "构造时带 errors.category_id=[validation.required|integer|min.numeric]，"
							+ "**全局处理器仅输出 message/status_code，errors 键不透出**）。"
							+ " 副作用（@Transactional）：删除本公司该栏目（**查无幂等成功**）+ 按配置语言列表删除多语言行；"
							+ "**全局存在子节点探测**（不限公司）命中时再删本公司直接子栏目及其多语言行"
							+ "（子行 category_id 为空报「文章栏目数据异常：子节点 category_id 为空」422 回滚）。"
							+ "成功 HTTP 200 **空响应体**（ResponseEntity<Void>，无 ApiResult 包装）。",
			operationId = "article.delete.category")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：空响应体（无 JSON 内容，含查无幂等）；参数/业务失败走 HTTP 200 Dingo 信封："
								+ "data.status_code=422（删除分类出错 / 文章栏目数据异常：子节点 category_id 为空）。",
				content = {
					@Content,
					@Content(
							mediaType = "application/json",
							schema = @Schema(implementation = CompanysBizFailEnvelopeDoc.class),
							examples = {
								@ExampleObject(
										name = "fail-param",
										summary = "category_id 空白/非数字/＜1（HTTP 仍 200，data.status_code=422；errors 不透出）",
										value = "{\"data\":{\"message\":\"删除分类出错\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-child",
										summary = "子节点数据异常",
										value =
												"{\"data\":{\"message\":\"文章栏目数据异常：子节点 category_id 为空\",\"status_code\":422}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录/公司信息非法（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.delete.category】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.delete.category")
	@DeleteMapping(value = "/{category_id}", name = "删除文章栏目")
	public ResponseEntity<Void> deleteCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "栏目 id（trim 解析 Long ≥1；空白/非数字/＜1 报「删除分类出错」HTTP 200+422；查无幂等成功）",
					required = true, example = "5")
					@PathVariable("category_id") String categoryIdPath) {
		String p = categoryIdPath == null ? "" : categoryIdPath.trim();
		if (p.isEmpty()) {
			throw new BadRequestException(
					"删除分类出错", Map.of("category_id", List.of("validation.required")));
		}
		long v;
		try {
			v = Long.parseLong(p);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					"删除分类出错", Map.of("category_id", List.of("validation.integer")));
		}
		if (v < 1L) {
			throw new BadRequestException(
					"删除分类出错", Map.of("category_id", List.of("validation.min.numeric")));
		}
		long companyId = readCompanyIdFromOperatorJwt(request);
		articleCategoryDeleteService.deleteCategory(v, companyId);
		return ResponseEntity.ok().build();
	}
}
