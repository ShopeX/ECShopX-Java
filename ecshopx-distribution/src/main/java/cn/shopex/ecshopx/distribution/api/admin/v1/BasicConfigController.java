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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.domain.BasicConfig;
import cn.shopex.ecshopx.distribution.repository.BasicConfigWriteRepository;
import cn.shopex.ecshopx.distribution.service.BasicConfigSaveParamValidator;
import cn.shopex.ecshopx.distribution.service.BasicConfigSaveService;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
import cn.shopex.ecshopx.distribution.support.BasicConfigColumnNamesDataMapper;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionBasicConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionBasicConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionBasicConfigSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionBasicConfigSaveBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionBasicConfigSaveSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-分销基础配置", description = "分销基础配置读取与保存（distribution basic_config）")
@RestController("distributionAdminV1BasicConfig")
@RequestMapping("/api/v1/distribution")
public class BasicConfigController {

	private final BasicConfigSaveService basicConfigSaveService;
	private final BasicConfigWriteRepository basicConfigWriteRepository;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final CompanysActivationService companysActivationService;
	private final DistributorMenuPermissionService distributorMenuPermissionService;

	public BasicConfigController(
			BasicConfigSaveService basicConfigSaveService,
			BasicConfigWriteRepository basicConfigWriteRepository,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			CompanysActivationService companysActivationService,
			DistributorMenuPermissionService distributorMenuPermissionService) {
		this.basicConfigSaveService = basicConfigSaveService;
		this.basicConfigWriteRepository = basicConfigWriteRepository;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.companysActivationService = companysActivationService;
		this.distributorMenuPermissionService = distributorMenuPermissionService;
	}

	@Operation(
			summary = "保存分销基础配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 非数值 → 500。公司未激活/禁用 → 200 嵌入 403；路由权限（distribution.basic_config.save）失败 → 403 嵌入；"
							+ "staff 未绑定角色 → 422 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "return_name/return_address/return_phone 必填（缺失 → 控制器捕获返回 200 {data:{message:请填写退换货收货人/地址/联系方式,status_code:422}}）；"
							+ "limit_time 可选（数值字符串否则 \"0\"）；limit_rebate 可选（×100 存储，非数值 → 嵌入 422 limit_rebate 格式不正确）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为保存后回读配置对象（恒 11 键）。"
							+ "副作用：存在则更新（0 行 → 422 未查询到更新数据）、不存在则插入；is_buy=TRUE/is_income_tax=\"0\" 强制；操作日志写库（失败 → 500）。"
							+ "无真实 400（badRequest=DINGO_422，失败均嵌入）。"
							+ "@Activated(distribution.basic_config.save) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.basic_config.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionBasicConfigSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save",
															summary = "保存配置（return_name/address/phone 必填）",
															value =
																	"{\"return_name\":\"张三\",\"return_address\":\"上海市...\","
																			+ "\"return_phone\":\"13800000000\",\"limit_time\":\"7\",\"limit_rebate\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为配置对象（11 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（请填写退换货收货人/地址/联系方式 /"
								+ " limit_rebate 格式不正确 / 未查询到更新数据 / 帐号没有绑定角色，请联系管理员添加）/"
								+ " 403（未激活或者被禁止登入・您没有此操作的权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionBasicConfigSaveSuccessEnvelopeDoc.class,
													DistributionBasicConfigSaveActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 配置对象 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"is_buy\":true,"
															+ "\"limit_rebate\":\"1000\",\"limit_time\":\"7\",\"return_name\":\"张三\","
															+ "\"return_address\":\"上海市...\",\"return_phone\":\"13800000000\","
															+ "\"is_income_tax\":\"0\",\"income_tax_params\":null,"
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-return-name",
											summary = "退换货收货人缺失（嵌入 422，控制器捕获）",
											value = "{\"data\":{\"message\":\"请填写退换货收货人\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.basic_config.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/操作日志写库失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.basic_config.save")
	@PostMapping(value = "/basic_config", name = "保存分销基础配置")
	public ResponseEntity<?> saveBasicConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTION_BASIC_CONFIG_SAVE);
		try {
			BasicConfigSaveParamValidator.validateRequiredReturns(merged);
			Map<String, Object> data = basicConfigSaveService.saveBasicConfig(companyId, merged);

			long operatorId = toLong(ud.get("operator_id"));
			Map<String, Object> logCtx = new LinkedHashMap<>();
			logCtx.put("company_id", companyId);
			logCtx.put("operator_id", (int) operatorId);
			logCtx.put("request_uri", "/api/v1/distribution/basic_config");
			logCtx.put("ip", clientIp(request));
			try {
				logCtx.put("params", objectMapper.writeValueAsString(merged));
			} catch (Exception e) {
				logCtx.put("params", merged.toString());
			}
			logCtx.put("operator_name", "保存分销基础配置");
			logCtx.put("log_type", "operator");
			Object merchantId = ud.get("merchant_id");
			if (merchantId != null) {
				logCtx.put(
						"merchant_id",
						merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
			}
			operatorLogsWriteService.addLogs(logCtx);

			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			String msg = ex.getMessage();
			if (BasicConfigSaveParamValidator.RETURN_NAME_REQUIRED.equals(msg)
					|| BasicConfigSaveParamValidator.RETURN_ADDRESS_REQUIRED.equals(msg)
					|| BasicConfigSaveParamValidator.RETURN_PHONE_REQUIRED.equals(msg)) {
				LinkedHashMap<String, Object> data = new LinkedHashMap<>();
				data.put("message", msg);
				data.put("status_code", 422);
				LinkedHashMap<String, Object> root = new LinkedHashMap<>();
				root.put("data", data);
				return ResponseEntity.ok(root);
			}
			throw ex;
		}
	}

	@Operation(
			summary = "获取分销基础配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map 抛 UnauthorizedException → 真实 401 **包装**信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "company_id 非数值 → 500。公司未激活/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（distributor.basic_config.get）失败 → 403 嵌入「您没有此操作的权限」；"
							+ "staff 未绑定角色 → 422 嵌入「帐号没有绑定角色，请联系管理员添加」（ResourceException）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：配置存在 → 对象（恒 11 键）；不存在 → 空数组 []。"
							+ "GET 双通道合并但本端点不读取 body 键（仅按 company_id 查询）。只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(distributor.basic_config.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distributor.basic_config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为配置对象（11 键）或空数组 []。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 422（帐号没有绑定角色，请联系管理员添加）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionBasicConfigGetSuccessEnvelopeDoc.class,
													DistributionBasicConfigGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置存在（data 对象 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"is_buy\":false,"
															+ "\"limit_rebate\":100,\"limit_time\":null,\"return_name\":null,"
															+ "\"return_address\":null,\"return_phone\":null,\"is_income_tax\":null,"
															+ "\"income_tax_params\":null,\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "配置不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-role",
											summary = "staff 未绑定角色（嵌入 422）",
											value = "{\"data\":{\"message\":\"帐号没有绑定角色，请联系管理员添加\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.basic_config.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.basic_config.get")
	@GetMapping(value = "/basic_config", name = "获取分销基础配置")
	public ResponseEntity<ApiResult<?>> getBasicConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_BASIC_CONFIG_GET);

		BasicConfig row = basicConfigWriteRepository.getInfoByCompanyId(companyId);
		if (row == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(BasicConfigColumnNamesDataMapper.toColumnNamesData(row)));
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

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
