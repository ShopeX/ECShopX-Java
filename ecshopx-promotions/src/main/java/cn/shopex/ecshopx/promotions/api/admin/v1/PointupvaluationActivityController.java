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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.PointupvaluationActivityCreateService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateStatusBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsPointupvaluationUpdateStatusSuccessEnvelopeDoc;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-积分升值", description = "积分升值活动列表/创建/修改/详情/状态（promotions pointupvaluation）")
@RestController("promotionsAdminV1PointupvaluationActivity")
@RequestMapping("/api/v1/promotions/pointupvaluation")
public class PointupvaluationActivityController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PointupvaluationActivityCreateService pointupvaluationActivityCreateService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public PointupvaluationActivityController(
			PointupvaluationActivityCreateService pointupvaluationActivityCreateService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.pointupvaluationActivityCreateService = pointupvaluationActivityCreateService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "积分升值列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 7 query（**request.getParameter 直读**）：page/pageSize（空白回退 1/20；非空白须正整数 ≤Integer.MAX 否则 422「分页参数格式不正确」）、"
							+ "title（LIKE **%值% 未转义**）、activity_status（waiting/ongoing/it_has_ended SQL 分支；其他值仅时间过滤不报错）、"
							+ "begin_time/end_time（**须同时非空才生效**；纯数字秒/毫秒 ≥1e12 ÷1000；非法 → 422「时间格式不正确」；begin≥userBegin 且 end≤userEnd）、"
							+ "country_code（多语言 title 覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；行恒 16 键"
							+ "（toApiRow 13 + begin_date/end_date **yyyy-MM-dd** + activity_status 计算含等号边界）；activity_id DESC。"
							+ "副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.pointupvaluation.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.pointupvaluation.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 16 键）。"
								+ "参数失败：data.status_code=422（分页参数格式不正确 / 时间格式不正确 / 数据异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPointupvaluationListSuccessEnvelopeDoc.class,
													PromotionsPointupvaluationListBizFailEnvelopeDoc.class,
													PromotionsPointupvaluationListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（16 键行；日期 yyyy-MM-dd、状态计算）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"activity_id\""
																	+ ":1,\"company_id\":1,\"title\":\"双12积分翻倍\",\"upvaluation\":2,\"max_up_point\":100,\"begin"
																	+ "_time\":1765296000,\"end_time\":1765555200,\"created\":1764892800,\"updated\":1764892800"
																	+ ",\"is_forever\":false,\"trigger_condition\":{\"trigger_time\":{\"type\":\"every_month\","
																	+ "\"day\":8,\"month\":\"\",\"week\":\"\",\"begin_time\":\"\",\"end_time\":\"\"}},\"valid_g"
																	+ "rade\":[\"1\",\"2\"],\"used_scene\":[\"order\"],\"begin_date\":\"2026-12-10\",\"end_date"
																	+ "\":\"2026-12-13\",\"activity_status\":\"waiting\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间筛选非纯数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.pointupvaluation.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（空白回退 1；非空白须正整数 ≤Integer.MAX，否则嵌入 422「分页参数格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（空白回退 20；校验同 page）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "title",
			description = "活动名称模糊筛选（LIKE %值%，%/_ 未转义；空白忽略）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "activity_status",
			description = "状态筛选（waiting 未开始（begin≥now 且 end≥now）/ ongoing 进行中（begin≤now<end）/ it_has_ended 已结束（end≤now）；其他值忽略状态过滤）",
			schema = @Schema(type = "string", allowableValues = {"waiting", "ongoing", "it_has_ended"}), example = "ongoing")
	@Parameter(in = ParameterIn.QUERY, name = "begin_time",
			description = "筛选区间起（Unix 秒/毫秒纯数字；**须与 end_time 同时非空才生效**；非法 → 嵌入 422「时间格式不正确」）",
			schema = @Schema(type = "string"), example = "1765296000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time",
			description = "筛选区间止（校验同 begin_time；生效时 begin_time≥起 且 end_time≤止）",
			schema = @Schema(type = "string"), example = "1765555200")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（非空优先于请求 locale；仅非空翻译覆盖 title）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.pointupvaluation.list")
	@GetMapping(value = "/lists", name = "积分升值列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String countryCodeTrimmed = Objects.toString(request.getParameter("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Locale locale = Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		int page = parsePointupvaluationPageOrDefault(request.getParameter("page"), locale);
		int pageSize = parsePointupvaluationPageSizeOrDefault(request.getParameter("pageSize"), locale);
		String title = request.getParameter("title");
		String activityStatus = request.getParameter("activity_status");
		String beginTime = request.getParameter("begin_time");
		String endTime = request.getParameter("end_time");
		Map<String, Object> data =
				pointupvaluationActivityCreateService.getActivityList(
						companyId, title, activityStatus, beginTime, endTime, page, pageSize, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private int parsePointupvaluationPageOrDefault(String pageRaw, Locale locale) {
		if (pageRaw == null || pageRaw.trim().isEmpty()) {
			return 1;
		}
		return parseStrictPositivePaginationInt(pageRaw.trim(), locale);
	}

	private int parsePointupvaluationPageSizeOrDefault(String pageSizeRaw, Locale locale) {
		if (pageSizeRaw == null || pageSizeRaw.trim().isEmpty()) {
			return 20;
		}
		return parseStrictPositivePaginationInt(pageSizeRaw.trim(), locale);
	}

	private int parseStrictPositivePaginationInt(String s, Locale locale) {
		try {
			long v = Long.parseLong(s);
			if (v < 1L || v > Integer.MAX_VALUE) {
				throw new BadRequestException(
						messageSource.getMessage("promotions.active_article.pagination_invalid", null, locale));
			}
			return (int) v;
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.active_article.pagination_invalid", null, locale));
		}
	}

	@Operation(
			summary = "创建积分升值",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：title/upvaluation/max_up_point/trigger_condition/used_scene/valid_grade 必填；"
							+ "**is_forever=\"true\"（忽略大小写）→ begin=now/end=5000000000 且跳过时间校验**；否则时间必填、"
							+ "**原始字符串字典序 begin≥end → 422**、弹性解析（秒/毫秒/yyyy-MM-dd/datetime 系统时区）。"
							+ "upvaluation floor 后须 >1；trigger_condition.trigger_time.type 4 枚举（every_year/every_month/every_week/date，"
							+ "date 的 end 仅 yyyy-MM-dd 取当日末尾），互斥字段落库前置空串。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=回读行恒 13 键（trigger_condition/valid_grade/used_scene 已解析；"
							+ "is_forever=end==5000000000；DB 原值不多语言覆盖）。"
							+ "副作用（@Transactional）：INSERT point_upvaluation + 回读（null → 422）+ 多语言 title UPSERT；无异步。POST 触发 @ShopLog。"
							+ "@Activated(promotions.pointupvaluation.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.pointupvaluation.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsPointupvaluationCreateBodyDoc.class),
											examples = {
													@ExampleObject(
															name = "create-body",
															summary = "每月 8 日积分 2 倍（上限 100）",
													value =
															"{\"title\":\"双12积分翻倍\",\"begin_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 "
																	+ "00:00:00\",\"upvaluation\":2,\"max_up_point\":100,\"trigger_condition\":{\"trigger_time"
																	+ "\":{\"type\":\"every_month\",\"day\":8}},\"used_scene\":[\"order\"],\"valid_grade\":[\"1"
																	+ "\",\"2\"],\"country_code\":\"zh-CN\"}"),
													@ExampleObject(
															name = "create-body-forever",
															summary = "长期活动（is_forever=true，时间可省略）",
															value =
																	"{\"title\":\"常年积分翻倍\",\"is_forever\":\"true\",\"upvaluation\":2,\"max_up_point\":100,"
																			+ "\"trigger_condition\":{\"trigger_time\":{\"type\":\"every_week\",\"week\":\"1\"}},"
																			+ "\"used_scene\":[\"order\"],\"valid_grade\":[\"1\"]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 13 键。"
								+ "业务/参数失败：data.status_code=422（18 条文案族见 BizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPointupvaluationCreateSuccessEnvelopeDoc.class,
													PromotionsPointupvaluationCreateBizFailEnvelopeDoc.class,
													PromotionsPointupvaluationCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（13 键；trigger_time 互斥字段空串）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"title\""
																	+ ":\"双12积分翻倍\",\"upvaluation\":2,\"max_up_point\":100,\"begin_time\":1765296000,\"end_time"
																	+ "\":1765555200,\"created\":1764892800,\"updated\":1764892800,\"is_forever\":false,\"trigg"
																	+ "er_condition\":{\"trigger_time\":{\"type\":\"every_month\",\"day\":8,\"month\":\"\",\"we"
																	+ "ek\":\"\",\"begin_time\":\"\",\"end_time\":\"\"}},\"valid_grade\":[\"1\",\"2\"],\"used_s"
																	+ "cene\":[\"order\"]}}"),
									@ExampleObject(
											name = "fail-upvaluation",
											summary = "倍数 floor 后 ≤1（嵌入 422）",
											value = "{\"data\":{\"message\":\"升值倍数必须是大于1的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "触发日期缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择日期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time-order",
											summary = "开始≥结束（字符串字典序，嵌入 422）",
											value = "{\"data\":{\"message\":\"活动开始时间不能大于结束时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.pointupvaluation.add】\","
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
	@Activated(routeAlias = "promotions.pointupvaluation.add")
	@PostMapping(value = "/create", name = "创建积分升值")
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = pointupvaluationActivityCreateService.createActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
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

	@Operation(
			summary = "修改积分升值",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：**activity_id 必填正整数**（缺失 → 422「活动ID必填」；非法 → 422「活动ID无效」）；"
							+ "其余键与创建一致（title/时间/is_forever/upvaluation/max_up_point/trigger_condition/used_scene/valid_grade）。"
							+ "**无乐观锁、无状态限制（已结束/永久活动均可改）**；查无/UPDATE 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=重查行恒 13 键（同创建返回；DB 原值不多语言覆盖）。"
							+ "副作用（@Transactional）：UPDATE 全量业务列 + updated=now + 回读（null → 422「活动创建后读取失败」）+ 多语言 title UPSERT；无异步。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.pointupvaluation.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.pointupvaluation.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsPointupvaluationUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改倍数为 3、上限 200",
													value =
															"{\"activity_id\":1,\"title\":\"双12积分翻倍(改)\",\"begin_time\":\"2026-12-10 00:00:00\",\"end"
																	+ "_time\":\"2026-12-13 00:00:00\",\"upvaluation\":3,\"max_up_point\":200,\"trigger_conditi"
																	+ "on\":{\"trigger_time\":{\"type\":\"every_month\",\"day\":8}},\"used_scene\":[\"order\"],"
																	+ "\"valid_grade\":[\"1\",\"2\"],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 13 键。"
								+ "业务/参数失败：data.status_code=422（activity_id 三段文案 + 创建全部校验文案 + 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPointupvaluationUpdateSuccessEnvelopeDoc.class,
													PromotionsPointupvaluationUpdateBizFailEnvelopeDoc.class,
													PromotionsPointupvaluationUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（13 键；upvaluation=3）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"title\""
																	+ ":\"双12积分翻倍(改)\",\"upvaluation\":3,\"max_up_point\":200,\"begin_time\":1765296000,\"end_t"
																	+ "ime\":1765555200,\"created\":1764892800,\"updated\":1764896400,\"is_forever\":false,\"tr"
																	+ "igger_condition\":{\"trigger_time\":{\"type\":\"every_month\",\"day\":8,\"month\":\"\","
																	+ "\"week\":\"\",\"begin_time\":\"\",\"end_time\":\"\"}},\"valid_grade\":[\"1\",\"2\"],\"us"
																	+ "ed_scene\":[\"order\"]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.pointupvaluation.update】\","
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
	@Activated(routeAlias = "promotions.pointupvaluation.update")
	@PutMapping(value = "/update", name = "修改积分升值")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = pointupvaluationActivityCreateService.updateActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "积分升值详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2 query（**request.getParameter 直读，无 @RequestParam**）：activity_id **必填正整数**"
							+ "（缺失/空白 → 422「活动ID必填」；非数字/≤0 → 422「活动ID无效」；id+company 查无 → 422「未查询到更新数据」）；"
							+ "country_code（非空优先作为多语言 langTag 覆盖 title）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 15 键（toApiRow 13 + begin_date/end_date "
							+ "yyyy-MM-dd HH:mm:ss 系统时区）；**trigger_time 内追加 begin_date/end_date**（date 型双端非 0/非空 → yyyy-MM-dd，否则 \"\"）；"
							+ "存储 JSON/时间字段非法 → 422「数据异常」。"
							+ "副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.pointupvaluation.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.pointupvaluation.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 15 键。"
								+ "业务/参数失败：data.status_code=422（活动ID必填 / 活动ID无效 / 未查询到更新数据 / 数据异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPointupvaluationInfoSuccessEnvelopeDoc.class,
													PromotionsPointupvaluationInfoBizFailEnvelopeDoc.class,
													PromotionsPointupvaluationInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（15 键；trigger_time 含 begin_date/end_date 空串形态）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"title\""
																	+ ":\"双12积分翻倍\",\"upvaluation\":2,\"max_up_point\":100,\"begin_time\":1765296000,\"end_time"
																	+ "\":1765555200,\"created\":1764892800,\"updated\":1764892800,\"is_forever\":false,\"trigg"
																	+ "er_condition\":{\"trigger_time\":{\"type\":\"every_month\",\"day\":8,\"month\":\"\",\"we"
																	+ "ek\":\"\",\"begin_time\":\"\",\"end_time\":\"\",\"begin_date\":\"\",\"end_date\":\"\"}},"
																	+ "\"valid_grade\":[\"1\",\"2\"],\"used_scene\":[\"order\"],\"begin_date\":\"2026-12-10 00:"
																	+ "00:00\",\"end_date\":\"2026-12-13 00:00:00\"}}"),
									@ExampleObject(
											name = "fail-id-required",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.pointupvaluation.info】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
			description = "活动 ID（**必填正整数**；缺失/空白 → 嵌入 422「活动ID必填」；非数字/≤0 → 422「活动ID无效」；查无 → 422「未查询到更新数据」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（非空优先于请求 locale；仅非空翻译覆盖 title）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.pointupvaluation.info")
	@GetMapping(value = "/getinfo", name = "积分升值详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String countryCodeTrimmed = Objects.toString(request.getParameter("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		String raw = request.getParameter("activity_id");
		Map<String, Object> row = pointupvaluationActivityCreateService.getActivityInfo(companyId, raw, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "积分升值状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "入参：@FlexibleBody Map（required=false；query 同名键等价合并，body 覆盖 query）；仅读取 activity_id："
							+ "**null/空白 → WHERE activity_id IS NULL（自增主键恒查无）**；非数字 → 422；查无/UPDATE 0 行 → 422（统一「未查询到更新数据」）。"
							+ "**无状态校验，可重复结束**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：UPDATE end_time=**昨日 23:59:59（系统时区）**、updated=now WHERE id+company；无异步任务。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.pointupvaluation.statusupdate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.pointupvaluation.statusupdate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsPointupvaluationUpdateStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "status-body",
															summary = "结束活动 1",
															value = "{\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422「未查询到更新数据」（所有失败统一）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsPointupvaluationUpdateStatusSuccessEnvelopeDoc.class,
													PromotionsPointupvaluationUpdateStatusBizFailEnvelopeDoc.class,
													PromotionsPointupvaluationUpdateStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结束成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 缺失/非法/查无（嵌入 422，统一文案）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.pointupvaluation.statusupdate】\","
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
	@Activated(routeAlias = "promotions.pointupvaluation.statusupdate")
	@PutMapping(value = "/updatestatus", name = "积分升值状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		pointupvaluationActivityCreateService.updateStatus(merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
