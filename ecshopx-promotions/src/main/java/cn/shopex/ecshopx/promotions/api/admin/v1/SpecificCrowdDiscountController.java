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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountLogActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountLogBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSpecificCrowdDiscountUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.SpecificCrowdDiscountCreateService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-定向促销", description = "定向人群折扣创建/更新/列表/详情/日志（promotions specific crowd）")
@RestController("promotionsAdminV1SpecificCrowdDiscount")
@RequestMapping("/api/v1/specific/crowd")
public class SpecificCrowdDiscountController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final SpecificCrowdDiscountCreateService specificCrowdDiscountCreateService;
	private final LangueProperties langueProperties;

	public SpecificCrowdDiscountController(
			SpecificCrowdDiscountCreateService specificCrowdDiscountCreateService,
			LangueProperties langueProperties) {
		this.specificCrowdDiscountCreateService = specificCrowdDiscountCreateService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "创建定向促销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "语言取 **country_code 请求头**（下划线转横线；非法回退 zh-CN）。JSON body（query 同名键等价合并，body 覆盖 query）："
							+ "specific_id 必填正整数（member_tag 校验存在性）；discount 必填 1-100 整数；limit_total_money 必填元数字 ×100 DOWN 存分（>Int32 → 422）；"
							+ "cycle_type 缺省 1（=2 时 start_time 必填非 0，**实现仅检查 start**）；时间秒/毫秒（整数位数>10 ÷1000）；status 缺省 1；"
							+ "specific_type 缺省 member_tag（其他值不校验原样落库）。**id 非空且非 0 → 本 POST 转更新分支**（查无 → 422「未查询到更新数据」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=写入行恒 12 键（limit_total_money 分；新建 updated=null）。"
							+ "副作用（类级 @Transactional）：INSERT/UPDATE specific_crowd_discount；无多语言/异步/第三方。POST 触发 @ShopLog。"
							+ "@Activated(specific.crowd.discount.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "specific.crowd.discount.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSpecificCrowdDiscountCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "指定周期 90 折限额 100 元",
													value =
													"{\"specific_id\":5,\"specific_type\":\"member_tag\",\"cycle_type\":2,\"start_time\":1765"
															+ "332000,\"end_time\":1765418400,\"discount\":90,\"limit_total_money\":\"100.00\",\"status"
															+ "\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 12 键写入行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsSpecificCrowdDiscountCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSpecificCrowdDiscountCreateSuccessEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountCreateBizFailEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（限额 10000 分；updated=null）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"specific_type\":"
															+ "\"member_tag\",\"specific_id\":5,\"cycle_type\":2,\"start_time\":1765332000,\"end_time\""
															+ ":1765418400,\"discount\":90,\"limit_total_money\":10000,\"status\":1,\"created\":1764892"
															+ "800,\"updated\":null}}"),
									@ExampleObject(
											name = "fail-crowd",
											summary = "specific_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择针对人群\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-discount",
											summary = "折扣越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"周期内优惠折扣必须1-100的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cycle",
											summary = "指定周期缺开始时间（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"指定周期时，开始时间和结束时间必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【specific.crowd.discount.add】\","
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
	@Activated(routeAlias = "specific.crowd.discount.add")
	@PostMapping(value = "/discount", name = "创建定向促销")
	public ResponseEntity<ApiResult<Map<String, Object>>> createSpecificCrowdDiscount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);

		String countryHeader = request.getHeader("country_code");
		String countryTrimmed = countryHeader == null ? "" : countryHeader.trim();
		String resolvedLang = RequestLangTag.current(langueProperties);
		String tag =
				StringUtils.hasText(countryTrimmed)
						? countryTrimmed.replace('_', '-')
						: (StringUtils.hasText(resolvedLang) ? resolvedLang : "zh-CN");
		Locale locale = Locale.forLanguageTag(tag);
		if (!StringUtils.hasText(locale.getLanguage())) {
			locale = Locale.SIMPLIFIED_CHINESE;
		}

		Map<String, Object> row = specificCrowdDiscountCreateService.createSpecificCrowdDiscount(merged, locale);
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
			summary = "更新定向促销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。语言取 **country_code 请求头**。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：id 必填正整数（缺失/0/非数字 → 422「记录ID格式不正确」；查无 → 422「未查询到更新数据」）；"
							+ "member_tag 时 specific_id 必填正整数且存在（否则 422「请选择正确的针对人群」）；discount 必填 1-100；"
							+ "limit_total_money 必填元数字 ×100 DOWN 存分（**无 Int32 上界校验，超出截断——与创建不同**）；"
							+ "cycle_type=2 时 start_time 必填非 0（仅检查 start）；时间秒/毫秒归一；status 可选缺省 1。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新行恒 12 键（created 沿用、updated=now）。"
							+ "副作用（类级 @Transactional）：UPDATE specific_crowd_discount（updateById 全列）；无多语言/异步/第三方。PUT 触发 @ShopLog。"
							+ "@Activated(specific.crowd.discount.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "specific.crowd.discount.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSpecificCrowdDiscountUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改 85 折限额 200 元",
													value =
													"{\"id\":1,\"specific_id\":5,\"specific_type\":\"member_tag\",\"cycle_type\":2,\"start_ti"
															+ "me\":1765332000,\"end_time\":1765418400,\"discount\":85,\"limit_total_money\":\"200.00\""
															+ ",\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 12 键更新行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsSpecificCrowdDiscountUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSpecificCrowdDiscountUpdateSuccessEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountUpdateBizFailEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（限额 20000 分；updated=now）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"specific_type\":"
															+ "\"member_tag\",\"specific_id\":5,\"cycle_type\":2,\"start_time\":1765332000,\"end_time\""
															+ ":1765418400,\"discount\":85,\"limit_total_money\":20000,\"status\":1,\"created\":1764892"
															+ "800,\"updated\":1764896400}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/0/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"记录ID格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id+company 查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-crowd",
											summary = "人群缺失/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择正确的针对人群\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【specific.crowd.discount.update】\","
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
	@Activated(routeAlias = "specific.crowd.discount.update")
	@PutMapping(value = "/discount", name = "更新定向促销")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSpecificCrowdDiscount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);

		String countryHeader = request.getHeader("country_code");
		String countryTrimmed = countryHeader == null ? "" : countryHeader.trim();
		String resolvedLang = RequestLangTag.current(langueProperties);
		String tag =
				StringUtils.hasText(countryTrimmed)
						? countryTrimmed.replace('_', '-')
						: (StringUtils.hasText(resolvedLang) ? resolvedLang : "zh-CN");
		Locale locale = Locale.forLanguageTag(tag);
		if (!StringUtils.hasText(locale.getLanguage())) {
			locale = Locale.SIMPLIFIED_CHINESE;
		}

		Map<String, Object> row = specificCrowdDiscountCreateService.updateSpecificCrowdDiscount(merged, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "定向促销列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参 4 query：page（缺省 1，＜1 回退 1；非整数 → 422「页码格式不正确」）、pageSize（**驼峰**；缺省 30，＜1 回退 1；非整数 → 422）、"
							+ "status（**空/0 忽略筛选**；truthy 非整数 → 422「状态参数格式不正确」；否则精确 eq）、"
							+ "specific_id（空/0 忽略；truthy 非整数 → 422「定向人群ID格式不正确」；否则精确 eq）。排序 created DESC, id ASC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**，行恒 15 键："
							+ "**limit_total_money 元两位小数字符串（与详情整数不同）**；specific_name 查无**空串**；"
							+ "start_date/end_date yyyy-MM-dd 系统时区，**时间 null → Epoch 日期文本（1970-01-01）**。"
							+ "副作用：无（分页 SELECT + member_tags 批量 IN）；GET 不触发 @ShopLog。"
							+ "@Activated(specific.crowd.discount.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "specific.crowd.discount.list")
	@Parameter(
			name = "status",
			in = ParameterIn.QUERY,
			required = false,
			description = "状态筛选（空/0 → 忽略；truthy 须整数否则嵌入 422「状态参数格式不正确」；精确 eq）",
			schema = @Schema(type = "string"),
			example = "1")
	@Parameter(
			name = "specific_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "定向人群 ID 筛选（空/0 → 忽略；truthy 须整数否则嵌入 422「定向人群ID格式不正确」；精确 eq）",
			schema = @Schema(type = "string"),
			example = "5")
	@Parameter(
			name = "page",
			in = ParameterIn.QUERY,
			required = false,
			description = "页码（缺省 1；＜1 回退 1；非整数 → 嵌入 422「页码格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "1"),
			example = "1")
	@Parameter(
			name = "pageSize",
			in = ParameterIn.QUERY,
			required = false,
			description = "每页条数（**驼峰命名**；缺省 30；＜1 回退 1；非整数 → 嵌入 422「每页条数格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "30"),
			example = "30")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 15 键）。"
								+ "参数失败：data.status_code=422（页码/每页条数/定向人群ID/状态 格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSpecificCrowdDiscountListSuccessEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountListBizFailEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（限额元两位小数字符串）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
															+ "any_id\":1,\"specific_type\":\"member_tag\",\"specific_id\":5,\"cycle_type\":2,\"start_t"
															+ "ime\":1765332000,\"end_time\":1765418400,\"discount\":90,\"status\":1,\"created\":176489"
															+ "2800,\"updated\":null,\"specific_name\":\"高价值会员\",\"start_date\":\"2026-12-10\",\"end_da"
															+ "te\":\"2026-12-11\",\"limit_total_money\":\"100.00\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "空页",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"页码格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【specific.crowd.discount.list】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "specific.crowd.discount.list")
	@GetMapping(value = "/discountList", name = "定向促销列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSpecificCrowdDiscountList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "specific_id", required = false) String specificId,
			@RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "30") String pageSize) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> data =
				specificCrowdDiscountCreateService.getSpecificCrowdDiscountList(
						companyId, status, specificId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "定向促销详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参 1 query：id（**缺失/空白/非数字/查无均不报错 → data=[]**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 15 键"
							+ "（**limit_total_money 元整数字符串（分 ÷100 向零截断）——与列表两位小数不同**；specific_name=member_tags.tag_name 查无 null；"
							+ "start_date/end_date yyyy-MM-dd **系统时区**，时间 null → null）；否则空数组 []。"
							+ "副作用：无（单行 SELECT + member_tags SELECT）；GET 不触发 @ShopLog。"
							+ "@Activated(specific.crowd.discount.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "specific.crowd.discount.info")
	@Parameter(
			name = "id",
			in = ParameterIn.QUERY,
			required = false,
			description = "记录 ID（可选字符串；缺失/空白/非数字/查无 → 不报错，data=[]）",
			schema = @Schema(type = "string"),
			example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 15 键行 / 缺失/非数字/查无 → []。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSpecificCrowdDiscountInfoSuccessEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（15 键；限额元整数字符串）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"specific_type\":"
															+ "\"member_tag\",\"specific_id\":5,\"cycle_type\":2,\"start_time\":1765332000,\"end_time\""
															+ ":1765418400,\"discount\":90,\"status\":1,\"created\":1764892800,\"updated\":null,\"speci"
															+ "fic_name\":\"高价值会员\",\"start_date\":\"2026-12-10\",\"end_date\":\"2026-12-11\",\"limit_t"
															+ "otal_money\":\"100\"}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 缺失/非数字/查无（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【specific.crowd.discount.info】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "specific.crowd.discount.info")
	@GetMapping(value = "/discountInfo", name = "定向促销详情")
	public ResponseEntity<ApiResult<Object>> getSpecificCrowdDiscountInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String id) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Object payload = specificCrowdDiscountCreateService.getSpecificCrowdDiscountInfo(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@DataPass
	@Operation(
			summary = "定向促销日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参 7 query：activity_id（**缺省 null → WHERE activity_id IS NULL**；空串 → =''；数字 → eq；非数字 → 原样字符串 eq）、"
							+ "mobile（会员手机号精确查会员转 user_id 筛选，**查无 → {total_count:0,list:[]}**）、order_id（空/0 忽略；trim eq）、"
							+ "time_start_begin/end（空/0 忽略；须整数秒否则 422「时间筛选格式不正确」；created ≥begin / <end）、"
							+ "page（缺省 1，＜1 回退 1）、pageSize（**缺省 -1 → ≤0 全量返回不分页**；>0 分页；非整数 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**，行恒 12 键（discount_fee 分；无 updated；"
							+ "user_mobile 解密明文，普通分支查无 → \"-\"）。**@DataPass：X-Datapass-Block 头/属性/query truthy → user_mobile 掩码"
							+ "（前3+******+第10位起；- 不掩码）**。只读；GET 不触发 @ShopLog。"
							+ "@Activated(specific.crowd.discount.loglist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "specific.crowd.discount.loglist")
	@Parameter(
			name = "activity_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "活动 ID 筛选（**缺省 → activity_id IS NULL**；空串 → =''；数字 → 精确 eq；非数字 → 原样字符串 eq）",
			schema = @Schema(type = "string"),
			example = "1")
	@Parameter(
			name = "mobile",
			in = ParameterIn.QUERY,
			required = false,
			description = "会员手机号（精确查会员转 user_id；查无会员 → 空结果；命中时行 user_mobile 取该会员解密手机号）",
			schema = @Schema(type = "string"),
			example = "13800138000")
	@Parameter(
			name = "order_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "订单号（空/0 → 忽略；否则 trim 精确 eq）",
			schema = @Schema(type = "string"),
			example = "202612040001")
	@Parameter(
			name = "time_start_begin",
			in = ParameterIn.QUERY,
			required = false,
			description = "创建时间下界（Unix 秒，含；空/0 忽略；非整数 → 嵌入 422「时间筛选格式不正确」）",
			schema = @Schema(type = "string"),
			example = "1764806400")
	@Parameter(
			name = "time_start_end",
			in = ParameterIn.QUERY,
			required = false,
			description = "创建时间上界（Unix 秒，不含；空/0 忽略；非整数 → 嵌入 422）",
			schema = @Schema(type = "string"),
			example = "1765418400")
	@Parameter(
			name = "page",
			in = ParameterIn.QUERY,
			required = false,
			description = "页码（缺省 1；＜1 回退 1；仅 pageSize>0 生效；非整数 → 嵌入 422「页码格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "1"),
			example = "1")
	@Parameter(
			name = "pageSize",
			in = ParameterIn.QUERY,
			required = false,
			description = "每页条数（**缺省 -1；≤0 → 全量返回不分页**；>0 分页；非整数 → 嵌入 422「每页条数格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "-1"),
			example = "-1")
	@Parameter(
			name = "X-Datapass-Block",
			in = ParameterIn.HEADER,
			required = false,
			description = "数据脱敏开关（truthy（非空/0/false）→ user_mobile 掩码；亦可经 x-datapass-block 属性/query 传入）",
			schema = @Schema(type = "string"),
			example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 12 键）。"
								+ "参数失败：data.status_code=422（时间筛选/页码/每页条数 格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSpecificCrowdDiscountLogSuccessEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountLogBizFailEnvelopeDoc.class,
													PromotionsSpecificCrowdDiscountLogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（明文手机号）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
															+ "any_id\":1,\"user_id\":1001,\"order_id\":\"202612040001\",\"discount_fee\":1000,\"activi"
															+ "ty_id\":1,\"specific_id\":5,\"specific_name\":\"高价值会员\",\"activity_month\":\"2026-12\","
															+ "\"action_type\":\"plus\",\"created\":1764892800,\"user_mobile\":\"13800138000\"}]}}"),
									@ExampleObject(
											name = "masked",
											summary = "X-Datapass-Block=1（手机号掩码）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
															+ "any_id\":1,\"user_id\":1001,\"order_id\":\"202612040001\",\"discount_fee\":1000,\"activi"
															+ "ty_id\":1,\"specific_id\":5,\"specific_name\":\"高价值会员\",\"activity_month\":\"2026-12\","
															+ "\"action_type\":\"plus\",\"created\":1764892800,\"user_mobile\":\"138******00\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无日志 / mobile 查无会员",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间筛选非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间筛选格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【specific.crowd.discount.loglist】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "specific.crowd.discount.loglist")
	@GetMapping(value = "/discountLogList", name = "定向促销日志")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSpecificcrowddiscountLogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "activity_id", required = false) String activityId,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "order_id", required = false) String orderId,
			@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "-1") String pageSize) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		boolean datapassBlocked = (resolveDatapassBlock(request) == 1);
		Map<String, Object> data =
				specificCrowdDiscountCreateService.getSpecificcrowddiscountLogList(
						companyId,
						activityId,
						mobile,
						orderId,
						timeStartBegin,
						timeStartEnd,
						page,
						pageSize,
						datapassBlocked);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int resolveDatapassBlock(HttpServletRequest request) {
		if (truthyDatapassToken(request.getHeader("X-Datapass-Block"))) {
			return 1;
		}
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Boolean b && b) {
			return 1;
		}
		if (attr != null && truthyDatapassToken(attr.toString())) {
			return 1;
		}
		return truthyDatapassToken(request.getParameter("x-datapass-block")) ? 1 : 0;
	}

	private static boolean truthyDatapassToken(String v) {
		if (v == null) {
			return false;
		}
		String t = v.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equals(t)) {
			return false;
		}
		return !"false".equalsIgnoreCase(t);
	}
}
