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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveBizFailDataDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterDistributorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPromotionListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPromotionListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPromotionInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPromotionInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.PromotionRegisterDistributorListService;
import cn.shopex.ecshopx.promotions.service.RegisterDistributorCreateService;
import cn.shopex.ecshopx.promotions.service.RegisterDistributorDeleteService;
import cn.shopex.ecshopx.promotions.service.RegisterDistributorPromotionListService;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-注册促销", description = "注册促销分销商注册/列表/详情/删除/可选店铺（promotions register）")
@RestController("promotionsAdminV1Register")
@RequestMapping("/api/v1/promotions")
public class RegisterController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final int DEFAULT_PAGE = 1;
	private static final int DEFAULT_PAGE_SIZE = 10;
	private static final int MAX_PAGE_SIZE = 200;

	private final RegisterDistributorCreateService registerDistributorCreateService;
	private final PromotionRegisterDistributorListService promotionRegisterDistributorListService;
	private final RegisterDistributorPromotionListService registerDistributorPromotionListService;
	private final RegisterDistributorDeleteService registerDistributorDeleteService;
	private final LangueProperties langueProperties;

	public RegisterController(
			RegisterDistributorCreateService registerDistributorCreateService,
			PromotionRegisterDistributorListService promotionRegisterDistributorListService,
			RegisterDistributorPromotionListService registerDistributorPromotionListService,
			RegisterDistributorDeleteService registerDistributorDeleteService,
			LangueProperties langueProperties) {
		this.registerDistributorCreateService = registerDistributorCreateService;
		this.promotionRegisterDistributorListService = promotionRegisterDistributorListService;
		this.registerDistributorPromotionListService = registerDistributorPromotionListService;
		this.registerDistributorDeleteService = registerDistributorDeleteService;
		this.langueProperties = langueProperties;
	}

	private static boolean filterValuePresent(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b.booleanValue();
		}
		if (v instanceof Number n) {
			return n.doubleValue() != 0.0d;
		}
		if (v instanceof CharSequence s) {
			String t = s.toString().trim();
			if (t.isEmpty() || "0".equals(t)) {
				return false;
			}
			return true;
		}
		String t = String.valueOf(v).trim();
		if (t.isEmpty() || "0".equals(t)) {
			return false;
		}
		return true;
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
			summary = "注册促销分销商",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：与保存注册引导营销共用校验/落库（persistRegisterPromotion）；"
							+ "差异：**register_type 缺失/无效控制器补 \"distributor\"**（默认触发分销商关联重建，distributor_id 必填非空 Long 列表）；"
							+ "is_open 不自动补键（缺失存储归一 \"false\"）。ad_title 必填；is_open 宽松真时 ad_pic 必填；id 有效 → 更新否则新建。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：UPSERT register_promotions + 多语言 ad 字段 + distributor_promotions 全删重建（promotion_type=register）；无异步。POST 触发 @ShopLog。"
							+ "@Activated(**Promotions.register.add**，与保存注册引导营销同别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.distributor.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsRegisterDistributorCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "分销商注册（register_type 可省略，默认 distributor）",
															value =
																	"{\"ad_title\":\"分销商招募\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"is_open\":true,"
																			+ "\"distributor_id\":[5,6]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（8 条文案族，同保存注册引导营销）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterDistributorCreateSuccessEnvelopeDoc.class,
													PromotionsRegisterDistributorCreateBizFailEnvelopeDoc.class,
													PromotionsRegisterDistributorCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "未选分销商（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择分销商\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "广告标题缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写广告标题\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.register.add】\","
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
	@Activated(routeAlias = "Promotions.register.add")
	@PostMapping(value = "/register/distributor", name = "注册促销分销商")
	public ResponseEntity<ApiResult<Map<String, Object>>> createRegister(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		if (!merged.containsKey("register_type") || !filterValuePresent(merged.get("register_type"))) {
			merged.put("register_type", "distributor");
		}
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String requestLangTag = RequestLangTag.current(langueProperties);
		registerDistributorCreateService.createRegister(companyId, merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "注册促销列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2 query：page（空/0/非数字/≤0 回退 1，≥1 钳制）、pageSize（回退 10，**钳制 1-200**）。"
							+ "仅 register_type=distributor 行；id ASC，DB 分页；ad_pic/ad_title 多语言覆盖（langTag 由 CountryCodeLocaleFilter）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "行 8 基础键 + **条件 distributor_id 包装 {ids,list}**（ids=全部关联去重保序；list=店铺 key/label **created DESC 前 100 条**，label 查无 \"\"）。"
							+ "副作用：无（只读 + 多语言/店铺格式化 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.register.get，复用配置读取别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.distributor.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 8-9 键）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterPromotionListSuccessEnvelopeDoc.class,
													PromotionsRegisterPromotionListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "注册促销列表（distributor_id 包装 ids+list）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
																	+ "any_id\":1,\"is_open\":\"true\",\"register_type\":\"distributor\",\"ad_title\":\"分销商招募\""
																	+ ",\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"promotions_value\":[],\"register_jump_p"
																	+ "ath\":[],\"distributor_id\":{\"ids\":[5,6],\"list\":[{\"key\":5,\"label\":\"旗舰店\"},{\"ke"
																	+ "y\":6,\"label\":\"\"}]}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.register.get】\","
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
			description = "页码（空/0/非数字/≤0 回退 1；≥1 钳制）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（空/0/非数字/≤0 回退 10；钳制 1-200）",
			schema = @Schema(type = "string", defaultValue = "10"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；ad_pic/ad_title 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.register.get")
	@GetMapping(value = "/register/distributor", name = "注册促销列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegisterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		int p = parsePageParam(page);
		int ps = parsePageSizeParam(pageSize);
		String lang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = registerDistributorPromotionListService.getRegisterList(companyId, p, ps, lang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePageParam(String raw) {
		Integer v = parsePositiveIntOrNull(raw);
		if (v == null) {
			return DEFAULT_PAGE;
		}
		return Math.max(1, v);
	}

	private static int parsePageSizeParam(String raw) {
		Integer v = parsePositiveIntOrNull(raw);
		if (v == null) {
			return DEFAULT_PAGE_SIZE;
		}
		return Math.min(Math.max(1, v), MAX_PAGE_SIZE);
	}

	/** null = 使用调用方默认值（空、空白、"0"、非数字、<=0） */
	private static Integer parsePositiveIntOrNull(String raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return null;
		}
		int v;
		try {
			v = Integer.parseInt(t);
		} catch (NumberFormatException e) {
			return null;
		}
		if (v <= 0) {
			return null;
		}
		return v;
	}

	@Operation(
			summary = "注册促销详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（空白/非数字/company+distributor 类型+id 查无 → **成功 data=[]，不报错**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 查有为 8-9 键行"
							+ "（8 基础键 + 条件 distributor_id 包装 {ids,list}，list=店铺 key/label created DESC 前 100 条）；"
							+ "**DB 原值不做多语言覆盖（与列表端点不同）**。"
							+ "副作用：无（只读 + 店铺格式化 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.register.get，复用读取别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.distributor.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 查有为 8-9 键行，id 非法/查无为 []。"
								+ "**本方法自身无 422/500 分支**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterPromotionInfoSuccessEnvelopeDoc.class,
													PromotionsRegisterPromotionInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（8-9 键；distributor_id 包装）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"is_open\":\"true\","
															+ "\"register_type\":\"distributor\",\"ad_title\":\"分销商招募\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\","
															+ "\"promotions_value\":[],\"register_jump_path\":[],\"distributor_id\":{\"ids\":[5,6],"
															+ "\"list\":[{\"key\":5,\"label\":\"旗舰店\"}]}}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.register.get】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "注册促销 ID（数字字符串；空白/非数字/查无（含非 distributor 类型）→ 成功 data=[]，不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.register.get")
	@GetMapping(value = "/register/distributor/{id}", name = "注册促销详情")
	public ResponseEntity<ApiResult<Object>> getRegisterInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Object body = registerDistributorPromotionListService.getRegisterInfo(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "删除注册促销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（空白/非数字/DELETE 0 行 → **嵌入 500**{\"data\":{message:删除的数据不存在,status_code:500}}，HTTP 仍 200，硬编码）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：**物理 DELETE** register_promotions（company+register_type=distributor+id）+ "
							+ "DELETE distributor_promotions 关联（promotion_type=register）；无异步任务。DELETE 触发 @ShopLog。"
							+ "@Activated(promotions.register.get，复用读取别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.distributor.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：**data.status_code=500**「删除的数据不存在」（HTTP 仍 200，无 code 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterDistributorDeleteSuccessEnvelopeDoc.class,
													PromotionsRegisterDistributorDeleteBizFailEnvelopeDoc.class,
													PromotionsRegisterDistributorDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/DELETE 0 行（嵌入 500，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"删除的数据不存在\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.register.get】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "注册促销 ID（数字字符串；空白/非数字/查无（含非 distributor 类型）→ 嵌入 500「删除的数据不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.register.get")
	@DeleteMapping(value = "/register/distributor/{id}", name = "删除注册促销")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteRegister(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		registerDistributorDeleteService.deleteRegister(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "分销商列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 可选 query：id（经 request.getParameter 读取，取首个可解析 Long；提供时排除该 promotion_id 的已注册关联——编辑场景保留自身店铺）。"
							+ "过滤：company_id + is_valid=true + **NOT IN 已注册 register 促销的店铺**；created DESC；**固定第 1 页 100 条，无分页参数**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（Integer）；"
							+ "行复用 DistributionAdminListRow（81 固定键 + store_address/store_name/phone/rate + selfDeliveryRule 自配送配置）。"
							+ "副作用：无（只读 + 自配送 Redis lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.register.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.distributor.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（店铺行，前 100 条）/total_count。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterDistributorListSuccessEnvelopeDoc.class,
													PromotionsRegisterDistributorListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可选店铺（行全量键见 DistributionAdminListRow；此处摘要示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"distributor_id\":1,\"name\":\"示例店铺\",\"store_name\":\"示例店铺\","
															+ "\"is_valid\":true,\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,"
															+ "\"freight_fee\":0,\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},"
															+ "{\"selected\":false,\"full\":0,\"freight_fee\":0}]}}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可注册店铺",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.register.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "注册促销 ID（可选；取首个可解析 Long；提供时该 promotion 的已注册店铺不再被排除——编辑场景）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.register.get")
	@GetMapping(value = "/distributor", name = "分销商列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		return ResponseEntity.ok(
				ApiResult.ok(promotionRegisterDistributorListService.getDistributorList(companyId, request)));
	}
}
