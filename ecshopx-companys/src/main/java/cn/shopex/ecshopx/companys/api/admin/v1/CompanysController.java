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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.PrivacySettingData;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.SetDomainSettingData;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.UpdateCompanyInfoData;
import cn.shopex.ecshopx.companys.service.CompanysInfoUpdateService;
import cn.shopex.ecshopx.companys.service.CompanysResourcesListService;
import cn.shopex.ecshopx.companys.service.domain.CompanysDomainSettingService;
import cn.shopex.ecshopx.companys.service.privacy.CompanysPrivacySettingService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivateInfoService;
import cn.shopex.ecshopx.companys.service.activation.CompanyLicenseCreateService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.companys.service.setting.CompanySettingReadService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysActivateInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysApplicationsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyActivateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyActivateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanySettingInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDomainSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDomainSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDomainSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPrivacySettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPrivacySettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPrivacySettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysResourcesListSuccessEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 企业账号（管理端）", description = "企业激活、企业信息/域名/隐私设置与授权应用/资源查询")
@AdminAuth
@ShopLog
@RestController("companysAdminV1Companys")
@RequestMapping("/api/v1")
public class CompanysController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final CompanysActivationService companysActivationService;
	private final CompanysInfoUpdateService companysInfoUpdateService;
	private final CompanyLicenseCreateService companyLicenseCreateService;
	private final CompanysDomainSettingService companysDomainSettingService;
	private final CompanysPrivacySettingService companysPrivacySettingService;
	private final CompanysActivateInfoService companysActivateInfoService;
	private final CompanysResourcesListService companysResourcesListService;
	private final CompanySettingReadService companySettingReadService;

	public CompanysController(
			CompanysActivationService companysActivationService,
			CompanysInfoUpdateService companysInfoUpdateService,
			CompanyLicenseCreateService companyLicenseCreateService,
			CompanysDomainSettingService companysDomainSettingService,
			CompanysPrivacySettingService companysPrivacySettingService,
			CompanysActivateInfoService companysActivateInfoService,
			CompanysResourcesListService companysResourcesListService,
			CompanySettingReadService companySettingReadService) {
		this.companysActivationService = companysActivationService;
		this.companysInfoUpdateService = companysInfoUpdateService;
		this.companyLicenseCreateService = companyLicenseCreateService;
		this.companysDomainSettingService = companysDomainSettingService;
		this.companysPrivacySettingService = companysPrivacySettingService;
		this.companysActivateInfoService = companysActivateInfoService;
		this.companysResourcesListService = companysResourcesListService;
		this.companySettingReadService = companySettingReadService;
	}

	@Operation(
			summary = "系统激活",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（jwt 缺失报「授权信息有误」ResourceException；"
							+ "company_id 缺失/≤0/非数字报「企业信息有误」BadRequestException，均 **HTTP 200+422，非 401**）。"
							+ " 无 @Activated。双通道：query 首个非空白值并入、body 覆盖后取 4 键白名单"
							+ "（active_code/shop_num/source/available_days），**服务端仅读 active_code**（其余 3 键忽略）。"
							+ " 校验链：active_code trim 非空（「激活信息有误」）→ 企业存在（「无相关企业信息」）→"
							+ " companys.passport_uid 非空（「登录信息有误」）。"
							+ " **第三方调用**：许可证网关（common.system-is-saas=true 走 SaaS license-url；否则独立部署"
							+ " independent-license-url + 证书表单）；网关失败/非 0 码取 message_zh，缺省「许可证校验失败」；"
							+ "独立部署 failure_time 非法报「许可证返回时间格式无效」。"
							+ " 门店数=许可证 store 缺省 1（0 报「激活门店数有误」）；天数=days 缺省 5，failure_time 存在时"
							+ " floor((failure_time-now)/86400)（0 报「激活天数有误！」）。"
							+ " 副作用（@Transactional）：INSERT resources（source 固定 purchased、resource_name={N}店版、"
							+ "active_code 加密）+ INSERT activate_log + UPDATE companys.expired_at（取最新有效资源）；"
							+ "事务外写 Redis companyActivateInfo:{sha1(companyId)} 与 AuthorizeActivation:{sha1(companyId)}"
							+ " hash；发布 CompanyActivatedEvent。成功 data=资源包 15 键。",
			operationId = "company.activate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "系统激活请求体（4 键白名单；仅 active_code 生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCompanyActivateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "activate",
															summary = "提交激活码（其余 3 键服务端忽略）",
															value = "{\"active_code\":\"ABCD-1234-EFGH-5678\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=新建资源包 15 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误 / 企业信息有误 / 激活信息有误 /"
								+ " 无相关企业信息 / 登录信息有误 / 许可证校验失败或网关 message_zh / 许可证返回时间格式无效 /"
								+ " 激活门店数有误 / 激活天数有误！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCompanyActivateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "激活成功（data 15 键全量，active_code 为加密串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"resource_id\":10,"
															+ "\"resource_name\":\"1店版\",\"company_id\":1,\"eid\":\"\","
															+ "\"passport_uid\":\"10001\",\"shop_num\":1,\"left_shop_num\":1,"
															+ "\"source\":\"purchased\",\"available_days\":365,"
															+ "\"active_at\":1700000000,\"expired_at\":1731536000,"
															+ "\"active_code\":\"a1B2c3D4e5F6g7H8\",\"issue_id\":\"\","
															+ "\"goods_code\":\"\",\"product_code\":\"\"}}"),
									@ExampleObject(
											name = "fail-active-code",
											summary = "active_code 缺失/空白（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"激活信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-gateway",
											summary = "许可证网关校验失败（message_zh 缺省文案）",
											value = "{\"data\":{\"message\":\"许可证校验失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-passport",
											summary = "企业 passport_uid 为空",
											value = "{\"data\":{\"message\":\"登录信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException/BadRequestException → HTTP 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；本方法无 @Activated，无路由别名权限门。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-inactive",
												summary = "企业未激活（拦截器）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用、Redis 写入异常；网关 HTTP/解析异常已降级为 422「许可证校验失败」）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(value = "/company/activate", name = "系统激活")
	public ResponseEntity<ApiResult<Map<String, Object>>> active(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> params = new LinkedHashMap<>();
		for (String k : new String[] {"active_code", "shop_num", "source", "available_days"}) {
			if (merged.containsKey(k)) {
				params.put(k, merged.get(k));
			}
		}
		Map<String, Object> result = companyLicenseCreateService.createCompanyLicense(params, jwt);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取激活信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT company_id（缺失/≤0/非数字抛"
							+ " ResourceException「授权信息有误」→ **HTTP 200+422，非 401**）。无 @Activated（不做路由别名权限门）。"
							+ " 无显式入参。data 20 键：开源版固定值（valid 字符串 \"true\"、is_valid true、expired_at 固定"
							+ " 2037-01-01 系统时区 Unix 秒、desc/source/resouce_id（拼写）/license.show_expier_tip=0、"
							+ "due_reminder 恒 false）+ 运行环境（java/os/web_server/db_version/lumen_version（实为 Spring Boot）/"
							+ "redis_version/app_url/disk_driver）+ product_model（companys.menu_type 映射，回落 common.product-model"
							+ " 缺省 platform）+ h5_url（common.h5-base-url 去首尾斜杠 + ?company_id={id}）"
							+ " + version（license.gateway.version 优先，否则 info.app.version，构建期为 pom revision）。"
							+ " 副作用：无写库；只读 companys.menu_type、SELECT VERSION()、Redis INFO server"
							+ "（Redis 异常静默归空串；**DB 异常未捕获 → HTTP 500**）。",
			operationId = "company.activate.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=激活信息 20 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysActivateInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开源版激活信息（data 20 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"product_model\":\"platform\",\"valid\":\"true\",\"is_valid\":true,"
															+ "\"expired_at\":2114352000,\"desc\":\"ecshopX开源商业版本\","
															+ "\"resouce_id\":0,\"source\":\"opensource\","
															+ "\"h5_url\":\"https://h5.example.com?company_id=1\","
															+ "\"due_reminder\":false,\"version\":\"5.7.0\","
															+ "\"java_runtime_version\":\"17.0.10\",\"os\":\"Mac OS X\","
															+ "\"web_server\":\"Undertow - 2.3.10.Final\",\"db_version\":\"8.0.36\","
															+ "\"lumen_version\":\"3.5.0\",\"app_url\":\"https://shop.example.com\","
															+ "\"disk_driver\":\"local\",\"redis_version\":\"7.2.4\","
															+ "\"license\":{\"show_expier_tip\":0}}}"),
									@ExampleObject(
											name = "fail-jwt",
											summary = "JWT 缺失/company_id 非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"授权信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException → HTTP 200+422「授权信息有误」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；本方法无 @Activated，无路由别名权限门。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-inactive",
												summary = "企业未激活（拦截器）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 SELECT VERSION()/menu_type 查询数据库不可用；Redis INFO 异常已静默归空串）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/company/activate", name = "获取激活信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivateInfo(@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		Object v = jwt.get("company_id");
		if (v == null) {
			throw new ResourceException("授权信息有误");
		}
		long companyId;
		try {
			companyId = v instanceof Number ? ((Number) v).longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("授权信息有误");
		}
		if (companyId <= 0L) {
			throw new ResourceException("授权信息有误");
		}
		Map<String, Object> body = companysActivateInfoService.getActivateInfo(companyId, request);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "获取授权应用",
			description =
					"鉴权面 admin：AdminAuth 拦截器（本方法**不读 Operator JWT**，无 company_id 校验）。无 @Activated。"
							+ " 无显式入参。data 恒 6 个布尔开关（mobile_cashier/adapay/pointsmall/marketing_center/"
							+ "employee_purchase/seckill），当前实现固定全 true（未接许可证数据源）。"
							+ " 副作用：无（纯内存固定映射，无 DB/Redis/第三方）。无业务失败分支。",
			operationId = "company.applications.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。ApiResult code=200、msg=success、data=授权应用开关 6 键（固定全 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysApplicationsSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "授权应用开关（6 键全量）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"mobile_cashier\":true,"
																+ "\"adapay\":true,\"pointsmall\":true,\"marketing_center\":true,"
																+ "\"employee_purchase\":true,\"seckill\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "鉴权失败（拦截器阶段）：401 Dingo 信封（本方法无控制器级 JWT 校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；本方法无 @Activated，无路由别名权限门。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-inactive",
												summary = "企业未激活（拦截器）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（本方法为纯内存映射，正常不可达）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/company/applications", name = "获取授权应用")
	public ResponseEntity<ApiResult<Map<String, Object>>> getApplications() {
		return ResponseEntity.ok(ApiResult.ok(companysActivationService.getApplications()));
	}

	@Operation(
			summary = "获取当前可用资源包列表",
			parameters = {
				@Parameter(
						name = "page_no",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（request.getParameter 直读；缺失/空白/\"0\"/非数字/≤0 均归 1，不报错）",
						example = "1"),
				@Parameter(
						name = "page_size",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（直读；缺失/空白/\"0\"/≤0 归 100000；**非数字报「参数格式错误」HTTP 200+422**）",
						example = "20"),
				@Parameter(
						name = "is_valid",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "仅有效资源过滤（trim 非空且非 \"0\" 即生效：left_shop_num≥0 且 expired_at>当前秒）",
						example = "1"),
				@Parameter(
						name = "left_shop_min",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "可用门店数下限（键出现即解析 int，非法报「参数格式错误」；与 max 同传：≥min 且 <max；仅 min：≥min）",
						example = "1"),
				@Parameter(
						name = "left_shop_max",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "可用门店数上限（键出现即解析 int，非法报「参数格式错误」；**仅 max：≤max；与 min 同传：<max（不含）**）",
						example = "5"),
				@Parameter(
						name = "leftDays",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "剩余天数过滤（**camelCase 键**；trim 非空且非 \"0\" 生效：解析 int 且 >0，"
								+ "非法/≤0 报「参数格式错误」；expired_at ∈ (now, now+leftDays*86400)）",
						example = "30")
			},
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（jwt 缺失「授权信息有误」/company_id 缺失、≤0、"
							+ "非数字「无相关企业信息！」均 ResourceException → **HTTP 200+422，非 401**）。"
							+ " 6 个 query 参数均经 request.getParameter 直读（方法签名未声明）。"
							+ " 过滤组合见各参数说明；排序 expired_at 升序；total_count 全量 COUNT，无匹配 {total_count:0,list:[]}。"
							+ " **行=Resources 实体直序列化（15 键 camelCase，非 snake）**。"
							+ " 副作用：无（只读 resources 表）。",
			operationId = "company.resources")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list:[15 键 camelCase 行]}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误 / 无相关企业信息！ / 参数格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysResourcesListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "资源包列表（行 15 键 camelCase 全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{"
															+ "\"resourceId\":10,\"resourceName\":\"1店版\",\"companyId\":1,"
															+ "\"eid\":\"\",\"passportUid\":\"10001\",\"shopNum\":1,"
															+ "\"leftShopNum\":1,\"source\":\"purchased\",\"availableDays\":365,"
															+ "\"activeAt\":1700000000,\"expiredAt\":1731536000,"
															+ "\"activeCode\":\"a1B2c3D4e5F6g7H8\",\"issueId\":\"\","
															+ "\"goodsCode\":\"\",\"productCode\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "page_size/left_shop_*/leftDays 非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException → HTTP 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.resources】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "company.resources")
	@GetMapping(value = "/company/resources", name = "获取当前可用资源包列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getResourceList(
			@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		int page = parsePageNo(request);
		int limit = parsePageSize(request);
		boolean isValidFilter = queryTokenLooksPresent(request.getParameter("is_valid"));
		Map<String, String[]> paramMap = request.getParameterMap();
		boolean hasLeftShopMin = paramMap.containsKey("left_shop_min");
		boolean hasLeftShopMax = paramMap.containsKey("left_shop_max");
		CompanysResourcesListService.LeftShopFilterMode leftShopMode;
		Integer leftShopMinValue = null;
		Integer leftShopMaxValue = null;
		if (hasLeftShopMin && hasLeftShopMax) {
			leftShopMode = CompanysResourcesListService.LeftShopFilterMode.BOTH_MIN_MAX;
			try {
				leftShopMinValue = parseRequiredIntParam(request.getParameter("left_shop_min"));
				leftShopMaxValue = parseRequiredIntParam(request.getParameter("left_shop_max"));
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
		} else if (hasLeftShopMax && !hasLeftShopMin) {
			leftShopMode = CompanysResourcesListService.LeftShopFilterMode.MAX_ONLY;
			try {
				leftShopMaxValue = parseRequiredIntParam(request.getParameter("left_shop_max"));
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
		} else if (hasLeftShopMin && !hasLeftShopMax) {
			leftShopMode = CompanysResourcesListService.LeftShopFilterMode.MIN_ONLY;
			try {
				leftShopMinValue = parseRequiredIntParam(request.getParameter("left_shop_min"));
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
		} else {
			leftShopMode = CompanysResourcesListService.LeftShopFilterMode.NONE;
		}
		boolean leftDaysFilter = queryTokenLooksPresent(request.getParameter("leftDays"));
		Integer leftDaysParsed = null;
		if (leftDaysFilter) {
			try {
				int d = parseRequiredIntParam(request.getParameter("leftDays"));
				if (d <= 0) {
					throw new BadRequestException("参数格式错误");
				}
				leftDaysParsed = d;
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
		}
		Map<String, Object> body = companysResourcesListService.getResourceList(
				companyId,
				page,
				limit,
				isValidFilter,
				leftShopMode,
				leftShopMinValue,
				leftShopMaxValue,
				leftDaysFilter,
				leftDaysParsed);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "获取商品配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（jwt/company_id 缺失、≤0、非数字均"
							+ " ResourceException「授权信息有误」→ **HTTP 200+422，非 401**）。"
							+ " country_code：trim 非空原样作语言桶键（不校验支持语种），缺失/空白回落 zh-CN。"
							+ " 读 Redis wxShopsSetting:{sha1(companyId)}：命中语言桶 → 桶内 Map 透传"
							+ "（写入方归一化 5 键：country_code/logo/intro/brand_name/background）；"
							+ "无语言包装的平铺 payload（intro/logo/brand_name 至少一键非 Map）→ 整体透传；否则空。"
							+ " **存在自营店**（distribution_distributor.distributor_self=1 LIMIT 1）且切片非空时"
							+ "覆盖 brand_name/logo 为自营店 name/logo（null 归空串）。"
							+ " is_open_erp 恒有：共享 Redis ShopexerpSetting:{sha1(id)} 的 is_open（Boolean true/非 0 数值），"
							+ "缺失/解析失败 false。切片为空时 data 仅 {is_open_erp:false}。"
							+ " 副作用：无（只读 Redis/自营店行）。",
			operationId = "companys.setting")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=语言切片 5 键 + is_open_erp；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCompanySettingInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置微信小店展示（切片 5 键 + is_open_erp）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"country_code\":\"zh-CN\","
															+ "\"logo\":\"https://cdn.example.com/images/brand-logo.png\","
															+ "\"intro\":\"专注好物\",\"brand_name\":\"示例品牌\","
															+ "\"background\":\"https://cdn.example.com/images/brand-bg.png\","
															+ "\"is_open_erp\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/语言桶缺失（仅 is_open_erp）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open_erp\":false}}"),
									@ExampleObject(
											name = "fail-jwt",
											summary = "JWT/company_id 缺失或非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"授权信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException → HTTP 200+422「授权信息有误」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.setting】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 Redis/数据库不可用；缓存 JSON 损坏已静默归空）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "companys.setting")
	@GetMapping(value = "/companys/setting", name = "获取商品配置信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCompanySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "语言标签（trim 非空原样作语言桶键，不校验支持语种；缺失/空白回落 zh-CN）",
					example = "zh-CN")
			@RequestParam(name = "country_code", required = false) String countryCode) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		Object v = jwt.get("company_id");
		if (v == null) {
			throw new ResourceException("授权信息有误");
		}
		long companyId;
		try {
			companyId = v instanceof Number ? ((Number) v).longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("授权信息有误");
		}
		if (companyId <= 0L) {
			throw new ResourceException("授权信息有误");
		}
		String lang = !StringUtils.hasText(countryCode) ? "zh-CN" : countryCode.trim();
		return ResponseEntity.ok(ApiResult.ok(companySettingReadService.getCompanySetting(companyId, lang)));
	}

	@Operation(
			summary = "隐私更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT company_id（缺失/≤0/非数字"
							+ " ResourceException「无相关企业信息！」→ **HTTP 200+422，非 401**）。"
							+ " 双通道：query 首个非空白值并入、body 覆盖。语言：merged country_code toString+trim 非空原样作"
							+ " Redis key 后缀（**不校验支持语种**），缺失/空白回落 zh-CN。"
							+ " 2 键白名单 pc_privacy_content/h5_privacy_content：**键出现且非 null 才覆盖**"
							+ "（String.valueOf，空串也写入清空）；未传键保留现值；全部缺失等价原值回写。"
							+ " 副作用：先读 Redis PrivacySetting:{companyId}_{lang} 现值（无值/损坏为空串），patch 后整体"
							+ " SET 回写（序列化失败报「隐私设置缓存写入失败」HTTP 200+422；Redis 异常未捕获 → HTTP 500）。"
							+ " 成功 data=保存后完整内容 2 键。",
			operationId = "companys.setting.setp",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "隐私更新请求体（2 内容键 + country_code；非 null 才覆盖，未传键保留现值）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysPrivacySettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-privacy",
															summary = "更新两端隐私协议内容",
															value =
																	"{\"pc_privacy_content\":\"<p>PC 隐私协议（修订版）</p>\",\"h5_privacy_content\":\"<p>H5 隐私协议（修订版）</p>\",\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={pc_privacy_content,h5_privacy_content}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无相关企业信息！ / 隐私设置缓存写入失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPrivacySettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两内容键均更新（data 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"pc_privacy_content\":\"<p>PC 隐私协议（修订版）</p>\","
															+ "\"h5_privacy_content\":\"<p>H5 隐私协议（修订版）</p>\"}}"),
									@ExampleObject(
											name = "success-partial",
											summary = "仅更新 h5（pc 保留现值；首次设置时现值为空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"pc_privacy_content\":\"\","
															+ "\"h5_privacy_content\":\"<p>H5 隐私协议（修订版）</p>\"}}"),
									@ExampleObject(
											name = "fail-jwt",
											summary = "JWT company_id 缺失/非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT company_id 异常不走 401"
								+ "（ResourceException → HTTP 200+422「无相关企业信息！」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.setting.setp】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 Redis 读写不可用；序列化失败已捕获为 422）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "companys.setting.setp")
	@PostMapping(value = "/company/privacy_setting", name = "隐私更新")
	public ApiResult<PrivacySettingData> setPrivacySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			jwt = Map.of();
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object countryCode = merged.get("country_code");
		String lang;
		if (countryCode != null) {
			String s = countryCode.toString().trim();
			lang = StringUtils.hasText(s) ? s : "zh-CN";
		} else {
			lang = "zh-CN";
		}
		Map<String, Object> patch = new LinkedHashMap<>();
		for (String k : new String[] {"pc_privacy_content", "h5_privacy_content"}) {
			if (merged.containsKey(k) && merged.get(k) != null) {
				patch.put(k, merged.get(k));
			}
		}
		PrivacySettingData out = companysPrivacySettingService.setPrivacySetting(companyId, lang, patch);
		return ApiResult.ok(out);
	}

	@Operation(
			summary = "隐私获取",
			parameters = {
				@Parameter(
						name = "country_code",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语言标签（方法签名未声明，控制器经 request.getParameter 直读：trim 非空原样作为 "
								+ "Redis key 后缀，不校验支持语种；缺失/空白回落 zh-CN）",
						example = "zh-CN")
			},
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（jwt 缺失「授权信息有误」/company_id 缺失、≤0、"
							+ "非数字「无相关企业信息！」均 ResourceException → **HTTP 200+422，非 401**）。"
							+ " 语言：**直接读 query country_code**（trim 非空原样使用，**不做支持语种校验**；缺失/空白回落 zh-CN），"
							+ "作为 Redis key 后缀。读 Redis PrivacySetting:{companyId}_{lang}：无值/空白/JSON 损坏/解析 null →"
							+ " 两字段空串；命中取 pc_privacy_content/h5_privacy_content（String.valueOf，缺键空串）。"
							+ " data 恒 2 键。副作用：无（只读 Redis）。",
			operationId = "companys.setting.getp")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={pc_privacy_content,h5_privacy_content}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误 / 无相关企业信息！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPrivacySettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置隐私协议（data 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"pc_privacy_content\":\"<p>PC 隐私协议</p>\","
															+ "\"h5_privacy_content\":\"<p>H5 隐私协议</p>\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未设置/缓存损坏（两字段空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"pc_privacy_content\":\"\",\"h5_privacy_content\":\"\"}}"),
									@ExampleObject(
											name = "fail-jwt",
											summary = "JWT 缺失/company_id 非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException → HTTP 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.setting.getp】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 Redis 不可用；缓存 JSON 损坏已静默归空串）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "companys.setting.getp")
	@GetMapping(value = "/company/privacy_setting", name = "隐私获取")
	public ResponseEntity<ApiResult<PrivacySettingData>> getPrivacySetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		String rawCountry = request.getParameter("country_code");
		final String lang;
		if (rawCountry != null) {
			String s = rawCountry.trim();
			lang = StringUtils.hasText(s) ? s : "zh-CN";
		} else {
			lang = "zh-CN";
		}
		PrivacySettingData out = companysPrivacySettingService.getPrivacySetting(companyId, lang);
		return ResponseEntity.ok(ApiResult.ok(out));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取域名配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（jwt 缺失「授权信息有误」/company_id 缺失、≤0、"
							+ "非数字「无相关企业信息！」均 ResourceException → **HTTP 200+422，非 401**）。无显式入参。"
							+ " 读 Redis domainSetting:{sha1(companyId)}：**命中**（保存接口写入的缓存）→ 缓存键透传"
							+ "（pc_domain/h5_domain）+ 2 默认域名键 + company_id 覆盖（无企业其他字段）；"
							+ "**未命中/JSON 损坏** → companys 行 18 键（含 created_date/expiredAt_date 格式化字符串、"
							+ "third_params 原样 JSON 串）+ 2 默认域名键 + company_id；查无企业 → 仅 company_id + 2 默认域名键。"
							+ " 默认域名恒有：h5_default_domain=\"m\"+id+h5-domain-suffix、pc_default_domain=\"s\"+id+pc-domain-suffix"
							+ "（配置 ecshopx.companys.domain.*，缺省 .yuanyuanke.cn）。"
							+ " 副作用：无写库（只读 Redis/companys）。",
			operationId = "companys.domain_setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=域名配置（DB 路径 20 键；缓存命中路径键更少）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（授权信息有误 / 无相关企业信息！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDomainSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-db",
											summary = "缓存未命中（companys 行 18 键 + 2 默认域名键，company_id 覆盖）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"company_name\":\"示例商城\",\"eid\":\"\",\"passport_uid\":\"10001\","
															+ "\"company_admin_operator_id\":3,\"industry\":\"retail\","
															+ "\"created\":1700000000,\"created_date\":\"2023-11-15 06:13:20\","
															+ "\"expiredAt\":2114352000,\"expiredAt_date\":\"2037-01-01 00:00:00\","
															+ "\"is_disabled\":false,\"third_params\":\"{}\",\"salesman_limit\":20,"
															+ "\"is_open_pc_template\":1,\"is_open_domain_setting\":2,"
															+ "\"h5_domain\":\"m1.yuanyuanke.cn\",\"pc_domain\":\"s1.yuanyuanke.cn\","
															+ "\"menu_type\":3,\"h5_default_domain\":\"m1.yuanyuanke.cn\","
															+ "\"pc_default_domain\":\"s1.yuanyuanke.cn\"}}"),
									@ExampleObject(
											name = "success-cache",
											summary = "缓存命中（保存接口写入的 pc_domain/h5_domain + 默认域名 + company_id，5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pc_domain\":\"shop.example.com\","
															+ "\"h5_domain\":\"m.example.com\","
															+ "\"h5_default_domain\":\"m1.yuanyuanke.cn\","
															+ "\"pc_default_domain\":\"s1.yuanyuanke.cn\",\"company_id\":1}}"),
									@ExampleObject(
											name = "fail-jwt",
											summary = "JWT 缺失/company_id 非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT 异常不走 401"
								+ "（ResourceException → HTTP 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.domain_setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 Redis/数据库不可用；缓存 JSON 损坏被当作未命中，不会 500）。",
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
	@Activated(routeAlias = "companys.domain_setting.get")
	@GetMapping(value = "/company/domain_setting", name = "获取域名配置")
	public ResponseEntity<ApiResult<LinkedHashMap<String, Object>>> getDomainSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			throw new ResourceException("授权信息有误");
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		LinkedHashMap<String, Object> result = companysDomainSettingService.getDomainSetting(companyId);
		result.put("company_id", companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "保存域名配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT company_id（缺失/≤0/非数字"
							+ " ResourceException「无相关企业信息！」→ **HTTP 200+422，非 401**）。"
							+ " 双通道：query 首个非空白值并入、body 覆盖；**pc_domain/h5_domain 的 query 显式空串也会补入**"
							+ "（applyQueryEmptyDomainParams）。仅读 pc_domain/h5_domain 两键：String.valueOf 后去 http(s)://、"
							+ "截断首个 / 后路径、trim；**空串=清空该域名**。"
							+ " 非空域名占用校验：saas_domain:{sha1(host)} 缓存 → companys.pc_domain → h5_domain →"
							+ " 默认域名模式 s{id}/m{id}+配置后缀，命中其他公司报「域名被占用：{domain}」（HTTP 200+422）。"
							+ " 企业查无报「企业账号为{id}不存在！」。两键均缺失时不写库、仅返回 company_id。"
							+ " 副作用（**服务无 @Transactional**）：UPDATE companys 对应域名 + updated（0 行报不存在）；"
							+ "合并写 Redis domainSetting:{sha1(id)}（序列化失败报「域名配置缓存写入失败」）；"
							+ "删旧 saas_domain:{sha1(旧域名)}、写新 saas_domain:{sha1(新域名)}（企业快照 4 键，24h TTL）。"
							+ " 成功 data：company_id 恒有 + 本次传入键（未传键省略，清空键为 \"\"）。",
			operationId = "companys.domain_setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存域名配置请求体（仅 pc_domain/h5_domain；空串=清空；query 显式空串也并入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysDomainSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-domains",
															summary = "保存 PC 与 H5 自定义域名",
															value = "{\"pc_domain\":\"shop.example.com\",\"h5_domain\":\"m.example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={company_id[,pc_domain][,h5_domain]}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无相关企业信息！ / 域名被占用：{domain} /"
								+ " 企业账号为{id}不存在！ / 域名配置缓存写入失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDomainSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两域名均保存（data 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"pc_domain\":\"shop.example.com\",\"h5_domain\":\"m.example.com\"}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "两键均缺失（不写库，仅 company_id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1}}"),
									@ExampleObject(
											name = "success-clear-h5",
											summary = "仅传 h5_domain 空串（清空，pc_domain 键省略）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"h5_domain\":\"\"}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "域名被其他公司占用（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"域名被占用：shop.example.com\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT company_id 异常不走 401"
								+ "（ResourceException → HTTP 200+422「无相关企业信息！」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.domain_setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库/Redis 不可用；无事务，DB 已更新后 Redis 失败不回滚）。",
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
	@Activated(routeAlias = "companys.domain_setting.set")
	@PostMapping(value = "/company/domain_setting", name = "保存域名配置")
	public ApiResult<SetDomainSettingData> setDomainSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			jwt = Map.of();
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		applyQueryEmptyDomainParams(request, merged);
		SetDomainSettingData out = companysDomainSettingService.setDomainSetting(companyId, merged);
		return ApiResult.ok(out);
	}

	@Operation(
			summary = "更新企业信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT company_id（缺失/≤0/非数字抛"
							+ " ResourceException「无相关企业信息！」→ **HTTP 200+422，非 401**）。"
							+ " 双通道：query 参数取首个非空白值并入，body 同名键覆盖（CompanysAdminRequestMerge；"
							+ "JSON / form / multipart 均可，@FlexibleBody required=false）。"
							+ " **仅读 industry 一键**（其余键忽略）：键出现且非 null 才更新（字符串原样、其他类型 String.valueOf，"
							+ "空串也写入，无枚举校验）；缺失/null 时不写库、响应 industry=null。"
							+ " company_id 查无企业报「企业账号为{id}不存在！」（HTTP 200+422）。"
							+ " 副作用：UPDATE companys 主表 industry + updated=当前 Unix 秒（**服务无 @Transactional**，单行更新）；"
							+ "无异步/第三方调用。成功 data 恒 {company_id, industry}（industry 字段级 ALWAYS，未更新时显式 null）。",
			operationId = "company.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新企业信息请求体（仅 industry 一键生效；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCompanyUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-industry",
															summary = "更新行业标识",
															value = "{\"industry\":\"retail\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={company_id,industry}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无相关企业信息！ / 企业账号为{id}不存在！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCompanyUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新 industry 成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"industry\":\"retail\"}}"),
									@ExampleObject(
											name = "success-no-industry",
											summary = "industry 缺失/null（不写库，industry 显式 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"industry\":null}}"),
									@ExampleObject(
											name = "fail-no-company-jwt",
											summary = "JWT 缺失 company_id/非法（HTTP 仍 200，data.status_code=422，非 401）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company-not-found",
											summary = "company_id 查无企业",
											value = "{\"data\":{\"message\":\"企业账号为1不存在！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封。控制器 JWT company_id 异常不走 401"
								+ "（ResourceException → HTTP 200+422「无相关企业信息！」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "company.update")
	@PatchMapping(value = "/company", name = "更新企业信息")
	public ResponseEntity<ApiResult<UpdateCompanyInfoData>> updateCompanyInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null) {
			jwt = Map.of();
		}
		long companyId = requireCompanyIdForCompanyResource(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		UpdateCompanyInfoData data = companysInfoUpdateService.updateCompanyInfo(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void applyQueryEmptyDomainParams(HttpServletRequest request, Map<String, Object> merged) {
		for (String name : new String[] {"pc_domain", "h5_domain"}) {
			if (request.getParameterMap().containsKey(name) && !merged.containsKey(name)) {
				String v = request.getParameter(name);
				merged.put(name, v != null ? v : "");
			}
		}
	}

	private static long requireCompanyIdForCompanyResource(Map<String, Object> jwt) {
		Object v = jwt.get("company_id");
		if (v == null) {
			throw new ResourceException("无相关企业信息！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new ResourceException("无相关企业信息！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new ResourceException("无相关企业信息！");
		}
	}

	private static boolean queryTokenLooksPresent(String v) {
		if (v == null) {
			return false;
		}
		String t = v.trim();
		return !t.isEmpty() && !"0".equals(t);
	}

	private static int parsePageNo(HttpServletRequest request) {
		String raw = request.getParameter("page_no");
		if (raw == null) {
			return 1;
		}
		String t = raw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return 1;
		}
		try {
			int p = Integer.parseInt(t);
			return p > 0 ? p : 1;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parsePageSize(HttpServletRequest request) {
		String raw = request.getParameter("page_size");
		if (raw == null) {
			return 100000;
		}
		String t = raw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return 100000;
		}
		try {
			int lim = Integer.parseInt(t);
			if (lim <= 0) {
				return 100000;
			}
			return lim;
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数格式错误");
		}
	}

	private static int parseRequiredIntParam(String raw) {
		if (raw == null) {
			throw new NumberFormatException();
		}
		return Integer.parseInt(raw.trim());
	}
}
