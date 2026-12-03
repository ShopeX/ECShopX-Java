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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.PackagePromotionCancelService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionCreateService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionInfoService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionsListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageCancelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageCancelBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPackageUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-组合商品促销", description = "组合商品列表/详情/创建/更新/取消（promotions package）")
@RestController("promotionsAdminV1PackagePromotions")
@RequestMapping("/api/v1/promotions/package")
public class PackagePromotionsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PackagePromotionCreateService packagePromotionCreateService;
	private final PackagePromotionsListService packagePromotionsListService;
	private final PackagePromotionInfoService packagePromotionInfoService;
	private final PackagePromotionCancelService packagePromotionCancelService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public PackagePromotionsController(
			PackagePromotionCreateService packagePromotionCreateService,
			PackagePromotionsListService packagePromotionsListService,
			PackagePromotionInfoService packagePromotionInfoService,
			PackagePromotionCancelService packagePromotionCancelService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.packagePromotionCreateService = packagePromotionCreateService;
		this.packagePromotionsListService = packagePromotionsListService;
		this.packagePromotionInfoService = packagePromotionInfoService;
		this.packagePromotionCancelService = packagePromotionCancelService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "promotions.package.list.get")
	@GetMapping(name = "组合商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			HttpServletRequest request,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "page", required = false) String pageRaw,
			@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(value = "distributor_id", defaultValue = "0") String distributorIdRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String operatorType = readOperatorTypeFromOperatorJwtMap(jwt);
		long distributorIdFromQuery = parseLeadingLongQueryParam(distributorIdRaw, 0L);
		if (distributorIdFromQuery == 0L) {
			distributorIdFromQuery = readSourceIdFromOperatorJwtMap(jwt);
		}
		int page = parseLeadingIntQueryParam(pageRaw, 1);
		int pageSize = parseLeadingIntQueryParam(pageSizeRaw, 10);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				packagePromotionsListService.lists(
						companyId, operatorType, distributorIdFromQuery, status, page, pageSize, langTag);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static int parseLeadingIntQueryParam(String raw, int defaultWhenBlank) {
		if (raw == null || raw.trim().isEmpty()) {
			return defaultWhenBlank;
		}
		long v = LeadingNumberParser.parseAsLong(raw.trim());
		if (v > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (v < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) v;
	}

	private static long parseLeadingLongQueryParam(String raw, long defaultWhenBlank) {
		if (raw == null || raw.trim().isEmpty()) {
			return defaultWhenBlank;
		}
		return LeadingNumberParser.parseAsLong(raw.trim());
	}

	@Operation(
			summary = "组合商品详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：packageId（前导数字解析；空白/≤0/查无 → **成功 data=[]，无 422**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 查有为对象恒 24 键："
							+ "package_items（子商品 ID，rel created DESC LIMIT 1000）/new_price（**动态键 {item_id: 组合价分}**）/"
							+ "items（子+主 SKU 去富化行，子商品行附加 new_price；复用 PromotionsMarketingInfoSkuRow）/"
							+ "mainItem（0/1 元素，price 覆盖为 main_item_price）/itemTreeLists（子商品多规格树）/"
							+ "main_items（主商品关联行恒 5 键，main_item_id ASC LIMIT 1000）；valid_grade 逗号串 split 数组。"
							+ "副作用：无（只读 + SKU lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.package.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.package.info.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 查有为对象（恒 24 键），id 非法/查无为 []。"
								+ "**本方法自身无 422 分支**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPackageInfoSuccessEnvelopeDoc.class,
													PromotionsPackageInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（24 键；items/mainItem/itemTreeLists 仅示意部分键，全量见 PromotionsMarketingInfoSkuRow）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":1,\"company_id\":1,\"goods_id"
																	+ "\":11,\"main_item_id\":101,\"main_item_price\":9900,\"package_name\":\"口罩套装\",\"used_pla"
																	+ "tform\":0,\"free_postage\":true,\"package_total_price\":19800,\"start_time\":1765296000,"
																	+ "\"end_time\":1765555200,\"package_status\":\"AGREE\",\"reason\":\"\",\"created\":1764806"
																	+ "400,\"updated\":1764806400,\"source_type\":\"admin\",\"source_id\":0,\"valid_grade\":[\""
																	+ "1\",\"2\"],\"package_items\":[102],\"new_price\":{\"102\":9900},\"items\":[{\"item_id\":"
																	+ "102,\"item_name\":\"口罩配件\",\"price\":10000,\"new_price\":9900}],\"mainItem\":[{\"item_id"
																	+ "\":101,\"item_name\":\"口罩\",\"price\":9900}],\"itemTreeLists\":[{\"item_id\":102,\"item_"
																	+ "name\":\"口罩配件\"}],\"main_items\":[{\"item_id\":101,\"item_title\":\"口罩\",\"item_price\":"
																	+ "9900,\"item_type\":\"normal\",\"item_spec_desc\":\"红色 L\"}]}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.package.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "packageId", required = true,
			description = "组合促销 ID（前导数字解析；空白/≤0/查无 → 成功 data=[]，不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.package.info.get")
	@GetMapping(value = "/{packageId}", name = "组合商品详情")
	public ResponseEntity<ApiResult<Object>> info(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("packageId") String packageId) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Object body = packagePromotionInfoService.info(companyId, packageId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Activated(routeAlias = "promotions.package.create")
	@PostMapping(name = "创建组合商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		merged.put("source_id", readSourceIdFromOperatorJwtMap(jwt));
		merged.put("source_type", readOperatorTypeFromOperatorJwtMap(jwt));
		String countryCodeTrimmed = java.util.Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = packagePromotionCreateService.create(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "更新组合商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "入参：path packageId（**必填正整数**，否则 422「组合活动ID无效」）+ JSON body（query 同名键等价合并，body 覆盖 query）。"
							+ "校验序（update 专属）：package_name → **main_item 对象前置校验** → items 行/valid_grade 数组形/used_platform/时间 → "
							+ "main_items/items 全量 → 子商品不得含首主 SKU → SKU 存在/普通跨境不混/处方药拒绝/去重货品≤10 → 跨活动 guard（排除自身）。"
							+ "价格均元（×100 HALF_UP 存分）；时间 Unix 秒正整数（**不校验与 now 关系**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=重查行恒 18 键（valid_grade **逗号串**；"
							+ "**free_postage=true/package_status=AGREE/reason=\"\" 重置**；无 items 复合键）。"
							+ "副作用（@Transactional）：UPDATE 主表（**WHERE 仅 package_id**）+ DELETE/重建主/子关联 + 总价重算（is_show 首行求和）；"
							+ "AFTER_COMMIT ASYNC Redis default 队列 job:138 SalespersonItemsShelvesJob（activityType=package）。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.package.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.package.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsPackageUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "1 主 1 子全量更新（价格元）",
													value =
															"{\"package_name\":\"口罩套装(改)\",\"main_item\":{\"item_id\":101,\"item_price\":\"99.00\"},"
																	+ "\"main_items\":[{\"item_id\":101,\"item_price\":\"99.00\"}],\"items\":[{\"item_id\":102,"
																	+ "\"new_price\":\"99.00\",\"default_item_id\":102}],\"valid_grade\":[\"1\",\"2\"],\"used_p"
																	+ "latform\":0,\"start_time\":1765296000,\"end_time\":1765555200,\"country_code\":\"zh-CN\""
																	+ "}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 18 键（AGREE/free_postage=true/reason 空）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsPackageUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPackageUpdateSuccessEnvelopeDoc.class,
													PromotionsPackageUpdateBizFailEnvelopeDoc.class,
													PromotionsPackageUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（18 键；valid_grade 逗号串、AGREE）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":1,\"company_id\":1,\"goods_id"
																	+ "\":11,\"main_item_id\":101,\"main_item_price\":9900,\"package_name\":\"口罩套装(改)\",\"valid"
																	+ "_grade\":\"1,2\",\"used_platform\":0,\"free_postage\":true,\"package_total_price\":9900,"
																	+ "\"start_time\":1765296000,\"end_time\":1765555200,\"package_status\":\"AGREE\",\"reason"
																	+ "\":\"\",\"created\":1764806400,\"updated\":1764892800,\"source_type\":\"admin\",\"source"
																	+ "_id\":0}}"),
									@ExampleObject(
											name = "fail-contains-main",
											summary = "子商品含主商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"组合商品不能包含主商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-id",
											summary = "path id 非正整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"组合活动ID无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max-10",
											summary = "去重货品超 10（嵌入 422）",
											value = "{\"data\":{\"message\":\"组合商品最多关联10个商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-package",
											summary = "同时段组合促销冲突（嵌入 422，硬编码中文）",
											value = "{\"data\":{\"message\":\"相同时间内已经存在组合商品促销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.package.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "packageId", required = true,
			description = "组合促销 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「组合活动ID无效」；UPDATE 0 行 → 422「未查询到更新数据」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.package.update")
	@PutMapping(value = "/{packageId}", name = "更新组合商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("packageId") String packageId,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = packagePromotionCreateService.update(packageId, merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "取消组合商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：packageId（**必填正整数**；否则嵌入 422「取消失败」）。"
							+ "**不校验活动状态（可重复取消）**；但查无/**package_item 关联行缺失**/主表或子行 UPDATE 0 行/重查失败/任何异常 → "
							+ "**统一 422「取消失败」**（服务 catch-all，**复用 promotions.limit.cancel_failed 文案**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 18 键（id 类字符串化、valid_grade 已解析数组、"
							+ "end_time=now-1、**package_status 不改动**）。"
							+ "副作用（@Transactional）：UPDATE 主表 end_time=now-1/updated=now + 逐 package_item 行同值 UPDATE（0 行即失败回滚）；"
							+ "AFTER_COMMIT ASYNC Redis default 队列 job:138 SalespersonItemsShelvesJob（activityType=package）。DELETE 触发 @ShopLog。"
							+ "@Activated(promotions.package.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.package.cancel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 18 键（end_time=now-1）。"
								+ "业务失败：data.status_code=422「取消失败」（**所有失败统一文案**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPackageCancelSuccessEnvelopeDoc.class,
													PromotionsPackageCancelBizFailEnvelopeDoc.class,
													PromotionsPackageCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消成功（18 键；id 字符串化、end_time=now-1、status 不变）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":\"1\",\"company_id\":\"1\",\""
																	+ "goods_id\":\"11\",\"main_item_id\":\"101\",\"main_item_price\":9900,\"package_name\":\"口"
																	+ "罩套装\",\"valid_grade\":[\"1\",\"2\"],\"used_platform\":0,\"free_postage\":true,\"package_"
																	+ "total_price\":9900,\"start_time\":1765296000,\"end_time\":1764892799,\"package_status\":"
																	+ "\"AGREE\",\"reason\":\"\",\"created\":1764806400,\"updated\":1764892800,\"source_type\":"
																	+ "\"admin\",\"source_id\":\"0\"}}"),
									@ExampleObject(
											name = "fail-cancel",
											summary = "id 非法/查无/关联缺失/任何异常（嵌入 422，统一文案）",
											value = "{\"data\":{\"message\":\"取消失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.package.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（本端点服务内 catch-all，业务异常均转 422「取消失败」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "packageId", required = true,
			description = "组合促销 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「取消失败」；查无同文案；可重复取消但关联行缺失会失败）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.package.cancel")
	@DeleteMapping(value = "/cancel/{packageId}", name = "取消组合商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("packageId") String packageId) {
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedPackageId;
		try {
			if (!StringUtils.hasText(packageId == null ? "" : packageId.trim())) {
				throw new NumberFormatException();
			}
			parsedPackageId = Long.parseLong(packageId.trim());
			if (parsedPackageId <= 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			throw new ResourceException(messageSource.getMessage("promotions.limit.cancel_failed", null, loc));
		}
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Map<String, Object> data = packagePromotionCancelService.cancel(parsedPackageId, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								input.put(k, v[0]);
							}
						});
		if (body != null) {
			input.putAll(body);
		}
		return input;
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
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

	private static long readSourceIdFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String readOperatorTypeFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("operator_type");
		if (v == null) {
			return "admin";
		}
		String s = v.toString().trim();
		return StringUtils.hasText(s) ? s : "admin";
	}
}
