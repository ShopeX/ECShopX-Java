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

package cn.shopex.ecshopx.ali.api.admin.v1;

import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppBizFailEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppSettingInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppSettingSaveBodyDoc;
import cn.shopex.ecshopx.ali.api.admin.v1.doc.AliMiniAppSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.ali.service.minisetting.AliMiniAppMenuPermissionService;
import cn.shopex.ecshopx.ali.service.minisetting.AliMiniAppSettingInfoService;
import cn.shopex.ecshopx.ali.service.minisetting.AliMiniAppSettingSaveService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ali 支付宝小程序设置（管理端）", description = "支付宝小程序支付配置的获取与保存（含菜单权限校验与操作日志）")
@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO_FIXED)
@RestController("aliminiappSettingAdminV1")
@RequestMapping("/api/v1/aliminiapp")
public class AliMiniAppSettingController {

	private static final List<String> SAVE_BODY_WHITELIST = List.of(
			"setting_id",
			"authorizer_appid",
			"merchant_private_key",
			"api_sign_method",
			"alipay_cert_path",
			"alipay_root_cert_path",
			"merchant_cert_path",
			"alipay_public_key",
			"notify_url",
			"encrypt_key");

	private static final Set<String> API_SIGN_METHOD_ALLOWED = Set.of("key", "cert");

