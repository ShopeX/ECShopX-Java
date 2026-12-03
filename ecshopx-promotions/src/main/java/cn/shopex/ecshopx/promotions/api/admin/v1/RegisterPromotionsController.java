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
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.RegisterDistributorCreateService;
import cn.shopex.ecshopx.promotions.service.RegisterPointConfigService;
import cn.shopex.ecshopx.promotions.service.RegisterPromotionsConfigReadService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterConfigSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRegisterPointSaveSuccessEnvelopeDoc;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-注册有礼", description = "注册积分/返佣配置与注册分销员活动（promotions register）")
@RestController("promotionsAdminV1RegisterPromotions")
@RequestMapping("/api/v1/promotions")
public class RegisterPromotionsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final RegisterPointConfigService registerPointConfigService;
	private final RegisterDistributorCreateService registerDistributorCreateService;
	private final RegisterPromotionsConfigReadService registerPromotionsConfigReadService;
	private final LangueProperties langueProperties;

	public RegisterPromotionsController(
			RegisterPointConfigService registerPointConfigService,
			RegisterDistributorCreateService registerDistributorCreateService,
			RegisterPromotionsConfigReadService registerPromotionsConfigReadService,
			LangueProperties langueProperties) {
		this.registerPointConfigService = registerPointConfigService;
		this.registerDistributorCreateService = registerDistributorCreateService;
		this.registerPromotionsConfigReadService = registerPromotionsConfigReadService;
		this.langueProperties = langueProperties;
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
			summary = "注册引导营销配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：register_type（**\"all\" → {general,membercard} 双键对象**（id DESC LIMIT 100 内每类型取最新；"
							+ "缺失类型补 7 键占位行；公司无任何行 → []）；其他值/缺省 → 单类型（空白回退 general；id ASC LIMIT 1；查无 → []）；"
							+ "general/membercard 行做 ad_pic/ad_title 多语言覆盖（**distributor 不覆盖**；langTag 由 CountryCodeLocaleFilter）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 三形态（all 对象/单类型 8 键行/[]）；"
							+ "行恒 8 键（is_open 字符串；promotions_value/register_jump_path DB JSON 解析，空/非法 → []）。"
							+ "副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.register.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data all → {general,membercard}（DB 行/占位行）；单类型 → 8 键行；查无 → []。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterConfigSuccessEnvelopeDoc.class,
													PromotionsRegisterConfigActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "单类型（缺省 general；8 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"is_open\":\"true\","
															+ "\"register_type\":\"general\",\"ad_title\":\"注册有礼\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\","
															+ "\"promotions_value\":{\"point\":10},\"register_jump_path\":[]}}"),
									@ExampleObject(
											name = "success-all",
											summary = "all（general DB 行 + membercard 占位 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"general\":{\"id\":1,\"company_id\":1,\"is_open\":\"true\","
															+ "\"register_type\":\"general\",\"ad_title\":\"注册有礼\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\","
															+ "\"promotions_value\":{\"point\":10},\"register_jump_path\":[]},\"membercard\":{\"ad_pic\":\"\","
															+ "\"ad_title\":\"\",\"company_id\":\"\",\"id\":\"\",\"is_open\":\"false\",\"promotions_value\":[],\"register_type\":\"\"}}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无（data=[]）",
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
	@Parameter(in = ParameterIn.QUERY, name = "register_type",
			description = "注册类型（\"all\" → general+membercard 双键对象；general/membercard/distributor 单类型；空白/缺省回退 general；查无 → []）",
			schema = @Schema(type = "string", defaultValue = "general"), example = "general")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；general/membercard 行 ad_pic/ad_title 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.register.get")
	@GetMapping(value = "/register", name = "注册引导营销配置")
	public ResponseEntity<ApiResult<Object>> getRegisterPromotionsConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "register_type", required = false) String registerType) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String requestLangTag = RequestLangTag.current(langueProperties);
		Object data =
				registerPromotionsConfigReadService.getRegisterPromotionsConfig(
						companyId, registerType, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存注册引导营销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：**ad_title 必填非空**（null/空白/\"0\"/0 → 422）；"
							+ "is_open 宽松真时 ad_pic 必填（422「请选择广告图」）；**is_open 键缺失控制器补 \"false\"**。"
							+ "id 有效 → 更新（非数字 422/查无 422），否则新建；register_type 缺省 general；"
							+ "**distributor 类型须 distributor_id 非空列表**（元素 Long），全删重建 distributor_promotions（promotion_type=register）。"
							+ "promotions_value 键存在才写（JSON 序列化）；register_jump_path 恒写（null → \"[]\"，须对象/数组）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：UPSERT register_promotions + 多语言 ad_title/ad_pic + distributor 关联重建；无异步。POST 触发 @ShopLog。"
							+ "@Activated(**Promotions.register.add**，别名首字母大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.register.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsRegisterConfigSaveBodyDoc.class),
											examples = {
													@ExampleObject(
															name = "save-general",
															summary = "普通注册开启送 10 积分",
															value =
																	"{\"ad_title\":\"注册有礼\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"is_open\":\"true\","
																			+ "\"register_type\":\"general\",\"promotions_value\":{\"point\":10},\"register_jump_path\":[]}"),
													@ExampleObject(
															name = "save-distributor",
															summary = "分销商注册（须分销商列表）",
															value =
																	"{\"ad_title\":\"分销商招募\",\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"is_open\":true,"
																			+ "\"register_type\":\"distributor\",\"distributor_id\":[5,6]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（8 条文案族见 BizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterConfigSaveSuccessEnvelopeDoc.class,
													PromotionsRegisterConfigSaveBizFailEnvelopeDoc.class,
													PromotionsRegisterConfigSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "广告标题缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写广告标题\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ad-pic",
											summary = "开启但无广告图（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择广告图\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor 未选分销商（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择分销商\",\"status_code\":422}}"),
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
	@PostMapping(value = "/register", name = "保存注册引导营销")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveRegisterPromotionsConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		if (!merged.containsKey("is_open")) {
			merged.put("is_open", "false");
		}
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		registerDistributorCreateService.saveRegisterPromotionsConfig(companyId, merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "注册积分配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：type（可选，**原样拼 Redis 键 registerPoint:{companyId}:{type}**，缺省空串；不校验枚举）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "键缺失/空 → **默认恒 3 键 {is_open:false,point:0,type:\"point\"}**；"
							+ "命中 → 保存 payload JSON 原样透传（恒含 point/rebate；is_open/type 保存时传过才有；字符串输入保留整数字符串形态）。"
							+ "Redis 读失败 → 422「注册积分配置读取失败」；JSON 非法 → 422「注册积分配置格式错误」（硬编码中文）。"
							+ "副作用：无（只读 Redis）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.register.point.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.register.point.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 未配置默认 3 键 / 已配置保存 payload 透传。"
								+ "业务失败：data.status_code=422（注册积分配置读取失败 / 注册积分配置格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterPointGetSuccessEnvelopeDoc.class,
													PromotionsRegisterPointGetBizFailEnvelopeDoc.class,
													PromotionsRegisterPointGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（保存 payload 透传；数字输入形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true,\"type\":\"point\",\"point\":10,\"rebate\":5}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（默认 3 键，无 rebate）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"point\":0,\"type\":\"point\"}}"),
									@ExampleObject(
											name = "fail-read",
											summary = "Redis 读失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"注册积分配置读取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.register.point.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "type",
			description = "配置类型（原样拼 Redis 键 registerPoint:{companyId}:{type}；缺省空串；不校验枚举，保存/读取须一致）",
			schema = @Schema(type = "string"), example = "point")
	@Activated(routeAlias = "promotions.register.point.get")
	@GetMapping(value = "/point", name = "注册积分配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegisterPointConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Map<String, Object> data = registerPointConfigService.getRegisterPointConfig(companyId, type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存注册积分",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：payload 仅收 is_open/type/point/rebate 四键。"
							+ "**point/rebate 必填整数形态**（整数字符串保留字符串、无小数位数字转 long；bool/null/空白/小数 → 各自 422；允许负数与 0）；"
							+ "is_open/type 键存在才写且原值透传；type 非 null → toString 拼 Redis 键。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：Redis SET registerPoint:{companyId}:{type} = payload JSON（**无 TTL 覆盖写**；无 DB、无异步）。POST 触发 @ShopLog。"
							+ "@Activated(**Promotions.register.point.add**，别名首字母大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.register.point.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsRegisterPointSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "开启注册送 10 分、返上级 5 分",
															value = "{\"is_open\":true,\"type\":\"point\",\"point\":10,\"rebate\":5}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（注册赠送积分必须为整数 / 注册返上级积分必须为整数 / 注册积分配置保存失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRegisterPointSaveSuccessEnvelopeDoc.class,
													PromotionsRegisterPointSaveBizFailEnvelopeDoc.class,
													PromotionsRegisterPointSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-point",
											summary = "point 非整数形态（嵌入 422）",
											value = "{\"data\":{\"message\":\"注册赠送积分必须为整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rebate",
											summary = "rebate 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"注册返上级积分必须为整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 写失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"注册积分配置保存失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.register.point.add】\","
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
	@Activated(routeAlias = "Promotions.register.point.add")
	@PostMapping(value = "/point", name = "保存注册积分")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveRegisterPointConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		registerPointConfigService.saveRegisterPointConfig(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
