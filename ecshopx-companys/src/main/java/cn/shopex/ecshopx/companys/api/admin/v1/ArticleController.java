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
import cn.shopex.ecshopx.companys.service.article.ArticleCreateService;
import cn.shopex.ecshopx.companys.service.article.ArticleDeleteService;
import cn.shopex.ecshopx.companys.service.article.ArticleDetailQueryService;
import cn.shopex.ecshopx.companys.service.article.ArticleListQueryService;
import cn.shopex.ecshopx.companys.service.article.ArticleUpdateService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleStatusSortBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleStatusSortSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysArticleUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 文章（管理端）", description = "文章的创建、列表、详情、修改、批量改发布状态/排序与删除")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("companysAdminV1Article")
@RequestMapping("/api/v1/article")
public class ArticleController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ArticleCreateService articleCreateService;
	private final ArticleUpdateService articleUpdateService;
	private final ArticleListQueryService articleListQueryService;
	private final ArticleDetailQueryService articleDetailQueryService;
	private final ArticleDeleteService articleDeleteService;
	private final LangueProperties langueProperties;

	public ArticleController(
			ArticleCreateService articleCreateService,
			ArticleUpdateService articleUpdateService,
			ArticleListQueryService articleListQueryService,
			ArticleDetailQueryService articleDetailQueryService,
			ArticleDeleteService articleDeleteService,
			LangueProperties langueProperties) {
		this.articleCreateService = articleCreateService;
		this.articleUpdateService = articleUpdateService;
		this.articleListQueryService = articleListQueryService;
		this.articleDetailQueryService = articleDetailQueryService;
		this.articleDeleteService = articleDeleteService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "创建文章",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 与 operator_id 均取自 JWT，"
							+ "缺失/≤0/非数字经 unauthorized=true 包装为 401001）。"
							+ " @FlexibleBody required=true：JSON / form-urlencoded / multipart 均可；"
							+ "空体报「请求体不能为空」（HTTP 200+422）；JSON 语法错误 HTTP 500。"
							+ " 13 键白名单 + body 直读 distributor_id（缺省 0）；created/updated 服务端当前秒；"
							+ "article_id/is_ai 不可传（自增/false）。"
							+ " 校验顺序：content 缺失或空 → 「文章内容不能为空」；白名单值全空（防御分支，content 必填后不可达）→"
							+ " 「文章编辑出错」；category_id 空/0 → 「文章栏目必填」；title 空/0 → 「文章标题必填」；"
							+ "「文章内容必填」分支同样不可达。均 HTTP 200+422。"
							+ " category_id/distributor_id/sort 非数字字符串 NumberFormatException 未捕获 → HTTP 500。"
							+ " article_type=bring（忽略大小写）且 regions_id+regions 同传时按 regions 前 3 项回填 province/city/area。"
							+ " release_status 键出现才处理：null/false/数值 0/空白/\"false\"→false 且 release_time=0；"
							+ "其余（含字符串 \"0\"）→true 且 release_time=当前秒；缺省 true、release_time null。"
							+ " 语言：body country_code 优先，缺省 query country_code/Accept-Language/默认语言；"
							+ "**非默认语言时 title/summary/content/author/province/city/area/regions 不写主表**（响应为 null/[]），"
							+ "译值写 companys_article 多语言表。"
							+ " 副作用（@Transactional）：INSERT companys_article（≠1 行报「文章保存失败」）；"
							+ "8 个多语言字段有效值**不分语言**写 outside_item_multi_lang_mod_lang_{语言} 分表"
							+ "（分表缺失 → HTTP 500 且事务回滚）。成功 data=新建文章 24 键（content/regions JSON 解码）。",
			operationId = "article.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建文章请求体（13 白名单键 + distributor_id + country_code；JSON / form / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysArticleCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-general",
															summary = "创建普通文章（content/category_id/title 必填）",
															value =
																	"{\"title\":\"双十一活动指南\",\"content\":\"<p>活动时间与参与方式一览</p>\",\"category_id\":5,\"summary\":\"活动时间与参与方式一览\",\"author\":\"运营小编\",\"sort\":10,\"article_type\":\"general\",\"release_status\":true,\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\",\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\",\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\",\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],\"regions_id\":[\"310000\",\"310100\",\"310115\"],\"distributor_id\":0,\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=新建文章 24 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（请求体不能为空 / 文章内容不能为空 /"
								+ " 文章栏目必填 / 文章标题必填 / 文章保存失败 / 文章内容格式错误 / 地区数据格式错误 /"
								+ " 地区编号格式错误 / 多语言字段序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认语言创建成功（data 24 键全量，content 解码还原）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":5,\"company_id\":1,"
															+ "\"title\":\"双十一活动指南\",\"summary\":\"活动时间与参与方式一览\","
															+ "\"content\":\"<p>活动时间与参与方式一览</p>\",\"sort\":10,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"author\":\"运营小编\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700000000,"
															+ "\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false}}"),
									@ExampleObject(
											name = "success-nondefault-lang",
											summary = "非默认语言（country_code=en-CN）创建：8 个多语言字段不写主表，响应 null/[]",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":6,\"company_id\":1,"
															+ "\"title\":null,\"summary\":null,\"content\":null,\"sort\":10,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"author\":null,"
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700000000,"
															+ "\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":null,\"city\":null,\"area\":null,"
															+ "\"regions\":[],\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false}}"),
									@ExampleObject(
											name = "fail-no-content",
											summary = "content 缺失/空（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"文章内容不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-category",
											summary = "category_id 空/0",
											value = "{\"data\":{\"message\":\"文章栏目必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-title",
											summary = "title 空/0",
											value = "{\"data\":{\"message\":\"文章标题必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty-body",
											summary = "空请求体（FlexibleBody required=true）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT company_id/operator_id 异常经 unauthorized=true"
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.create】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")。"
								+ "本方法可达路径：category_id/distributor_id 非数字字符串、sort 非数字（NumberFormatException）；"
								+ "JSON body 语法错误（required=true 抛出）；多语言分表缺失（INSERT DataAccessException，事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常（如 category_id=\"abc\"）",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.create")
	@PostMapping(value = "/management", name = "创建文章")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long operatorId = readOperatorIdFromOperatorJwt(request);
		String requestLang = RequestCountryCode.resolve(langueProperties, body);
		Map<String, Object> data = articleCreateService.create(body, companyId, operatorId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static long readOperatorIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("operator_id");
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

	@Operation(
			summary = "更新文章",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 与 operator_id 取自 JWT，"
							+ "缺失/异常经 unauthorized=true 包装为 401001）。双通道：**全部 query 参数并入 merged，body 同名键覆盖**；"
							+ "@FlexibleBody required=false（空体可，但 content 必填校验仍生效）。"
							+ " 路径 article_id：trim 解析 Long 且 1..int 上限；空白/非数字/≤0/超 int/查无（含跨公司）均报"
							+ "「未查询到更新数据」（HTTP 200+422）。"
							+ " 13 键白名单；content 缺失或空报「文章内容不能为空」；白名单值全空报「文章编辑出错」（防御分支，content 必填后不可达）。"
							+ " 逐键**有效值 + 差异比较才更新**：文本键（title/author/summary/image_url/share_image_url/article_type/head_portrait）"
							+ "仅非空字符串且非 \"0\" 生效（数值被忽略）；sort/category_id 需 Boolean true/非 0 数值/非 0 数字字符串（非数字静默忽略，无法置 0）；"
							+ "regions/regions_id 非空结构才 JSON 序列化比较；release_status 键出现即处理（null/false/数值 0/空白/\"false\"→false 且"
							+ " release_time=0；其余含字符串 \"0\"→true 且 release_time=当前秒）。"
							+ " regions_id+regions 同传时按 regions 前 3 项回填 province/city/area（**不限 bring**）；regions 恰 2 项时 area 置空串。"
							+ " distributor_id/created/updated/is_ai 不可更新。"
							+ " 语言：merged country_code 优先（body 覆盖 query），缺省 Accept-Language/默认语言；"
							+ "**非默认语言时 title/summary/content/author/province/city/area/regions 不写主表**（响应为旧值），译值写多语言表。"
							+ " 副作用（@Transactional）：有列变更才 UPDATE（0 行报未查询到更新数据）并刷新 updated；"
							+ "8 个多语言字段有效值不分语言写 outside_item_multi_lang_mod_lang_{语言} 分表（updateLangData 先删后插；"
							+ "分表缺失 INSERT 异常 → HTTP 500 且回滚）。成功 data=更新后文章 24 键。",
			operationId = "article.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新文章请求体（13 白名单键 + country_code；content 必填；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysArticleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-general",
															summary = "更新标题与正文（content 必填；其余键有效值才更新）",
															value =
																	"{\"title\":\"双十一活动指南（修订版）\",\"content\":\"<p>活动时间与参与方式一览（修订版）</p>\",\"summary\":\"活动时间与参与方式一览\",\"author\":\"运营小编\",\"sort\":10,\"article_type\":\"general\",\"release_status\":true,\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\",\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\",\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\",\"category_id\":5,\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],\"regions_id\":[\"310000\",\"310100\",\"310115\"],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=更新后文章 24 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（未查询到更新数据 / 文章内容不能为空 /"
								+ " 文章内容格式错误 / 地区数据格式错误 / 地区编号格式错误 / 多语言字段序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 24 键全量，content 解码还原）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":5,\"company_id\":1,"
															+ "\"title\":\"双十一活动指南（修订版）\",\"summary\":\"活动时间与参与方式一览\","
															+ "\"content\":\"<p>活动时间与参与方式一览（修订版）</p>\",\"sort\":10,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"author\":\"运营小编\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700086400,"
															+ "\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无/跨公司（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-content",
											summary = "content 缺失/空",
											value = "{\"data\":{\"message\":\"文章内容不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT company_id/operator_id 异常经 unauthorized=true"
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")。"
								+ "本方法可达路径：JSON body 语法错误（无 Content-Type 时按 form 解析不抛）；多语言分表缺失"
								+ "（updateLangData INSERT DataAccessException，事务回滚）；数据库不可用。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.update")
	@PutMapping(value = "/management/{article_id}", name = "更新文章")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "文章 id（trim 解析 Long，1..int 上限；空白/非数字/≤0/超 int/查无均报「未查询到更新数据」HTTP 200+422）",
					required = true,
					example = "5")
			@PathVariable("article_id") String articleId,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long operatorId = readOperatorIdFromOperatorJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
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
				articleUpdateService.updateDataArticle(articleId, merged, companyId, operatorId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除文章",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 取自 JWT，缺失/异常经"
							+ " unauthorized=true 包装为 401001）。路径 article_id：trim 解析 Long，空白/非数字/≤0 报"
							+ "「删除的数据不存在」（HTTP 200+422）。按 company_id+article_id 定位（主键唯一，500/页循环为防御写法）。"
							+ " **不幂等**：删除 0 行（查无/跨公司）同样报「删除的数据不存在」。"
							+ " 副作用（@Transactional）：先对配置的全部语言（langue.list）逐个 DELETE"
							+ " outside_item_multi_lang_mod_lang_{语言} 分表中该文章多语言行（分表缺失静默忽略），"
							+ "再 DELETE companys_article 主表行。成功 data={status:true}（布尔）。",
			operationId = "article.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（删除的数据不存在：id 非法/查无/跨公司/0 行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无/跨公司（HTTP 仍 200，data.status_code=422；不幂等）",
											value = "{\"data\":{\"message\":\"删除的数据不存在\",\"status_code\":422}}")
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用；多语言分表缺失被静默忽略，不会 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.delete")
	@DeleteMapping(value = "/management/{article_id}", name = "删除文章")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "文章 id（trim 解析 Long；空白/非数字/≤0 报「删除的数据不存在」HTTP 200+422；查无/跨公司同样报错，不幂等）",
					required = true,
					example = "5")
			@PathVariable("article_id") String articleId) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		articleDeleteService.deleteDataArticle(articleId, companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取文章列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）；company_id 取自 JWT，请求不可覆盖；authorizer_appid 读取后在服务端**被忽略**。"
							+ " 语言：query country_code 优先，缺省 Accept-Language 首标签，非法回落默认语言（CountryCodeLocaleFilter）。"
							+ " 过滤：distributor_id=0（缺省/非法归 0）匹配总部文章（distributor_id=0 或 NULL），否则精确匹配；"
							+ "article_type 精确匹配（缺省 general，空串原样匹配）；release_status **仅 query 键出现才过滤**，"
							+ "trim=\"2\" 表示不过滤（全部），空串/\"0\"→false，其余→true；title trim 非空时先查请求语言多语言表命中"
							+ " article_id 集合（与 article_id 参数**并集**），无命中回落主表 title LIKE（% _ \\ 转义）；"
							+ "article_id 可重复/逗号分隔，逐项 trim 解析 Long，非法项跳过，全非法视为未传。"
							+ " 排序 sort 升序 → article_id 倒序；page≤0 归 1，pageSize≤0 归 100（无上限）；"
							+ "total_count 为全量 COUNT，无匹配返回 {total_count:0,list:[]}。"
							+ " 行 content 恒空串；请求语言译文有效时覆盖 title/summary/content/author/province/city/area/regions"
							+ " 并附 {key}_lang 条件键；article_type=bring 行附 articleFocusNum/articlePraiseNum/isPraise（Redis 读取）。"
							+ " 副作用：无写库；只读多语言分表与 Redis（分表缺失/查询异常静默忽略）。",
			operationId = "article.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={total_count,list}；"
								+ "行 24 固定键 + 至多 11 条件键（8 个 *_lang + bring 行 articleFocusNum/articlePraiseNum/isPraise）。"
								+ "本方法无业务失败分支（列表失败仅鉴权/参数类型/服务器错误形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticleListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-general",
											summary = "默认语言 general 行（24 固定键全量，content 恒空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":12,\"list\":[{"
															+ "\"article_id\":5,\"company_id\":1,\"title\":\"双十一活动指南\","
															+ "\"summary\":\"活动时间与参与方式一览\",\"content\":\"\",\"sort\":10,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"author\":\"运营小编\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700003600,"
															+ "\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false}]}}"),
									@ExampleObject(
											name = "success-bring-lang",
											summary = "en-CN 请求语言 bring 行（24 固定键 + 8 个 *_lang + 3 个互动键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"article_id\":8,\"company_id\":1,\"title\":\"Double 11 Shopping Guide\","
															+ "\"summary\":\"Schedule and participation guide\",\"content\":\"\",\"sort\":5,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"author\":\"Editor\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700003600,"
															+ "\"article_type\":\"bring\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"Shanghai\",\"city\":\"Shanghai\",\"area\":\"Pudong New Area\","
															+ "\"regions\":[\"Shanghai\",\"Shanghai\",\"Pudong New Area\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false,"
															+ "\"title_lang\":{\"en-CN\":\"Double 11 Shopping Guide\"},"
															+ "\"summary_lang\":{\"en-CN\":\"Schedule and participation guide\"},"
															+ "\"content_lang\":{\"en-CN\":\"Article body\"},"
															+ "\"author_lang\":{\"en-CN\":\"Editor\"},"
															+ "\"province_lang\":{\"en-CN\":\"Shanghai\"},"
															+ "\"city_lang\":{\"en-CN\":\"Shanghai\"},"
															+ "\"area_lang\":{\"en-CN\":\"Pudong New Area\"},"
															+ "\"regions_lang\":{\"en-CN\":[\"Shanghai\",\"Shanghai\",\"Pudong New Area\"]},"
															+ "\"articleFocusNum\":{\"count\":3},\"articlePraiseNum\":{\"count\":5},"
															+ "\"isPraise\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"page/pageSize 非整数（含空串）：MethodArgumentTypeMismatchException →"
								+ " HTTP 400 平铺 {code:400,msg:\"参数类型错误: {name}\"}（不受 DINGO 注解影响）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												summary = "pageSize 非整数",
												value = "{\"code\":400,\"msg\":\"参数类型错误: pageSize\"}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用；多语言分表缺失/异常被静默忽略，不会 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.list")
	@GetMapping(value = "/management", name = "获取文章列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标题模糊搜索（trim 非空才生效；先查请求语言译名命中 id 集，无命中回落主表 LIKE）", example = "双十一")
			@RequestParam(value = "title", required = false) String title,
			@Parameter(
					description = "分销商 id（Long；缺省/空串/非数字归 0=总部文章：distributor_id=0 或 NULL；否则精确匹配）",
					example = "0")
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(
					description = "文章 id 过滤（可重复传或逗号分隔；逐项 trim 解析 Long，非法项跳过，全非法视为未传；title 多语言命中时取并集）",
					example = "5,8")
			@RequestParam(value = "article_id", required = false) String[] articleIdParams,
			@Parameter(
					description = "发布状态过滤（仅本 query 键出现才过滤：trim=\"2\" 不过滤全部；空串/\"0\"→未发布 false；其余任意值→已发布 true）",
					example = "1")
			@RequestParam(value = "release_status", required = false) String releaseStatusRaw,
			@Parameter(description = "文章类型（精确匹配；缺省 general；空串原样匹配）", example = "general")
			@RequestParam(value = "article_type", required = false, defaultValue = "general") String articleType,
			@Parameter(description = "每页条数（int；≤0 归 100，无上限；非整数 HTTP 400 参数类型错误）", example = "100")
			@RequestParam(value = "pageSize", required = false, defaultValue = "100") int pageSize,
			@Parameter(description = "页码（int，从 1 起；≤0 归 1；非整数 HTTP 400 参数类型错误）", example = "1")
			@RequestParam(value = "page", required = false, defaultValue = "1") int page) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String authorizerAppid = readAuthorizerAppidFromOperatorJwt(request);
		boolean titleSearchPresent = title != null && !title.isBlank();
		String titleNeedle = titleSearchPresent ? title.trim() : "";
		long distributorId = 0L;
		try {
			distributorId = Long.parseLong(distributorIdRaw == null ? "0" : distributorIdRaw.trim());
		} catch (NumberFormatException ignored) {
			distributorId = 0L;
		}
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
		boolean releaseStatusKeyPresent = request.getParameterMap().containsKey("release_status");
		int usePage = page <= 0 ? 1 : page;
		int usePageSize = pageSize <= 0 ? 100 : pageSize;
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> serviceResult =
				articleListQueryService.listDataArticle(
						companyId,
						authorizerAppid,
						titleSearchPresent,
						titleNeedle,
						distributorId,
						requestedArticleIds,
						releaseStatusKeyPresent,
						releaseStatusRaw,
						articleType,
						usePage,
						usePageSize,
						requestLang);
		return ResponseEntity.ok(ApiResult.ok(serviceResult));
	}

	private static String readAuthorizerAppidFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			return "";
		}
		Object v = ud.get("authorizer_appid");
		if (v == null) {
			return "";
		}
		return String.valueOf(v);
	}

	@Operation(
			summary = "获取文章详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 取自 JWT；authorizer_appid 读自 JWT，"
							+ "用于 bring 正文 film 块素材地址解析）。语言：query country_code 优先，缺省 Accept-Language/默认语言。"
							+ " 路径 article_id：trim 解析 Long（不校验 >0），空白/非数字/查无（含跨公司）→ **HTTP 200 成功信封 data=[]**（不报错）。"
							+ " 命中：data=详情行 24 固定键（content JSON 解码）+ 至多 8 个 *_lang 条件键（请求语言译文有效才覆盖并附映射）。"
							+ " author 为空且 operator_id>0 查到账号时回填账号 username（含账号多语言译名）；head_portrait 为空时回填账号头像，"
							+ "账号头像也为空时回填**数字 0**。"
							+ " article_type=bring：content 为数组时逐块处理（base.padded 与 config 布尔键归一、height/interval 转 int；"
							+ "goods 块按 item_id 批量查 items 富化 item_name/img_url/price/sales/favStatus（管理端恒 false）/itemStatus；"
							+ "film 块按 media_id 解析素材地址写 url），并附 articleFocusNum/articlePraiseNum（Redis）与 isPraise（管理端恒 false）。"
							+ " 副作用：无写库；只读 operators/items/多语言分表/Redis；**第三方调用**：film 块非 URL 形 media_id 经"
							+ " authorizer_appid 调微信公众号永久素材接口（失败静默不写 url，不中断详情）。",
			operationId = "article.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=详情行（24 固定键 + 至多 11 条件键）；"
								+ "id 非法/查无时 data=[]（同为成功信封）。本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysArticleDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-general",
											summary = "general 详情（24 固定键，content 解码还原）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":5,\"company_id\":1,"
															+ "\"title\":\"双十一活动指南\",\"summary\":\"活动时间与参与方式一览\","
															+ "\"content\":\"<p>活动时间与参与方式一览</p>\",\"sort\":10,"
															+ "\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"author\":\"运营小编\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700003600,"
															+ "\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false}}"),
									@ExampleObject(
											name = "success-bring",
											summary = "bring 详情（content 块数组：goods 富化 + film url；3 个互动键；27 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":8,\"company_id\":1,"
															+ "\"title\":\"好物推荐\",\"summary\":\"本期带货清单\",\"content\":["
															+ "{\"name\":\"goods\",\"base\":{\"padded\":true},"
															+ "\"config\":{\"padded\":false,\"height\":200},"
															+ "\"data\":[{\"item_id\":101,\"item_name\":\"无线蓝牙耳机\","
															+ "\"img_url\":\"https://cdn.example.com/images/item-101.jpg\","
															+ "\"price\":199.00,\"sales\":1200,\"favStatus\":false,\"itemStatus\":true}]},"
															+ "{\"name\":\"film\",\"data\":[{\"media_id\":\"MEDIA_ID_123\","
															+ "\"url\":\"https://mp.weixin.qq.com/material/video.mp4\"}]}],"
															+ "\"sort\":5,\"image_url\":\"https://cdn.example.com/images/article-cover.jpg\","
															+ "\"share_image_url\":\"https://cdn.example.com/images/article-share.jpg\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"author\":\"运营小编\","
															+ "\"operator_id\":3,\"release_status\":true,\"release_time\":1700003600,"
															+ "\"article_type\":\"bring\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"regions\":[\"上海市\",\"上海市\",\"浦东新区\"],"
															+ "\"regions_id\":[\"310000\",\"310100\",\"310115\"],"
															+ "\"category_id\":5,\"is_ai\":false,"
															+ "\"articleFocusNum\":{\"count\":3},\"articlePraiseNum\":{\"count\":5},"
															+ "\"isPraise\":false}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无/跨公司（HTTP 200 成功信封，data=[]）",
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用；多语言分表/items 批量查询/微信素材接口异常均被静默忽略，不会 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.info")
	@GetMapping(value = "/management/{article_id}", name = "获取文章详情")
	public ResponseEntity<ApiResult<Object>> infoDataArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "文章 id（trim 解析 Long，不校验 >0；空白/非数字/查无/跨公司返回 HTTP 200 data=[]，不报错）",
					required = true,
					example = "5")
			@PathVariable("article_id") String articleIdPath) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String authorizerAppid = readAuthorizerAppidFromOperatorJwt(request);
		String requestLang = RequestLangTag.current(langueProperties);
		Optional<Map<String, Object>> body =
				articleDetailQueryService.infoDataArticle(
						companyId, authorizerAppid, articleIdPath, requestLang);
		if (body.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(body.get()));
	}

	@Operation(
			summary = "更新文章状态或排序",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 读取后**在服务端被忽略**："
							+ "行仅按 article_id 全局定位，不校验公司归属）。双通道：全部 query 参数并入 merged、body 同名键覆盖；"
							+ "仅读 inputdata，须为 JSON 数组（query 字符串形态/缺失/null/元素非对象均报「文章编辑参数有误」HTTP 200+422）。"
							+ " 空数组幂等成功。逐行：article_id 必填（Number/数字字符串，1..int 上限，非法报「文章编辑参数有误」）；"
							+ "release_status 与 sort 至少一键且非 null，否则「文章编辑参数有误」；查无报「未查询到更新数据」。"
							+ " release_status：null/false/数值 0/空白/\"false\"→false（**不清零 release_time**）；"
							+ "其余（含字符串 \"0\"）→true 且 release_time=当前秒。sort：Number 转 int（小数截断）/数字字符串 parseInt，"
							+ "非法报「文章编辑参数有误」；仅非 0 有效值才写入（无法置 0）。"
							+ " 副作用：有变化的行逐条 UPDATE 并刷新 updated（**服务无 @Transactional，中途失败不回滚已更新行**；"
							+ "0 行报「未查询到更新数据」）；无异步/第三方调用。成功 data={status:true}。",
			operationId = "article.update.sortstatus",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量更新请求体（仅 inputdata 数组一键；行=article_id + release_status/sort 至少一键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysArticleStatusSortBodyDoc.class),
											examples =
													@ExampleObject(
															name = "batch-update",
															summary = "两行：一行改发布状态、一行改排序",
															value =
																	"{\"inputdata\":[{\"article_id\":5,\"release_status\":true},{\"article_id\":8,\"sort\":10}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（空数组同样成功）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（文章编辑参数有误 / 未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysArticleStatusSortSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量更新成功（data 恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-bad-param",
											summary = "inputdata 缺失/非数组/行缺 article_id/两键全缺/sort 非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"文章编辑参数有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "article_id 查无",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【article.update.sortstatus】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 JSON body 语法错误、数据库不可用；已更新行不回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "article.update.sortstatus")
	@PutMapping(value = "/updatestatusorsort", name = "更新文章状态或排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateArticleStatusOrSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			merged.put(name, request.getParameter(name));
		}
		if (body != null) {
			merged.putAll(body);
		}
		Object raw = merged.get("inputdata");
		if (raw == null) {
			throw new BadRequestException("文章编辑参数有误");
		}
		if (!(raw instanceof List<?> list)) {
			throw new BadRequestException("文章编辑参数有误");
		}
		List<Map<String, Object>> inputdata = new ArrayList<>();
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> m)) {
				throw new BadRequestException("文章编辑参数有误");
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : m.entrySet()) {
				Object key = e.getKey();
				if (key != null) {
					row.put(String.valueOf(key), e.getValue());
				}
			}
			inputdata.add(row);
		}
		articleUpdateService.updateArticleStatusOrSort(companyId, inputdata);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