	private final CompanysActivationService companysActivationService;
	private final AliMiniAppMenuPermissionService aliMiniAppMenuPermissionService;
	private final AliMiniAppSettingInfoService aliMiniAppSettingInfoService;
	private final AliMiniAppSettingSaveService aliMiniAppSettingSaveService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public AliMiniAppSettingController(
			CompanysActivationService companysActivationService,
			AliMiniAppMenuPermissionService aliMiniAppMenuPermissionService,
			AliMiniAppSettingInfoService aliMiniAppSettingInfoService,
			AliMiniAppSettingSaveService aliMiniAppSettingSaveService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.aliMiniAppMenuPermissionService = aliMiniAppMenuPermissionService;
		this.aliMiniAppSettingInfoService = aliMiniAppSettingInfoService;
		this.aliMiniAppSettingSaveService = aliMiniAppSettingSaveService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取支付宝小程序设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "无业务入参。company_id 缺失/≤0 报「未激活」；公司查无/禁用报「未激活或者被禁止登入」；"
							+ "菜单权限：source=salesperson_workwechat 直通；check-superadmin-permission=false（默认）时"
							+ " admin/空 operator_type 直通；否则按角色菜单 api 集合校验 aliminiapp.setting.info"
							+ "（staff 无角色「帐号没有绑定角色，请联系管理员添加」，无权限「您没有此操作的权限」）。"
							+ "以上 ForbiddenException 均 HTTP 200 + data.status_code=403（类注解 DINGO_FIXED）。"
							+ " 数据：Redis CACHE:ALI:MINI:APP:{company_id} 命中原样返回；未命中查库并回写缓存"
							+ "（序列化失败报「缓存写入失败」HTTP 200 + 422）。已配置返回 11 键（含 setting_id/company_id，"
							+ "私钥/公钥/AES 密钥敏感字段原样返回）；未配置返回 9 键默认模板（api_sign_method=key 其余空串）。"
							+ " 无写库/异步/第三方副作用（仅缓存回写）。",
			operationId = "aliminiapp.setting.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=设置对象（11 键或 9 键默认模板）；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（缓存写入失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliMiniAppSettingInfoSuccessEnvelopeDoc.class,
													AliMiniAppForbiddenDingoEnvelopeDoc.class,
													AliMiniAppBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（11 键；密钥为占位演示值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"setting_id\":1,\"company_id\":1,"
															+ "\"authorizer_appid\":\"2021000000000000\","
															+ "\"merchant_private_key\":\"MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7demo0private0key0do0not0use\","
															+ "\"api_sign_method\":\"key\",\"alipay_cert_path\":\"\",\"alipay_root_cert_path\":\"\","
															+ "\"merchant_cert_path\":\"\","
															+ "\"alipay_public_key\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA-demo-public-key-do-not-use\","
															+ "\"notify_url\":\"\",\"encrypt_key\":\"\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（9 键默认模板，无 setting_id/company_id）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_appid\":\"\","
															+ "\"merchant_private_key\":\"\",\"api_sign_method\":\"key\","
															+ "\"alipay_cert_path\":\"\",\"alipay_root_cert_path\":\"\","
															+ "\"merchant_cert_path\":\"\",\"alipay_public_key\":\"\","
															+ "\"notify_url\":\"\",\"encrypt_key\":\"\"}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "company_id 缺失/≤0（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-disabled",
											summary = "公司查无/禁用",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-cache",
											summary = "缓存序列化失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缓存写入失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器直接写出 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）因类注解未开 unauthorized，"
								+ "走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliMiniAppAuthFailDingoEnvelopeDoc.class,
													AliMiniAppAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aliminiapp.setting.info】」；NON_NULL，data 省略）。"
								+ "控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + data.status_code=403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliMiniAppForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliminiapp.setting.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliMiniAppServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliminiapp.setting.info")
	@GetMapping(value = "/setting/info", name = "获取支付宝小程序设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> actionInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliMiniAppMenuPermissionService.assertSettingInfo(user);

		Map<String, Object> data = aliMiniAppSettingInfoService.getInfoByCompanyId(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存支付宝小程序设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限校验"
							+ " aliminiapp.setting.save（同 info 的直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参白名单 10 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body"
							+ " 合并（body 优先），否则仅取 body。校验：authorizer_appid/merchant_private_key/api_sign_method"
							+ " 必填；api_sign_method 仅 key/cert。setting_id 空值（null/空白/0/\"0\"）沿用或新建，"
							+ "非空须匹配本公司配置否则「无权操作该小程序配置」（HTTP 200 + 403）；appid 跨公司重复报"
							+ "「当前小程序appId已被绑定，不能重复绑定」。"
							+ " 副作用：新建 insert / 更新 update（可选 6 键按键出现写入，null 写 null）；更新路径刷新"
							+ " Redis CACHE:ALI:MINI:APP:{company_id}（新建路径不写缓存，序列化失败「缓存写入失败」422）；"
							+ "写操作员日志 operator_logs（含请求 URI、X-Forwarded-For 首段 IP、参数 JSON——**含私钥明文**）。"
							+ " 成功 data 固定 {status:true}。业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliminiapp.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "支付宝小程序设置字段（白名单 10 键；JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliMiniAppSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-key-mode",
															summary = "公钥方式保存（密钥为占位演示值）",
															value =
																	"{\"setting_id\":1,\"authorizer_appid\":\"2021000000000000\","
																			+ "\"merchant_private_key\":\"MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7demo0private0key0do0not0use\","
																			+ "\"api_sign_method\":\"key\","
																			+ "\"alipay_public_key\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA-demo-public-key-do-not-use\","
																			+ "\"notify_url\":\"\",\"encrypt_key\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限/配置归属）或 422（参数/绑定/缓存）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliMiniAppSettingSaveSuccessEnvelopeDoc.class,
													AliMiniAppForbiddenDingoEnvelopeDoc.class,
													AliMiniAppBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-appid-required",
											summary = "appid 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"authorizer_appid 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sign-method",
											summary = "签名方式非法",
											value =
													"{\"data\":{\"message\":\"api_sign_method 参数错误，只能为【key,cert】中的一种\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-setting-id",
											summary = "setting_id 非整数",
											value = "{\"data\":{\"message\":\"setting_id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dup-appid",
											summary = "appid 已被其他公司绑定",
											value =
													"{\"data\":{\"message\":\"当前小程序appId已被绑定，不能重复绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-setting-owner",
											summary = "setting_id 不属本公司（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权操作该小程序配置\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliMiniAppAuthFailDingoEnvelopeDoc.class,
													AliMiniAppAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliMiniAppForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliminiapp.setting.save】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliMiniAppServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliminiapp.setting.save")
	@PostMapping(value = "/setting/save", name = "保存支付宝小程序设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> actionSave(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliMiniAppMenuPermissionService.assertSettingSave(user);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> filtered = whitelistSaveParams(merged);
		filtered.put("company_id", companyId);

		validateSaveParams(filtered);

		aliMiniAppSettingSaveService.save(companyId, filtered);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliminiapp/setting/save");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(filtered));
		} catch (Exception e) {
			logCtx.put("params", filtered.toString());
		}
		logCtx.put("operator_name", "保存支付宝小程序设置");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static void validateSaveParams(Map<String, Object> merged) {
		if (!isNonBlankParam(merged.get("authorizer_appid"))) {
			throw new ResourceException("authorizer_appid 必填");
		}
		if (!isNonBlankParam(merged.get("merchant_private_key"))) {
			throw new ResourceException("merchant_private_key 必填");
		}
		if (!isNonBlankParam(merged.get("api_sign_method"))) {
			throw new ResourceException("api_sign_method 必填");
		}
		String method = String.valueOf(merged.get("api_sign_method")).trim();
		if (!API_SIGN_METHOD_ALLOWED.contains(method)) {
			throw new ResourceException("api_sign_method 参数错误，只能为【key,cert】中的一种");
		}
	}

	private static Map<String, Object> whitelistSaveParams(Map<String, Object> merged) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (String k : SAVE_BODY_WHITELIST) {
			if (merged.containsKey(k)) {
				out.put(k, merged.get(k));
			}
		}
		return out;
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static boolean isNonBlankParam(Object v) {
		if (v == null) {
			return false;
		}
		String s = String.valueOf(v);
		return StringUtils.hasText(s);
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
