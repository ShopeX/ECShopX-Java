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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1;

import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsConfigSetBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsStatusGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsStatusSetBodyDoc;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSettingConfigService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSettingStatusService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsShopRoutePermissionService;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminFlexibleInputMerge;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aliyunsms 阿里云短信（管理端）", description = "短信基础配置、启用开关、签名/模板/场景与发送记录")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("aliyunsmsSettingAdminV1")
@RequestMapping("/api/v1/aliyunsms")
public class SettingController {

	private final CompanysActivationService companysActivationService;
	private final AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService;
	private final AliyunsmsSettingConfigService aliyunsmsSettingConfigService;
	private final AliyunsmsSettingStatusService aliyunsmsSettingStatusService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public SettingController(
			CompanysActivationService companysActivationService,
			AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService,
			AliyunsmsSettingConfigService aliyunsmsSettingConfigService,
			AliyunsmsSettingStatusService aliyunsmsSettingStatusService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.aliyunsmsShopRoutePermissionService = aliyunsmsShopRoutePermissionService;
		this.aliyunsmsSettingConfigService = aliyunsmsSettingConfigService;
		this.aliyunsmsSettingStatusService = aliyunsmsSettingStatusService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "基础配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401，"
							+ "类注解未开 unauthorized）。无业务入参。只读查询，无写库/异步/第三方副作用。"
							+ " company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限校验"
							+ " aliyunsms.config.get（salesperson_workwechat 直通；check-superadmin-permission=false 时"
							+ " admin/空 operator_type 直通；staff 无角色「帐号没有绑定角色，请联系管理员添加」；"
							+ "无权限「您没有此操作的权限」）——以上均 HTTP 200 + data.status_code=403。"
							+ " data：已配置 AccessKey 返回 10 键（id/company_id/accesskey_id/accesskey_secret/created/updated"
							+ " + 统计 4 键，密钥敏感字段原样返回）；未配置仅 accesskey_id/accesskey_secret 空串 + 统计 4 键。"
							+ " 统计：scene_num 场景总数、sign_num/template_num 已通过（status=1）计数；"
							+ "status 取 Redis aliyunsms:status: 哈希 sha1(company_id) 字段 ==\"true\"。",
			operationId = "aliyunsms.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=配置聚合（10 键或 6 键）；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsConfigGetSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（10 键；密钥为占位演示值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"accesskey_id\":\"LTAI-demo-accesskey-id\","
															+ "\"accesskey_secret\":\"demo-accesskey-secret-do-not-use\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"scene_num\":3,\"sign_num\":1,\"template_num\":2,\"status\":true}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（6 键：空密钥 + 统计）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"accesskey_id\":\"\","
															+ "\"accesskey_secret\":\"\",\"scene_num\":0,\"sign_num\":0,"
															+ "\"template_num\":0,\"status\":false}}"),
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
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.config.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.config.get")
	@GetMapping(value = "/config", name = "基础配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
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
		aliyunsmsShopRoutePermissionService.assertConfigGet(user);

		Map<String, Object> data = aliyunsmsSettingConfigService.getConfigAggregate(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "基础配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限校验"
							+ " aliyunsms.config.set（同 config.get 的直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 2 键（accesskey_id/accesskey_secret，trim 后必填，文案「请输入Accesskey ID/secret」）："
							+ "Content-Type 含 application/json 时 query/form 与 body 合并（body 优先），否则仅取 body。"
							+ " 副作用：本公司 AccessKey upsert（新建 insert / 更新 update，更新 0 行报「未查询到更新数据」）；"
							+ "写操作员日志 operator_logs（含请求 URI、X-Forwarded-For 首段 IP、参数 JSON——**含 secret 明文**；"
							+ "日志失败静默忽略）。无异步/第三方调用。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.config.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "阿里云 AccessKey（2 键全必填；JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-config",
															summary = "保存 AccessKey（占位演示值）",
															value =
																	"{\"accesskey_id\":\"LTAI-demo-accesskey-id\","
																			+ "\"accesskey_secret\":\"demo-accesskey-secret-do-not-use\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/更新失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsConfigSetSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "AccessKey ID 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请输入Accesskey ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-secret",
											summary = "AccessKey Secret 缺失",
											value = "{\"data\":{\"message\":\"请输入Accesskey secret\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "更新 0 行",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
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
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.config.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.config.set")
	@PostMapping(value = "/config", name = "基础配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setConfig(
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
		aliyunsmsShopRoutePermissionService.assertConfigSet(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);

		String idStr = stringValue(merged.get("accesskey_id"));
		if (idStr.isEmpty()) {
			throw new BadRequestException("请输入Accesskey ID");
		}
		String secretStr = stringValue(merged.get("accesskey_secret"));
		if (secretStr.isEmpty()) {
			throw new BadRequestException("请输入Accesskey secret");
		}

		aliyunsmsSettingConfigService.setConfig(companyId, idStr, secretStr);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/config");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "基础配置");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "短信启用/关闭",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "无业务入参。company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.status.get（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 只读 Redis aliyunsms:status: 哈希 sha1(company_id) 字段：值 ==\"true\" 才为 true，"
							+ "未设置/其他值 false。data 固定单键 aliyunsms_status。无写库/异步/第三方副作用。",
			operationId = "aliyunsms.status.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={aliyunsms_status}；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsStatusGetSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-on",
											summary = "已启用",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aliyunsms_status\":true}}"),
									@ExampleObject(
											name = "success-off",
											summary = "未启用/未设置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aliyunsms_status\":false}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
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
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.status.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.status.get")
	@GetMapping(value = "/status", name = "短信启用/关闭")
	public ResponseEntity<ApiResult<Map<String, Object>>> getStatus(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : jwtMap.entrySet()) {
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
		aliyunsmsShopRoutePermissionService.assertStatusGet(user);

		boolean status = aliyunsmsSettingStatusService.getStatus(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("aliyunsms_status", status)));
	}

	@Operation(
			summary = "短信启用/关闭",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.status.set（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 1 键 status：Content-Type 含 application/json 时 query/form 与 body 合并（body 优先），"
							+ "否则仅取 body。**键缺失也执行**：删除 Redis aliyunsms:status: 哈希 sha1(company_id) 字段=关闭；"
							+ "null/false 同关闭；true 存 \"true\"=开启；字符串/数字原样存储（读取端仅 ==\"true\" 视为开启）；"
							+ "数组/对象报「参数类型错误: 不接受数组」（HTTP 200 + 422）。"
							+ " 副作用：Redis 开关写入/删除；写操作员日志（URI/XFF 首段 IP/参数 JSON；失败静默忽略）。"
							+ "无异步/第三方调用。成功 data 固定 {status:true}（与入参开关值无关）。",
			operationId = "aliyunsms.status.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "短信开关（JSON 时 query/form 合并 body 优先，否则仅 body；键缺失=关闭）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsStatusSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "enable",
														summary = "开启短信",
														value = "{\"status\":true}"),
												@ExampleObject(
														name = "disable",
														summary = "关闭短信",
														value = "{\"status\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数类型）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsConfigSetSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（开启/关闭均返回 status:true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-array",
											summary = "status 为数组/对象（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"参数类型错误: 不接受数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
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
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.status.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.status.set")
	@PostMapping(value = "/status", name = "短信启用/关闭")
	public ResponseEntity<ApiResult<Map<String, Object>>> setStatus(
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
		aliyunsmsShopRoutePermissionService.assertStatusSet(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);
		boolean keyPresent = merged.containsKey("status");
		Object statusRaw = merged.get("status");
		aliyunsmsSettingStatusService.setStatus(companyId, statusRaw, keyPresent);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/status");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "短信启用/关闭");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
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

	private static String stringValue(Object o) {
		if (o == null) {
			return "";
		}
		if (o instanceof String s) {
			return s.trim();
		}
		return String.valueOf(o).trim();
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

}
