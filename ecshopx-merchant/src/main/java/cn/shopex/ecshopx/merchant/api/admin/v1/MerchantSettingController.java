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

package cn.shopex.ecshopx.merchant.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBadRequestPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBaseSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBaseSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBaseSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBaseSettingSaveBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBaseSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBodyNotReadablePlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeCreateBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeListRowDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeUpdateBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantTypeUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantVisibleTypeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantVisibleTypeListRowDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantVisibleTypeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingSaveService;
import cn.shopex.ecshopx.merchant.service.MerchantListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantTypeCreateService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeDeleteService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeVisibleListQueryService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "管理端-商户设置", description = "商户入驻基础设置/商户类型管理/可见类型列表（merchant setting）")
@RestController("merchantAdminV1MerchantSetting")
@RequestMapping("/api/v1/merchant")
public class MerchantSettingController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final List<String> CREATE_TYPE_PARAM_KEYS = List.of("name", "sort", "parent_id", "is_show");

	private static final List<String> SAVE_BASE_PARAM_KEYS =
			List.of("status", "display_on_pc", "settled_type", "content");

	private final ObjectMapper objectMapper;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final MerchantTypeCreateService merchantTypeCreateService;
	private final MerchantTypeUpdateService merchantTypeUpdateService;
	private final MerchantTypeDeleteService merchantTypeDeleteService;
	private final MerchantBaseSettingSaveService merchantBaseSettingSaveService;
	private final MerchantBaseSettingQueryService merchantBaseSettingQueryService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final MerchantShopRoutePermissionPort merchantShopRoutePermissionPort;
	private final MerchantTypeListQueryService merchantTypeListQueryService;
	private final MerchantTypeVisibleListQueryService merchantTypeVisibleListQueryService;

	public MerchantSettingController(
			ObjectMapper objectMapper,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			MerchantTypeCreateService merchantTypeCreateService,
			MerchantTypeUpdateService merchantTypeUpdateService,
			MerchantTypeDeleteService merchantTypeDeleteService,
			MerchantBaseSettingSaveService merchantBaseSettingSaveService,
			MerchantBaseSettingQueryService merchantBaseSettingQueryService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			MerchantShopRoutePermissionPort merchantShopRoutePermissionPort,
			MerchantTypeListQueryService merchantTypeListQueryService,
			MerchantTypeVisibleListQueryService merchantTypeVisibleListQueryService) {
		this.objectMapper = objectMapper;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.merchantTypeCreateService = merchantTypeCreateService;
		this.merchantTypeUpdateService = merchantTypeUpdateService;
		this.merchantTypeDeleteService = merchantTypeDeleteService;
		this.merchantBaseSettingSaveService = merchantBaseSettingSaveService;
		this.merchantBaseSettingQueryService = merchantBaseSettingQueryService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.merchantShopRoutePermissionPort = merchantShopRoutePermissionPort;
		this.merchantTypeListQueryService = merchantTypeListQueryService;
		this.merchantTypeVisibleListQueryService = merchantTypeVisibleListQueryService;
	}

	@Operation(
			summary = "获取基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**。"
							+ "**无任何请求参数**（query/body 均不读取；company_id 取 Operator JWT）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 5 键 status（布尔）/display_on_pc（**字符串** \"true\"/\"false\"）/"
							+ "settled_type（字符串数组 enterprise/soletrader）/content（字符串）/h5url（商户 H5 登录页地址）。"
							+ "数据源：Redis settlementAgreement:{companyId}（缺失/解码失败回退缺省 false/\"false\"/[]/\"\"）+ "
							+ "h5url=https://{companys.h5_domain 非空白 ? h5_domain : m+companyId+H5 域名后缀}/subpages/merchant/login。"
							+ "副作用：**无**（只读 Redis + 可能的 companys SELECT，不写库、不调第三方）。"
							+ "@Activated(merchant.basesetting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.basesetting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键 status/display_on_pc/settled_type/content/h5url。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantBaseSettingGetSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantBaseSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "获取成功（data 5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"display_on_pc\":\"true\","
															+ "\"settled_type\":[\"enterprise\",\"soletrader\"],\"content\":\"欢迎入驻本协议…\","
															+ "\"h5url\":\"https://m1.example.com/subpages/merchant/login\"}}"),
									@ExampleObject(
											name = "success-defaults",
											summary = "未保存过设置（Redis 缺省）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"display_on_pc\":\"false\","
															+ "\"settled_type\":[],\"content\":\"\",\"h5url\":\"https://m1.example.com/subpages/merchant/login\"}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.basesetting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；如 JWT company_id 非数字 NumberFormatException、Redis 连接异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "merchant.basesetting.get")
	@GetMapping(value = "/basesetting", name = "获取基础设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBase(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireOperatorCompanyId(request);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> data = merchantBaseSettingQueryService.getBaseSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**。"
							+ "入参双通道：query/form（含 key[] 数组变体）与 application/json body 同名等价，**JSON body 覆盖（显式 null 也覆盖）**；"
							+ "白名单恒 4 键（status/display_on_pc/settled_type/content），**均必填**："
							+ "status null/空白 → 422「是否允许加盟商入驻必填」（宽松布尔：true/1/\"1\"/\"true\" → \"true\"，其余 → \"false\"）；"
							+ "display_on_pc **仅字符串** \"true\"/\"false\"（忽略大小写），null/布尔/其他 → 422「是否在pc端展示入口」；"
							+ "settled_type null/空白/空数组 → 422「允许加盟商入驻类型必填」；content null/空白 → 422「入驻协议内容必填」。"
							+ "**JSON 非对象/非法 → 真实 HTTP 400 标准 ApiResult「请求体格式错误」**（readValue 无包装，handleNotReadable；与更新商户端点不同）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：Redis SET settlementAgreement:{companyId}（4 键 JSON；序列化/写入失败 → 422「缓存写入失败」）+ "
							+ "操作日志（失败吞掉，IP 取 X-Forwarded-For 首段）；不写 MySQL。"
							+ "@Activated(merchant.basesetting.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.basesetting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "保存基础设置请求体（4 键均必填；同名 query/form 参数等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantBaseSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"status\":\"true\",\"display_on_pc\":\"true\","
																			+ "\"settled_type\":[\"enterprise\",\"soletrader\"],\"content\":\"欢迎入驻本协议…\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（是否允许加盟商入驻必填 / 是否在pc端展示入口 / 允许加盟商入驻类型必填 / 入驻协议内容必填 / 缓存写入失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantBaseSettingSaveSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantBaseSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否允许加盟商入驻必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-display",
											summary = "display_on_pc 非字符串 true/false（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否在pc端展示入口\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.basesetting.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult：JSON body 非对象/非法（HttpMessageNotReadableException → handleNotReadable）→ 固定「请求体格式错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBodyNotReadablePlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "not-readable",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；如日志阶段 operator_id 非数字 NumberFormatException（业务已保存后）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "X-Forwarded-For", required = false,
			description = "客户端 IP 链（仅操作日志取首段；缺省用 remoteAddr。不影响业务）",
			schema = @Schema(type = "string"), example = "203.0.113.1")
	@Activated(routeAlias = "merchant.basesetting.save")
	@PostMapping(value = "/basesetting", name = "保存基础设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveBase(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		Map<String, Object> params = collectSaveBaseParams(request);

		long companyId = requireOperatorCompanyId(request);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		merchantBaseSettingSaveService.saveBase(companyId, params);

		Map<?, ?> ud = (Map<?, ?>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/merchant/basesetting");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(params));
		} catch (Exception e) {
			logCtx.put("params", params.toString());
		}
		logCtx.put("operator_name", "保存基础设置");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private Map<String, Object> collectSaveBaseParams(HttpServletRequest request) throws IOException {
		Map<String, Object> merged = new LinkedHashMap<>();
		for (String key : SAVE_BASE_PARAM_KEYS) {
			String[] vals = request.getParameterValues(key);
			if (vals == null || vals.length == 0) {
				vals = request.getParameterValues(key + "[]");
			}
			if (vals != null && vals.length > 0) {
				if (vals.length == 1) {
					merged.put(key, vals[0]);
				} else {
					merged.put(key, new ArrayList<>(Arrays.asList(vals)));
				}
			}
		}
		String ct = request.getContentType();
		if (ct != null) {
			String ctl = ct.toLowerCase(Locale.ROOT);
			if (ctl.contains("application/json")) {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length > 0) {
					Map<String, Object> jsonMap = objectMapper.readValue(buf, new TypeReference<Map<String, Object>>() {});
					for (String k : SAVE_BASE_PARAM_KEYS) {
						if (jsonMap.containsKey(k)) {
							merged.put(k, jsonMap.get(k));
						}
					}
				}
			}
		}
		return merged;
	}

	@Operation(
			summary = "商户类型列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**路由权限**（assertMerchantTypeListAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "query 4 键均可选：sort_order_by 仅 asc/desc 生效（sort 方向，恒追加 updated DESC）；is_show_children 缺省 true（仅字面 \"false\" 关闭——"
							+ "关闭时无子级的行移除 children 键；level==2 的行恒无 children 键）；name 非空 → LIKE %name%（未转义）+ **关联扩展**"
							+ "（命中顶级带出其子级、命中子级带出其父级，按 ID 集合重查）；country_code 语言优先级 1（多值取首）。"
							+ "header Accept-Language 语言优先级 2（缺省 zh-CN）；name 经多语言解析（译文非空取译文否则原名）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 直接为树数组**（顶级 parent_id=0；行 12 属性，children 条件自引用键）。"
							+ "**本端点无 422 业务失败路径**。副作用：无（只读）。"
							+ "@Activated(merchant.type.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.type.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为类型树数组（行 12 属性，children 条件键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）。本端点无 422 业务失败路径。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantTypeListSuccessEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantTypeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "类型树成功（顶级含 children；二级行无 children 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"company_id\":1,\"name\":\"示例类型\",\"parent_id\":0,"
															+ "\"path\":\"1\",\"sort\":0,\"level\":1,\"created\":1700000000,\"updated\":1700000000,\"is_show\":1,\"cur_level\":0,"
															+ "\"children\":[{\"id\":2,\"company_id\":1,\"name\":\"示例子类型\",\"parent_id\":1,\"path\":\"1,2\",\"sort\":1,"
															+ "\"level\":2,\"created\":1700000000,\"updated\":1700000000,\"is_show\":1,\"cur_level\":1}]}]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.type.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "sort_order_by", required = false,
			description = "sort 排序方向（可选；仅 asc/desc 生效，其他值忽略；恒追加 updated DESC 次级排序）",
			schema = @Schema(type = "string", allowableValues = {"asc", "desc"}), example = "asc")
	@Parameter(in = ParameterIn.QUERY, name = "is_show_children", required = false,
			description = "是否保留空 children 键（可选；缺省 true；仅字面 \"false\" 关闭——关闭时无子级的行移除 children 键；level==2 的行恒无 children 键）",
			schema = @Schema(type = "string", defaultValue = "true"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "类型名称筛选（可选；trim 非空 → LIKE %值%〔未转义〕+ 关联扩展：命中顶级带出其子级、命中子级带出其父级；空白忽略）",
			schema = @Schema(type = "string"), example = "示例类型")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（可选；优先级 1，多值取首；trim 非空生效；name 多语言解析用）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（可选；优先级 2，country_code 无值时生效；缺省 zh-CN；name 多语言解析用）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "merchant.type.list")
	@GetMapping(value = "/type/list", name = "商户类型列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getTypeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "sort_order_by", required = false) String sortOrderBy,
			@Parameter(hidden = true) @RequestParam(value = "is_show_children", required = false, defaultValue = "true") String isShowChildrenRaw,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage) {
		Map<String, Object> user = requireOperatorUserMap(request);
		long companyId = toLong(user.get("company_id"));
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		merchantShopRoutePermissionPort.assertMerchantTypeListAllowed(user);

		boolean isShowChildrenFlag = !"false".equals(isShowChildrenRaw);

		String langTag = resolveTypeListLangTag(request, countryCode, acceptLanguage);

		List<Map<String, Object>> data = merchantTypeListQueryService.queryTypeTree(
				companyId, sortOrderBy, isShowChildrenFlag, name, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveTypeListLangTag(
			HttpServletRequest request, String countryCodeParam, String acceptLanguage) {
		Object ccRaw =
				countryCodeParam != null
						? MerchantListParamValidator.scalarFrom(countryCodeParam)
						: scalarCountryCodeFromRequest(request);
		if (ccRaw != null) {
			String t = ccRaw.toString().trim();
			if (StringUtils.hasText(t)) {
				return t;
			}
		}
		if (StringUtils.hasText(acceptLanguage)) {
			return acceptLanguage.trim();
		}
		return "zh-CN";
	}

	private static Object scalarCountryCodeFromRequest(HttpServletRequest request) {
		String[] vs = request.getParameterValues("country_code");
		if (vs == null || vs.length == 0) {
			return null;
		}
		if (vs.length == 1) {
			return MerchantListParamValidator.scalarFrom(vs[0]);
		}
		return MerchantListParamValidator.scalarFrom(java.util.Arrays.asList(vs));
	}

	@Operation(
			summary = "新增商户类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。**无路由权限校验**。"
							+ "body 4 键：name/sort **必填**、parent_id/is_show 可选，双通道：query/form（同名 key 或 key[] 别名）与 application/json body 同名键等价，**JSON body 逐键覆盖**；"
							+ "**JSON 解析失败/非对象 → IOException 未捕获 → 真实 500**。"
							+ "校验：name null/空白/trim >18 字符 → 422「名称必填且不能超过18个字符」；sort null/空白/非整数/超 0-999999 → 422「排序为0-999999的整数」；"
							+ "parent_id null/空白 → 0 顶级，非整数/<0 → 422「父级ID必须大于等于0」；is_show 布尔原样、其他值归一化 ==\"1\" → true 否则 false（缺省 false）。"
							+ "服务（@Transactional）：同公司同父级重名 → 422「名称已存在」；parent_id>0 时父级公司范围查无 → 422「父级数据错误，请检查后重新提交」、"
							+ "父级 level≥2 → 422「只能添加到二级」（新 level=2 或父 level+1）；INSERT 未返回主键 → 422「创建失败」；"
							+ "多语言写入（**Accept-Language 生效**）；UPDATE path（顶级=新 ID；子级=父 path+\",\"+新 ID）0 行 → 422「未查询到更新数据」；通用异常包装 → 422「创建商户类型失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：INSERT merchant_type + 多语言写入 + UPDATE path；**无操作日志**。"
							+ "@Activated(merchant.type.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.type.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "新增商户类型请求体（name/sort 必填，parent_id/is_show 可选；同名 query/form 参数〔含 key[] 别名〕等价，JSON body 逐键覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantTypeCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "top-level",
														summary = "新增顶级类型",
														value = "{\"name\":\"示例类型\",\"sort\":0,\"parent_id\":0,\"is_show\":true}"),
												@ExampleObject(
														name = "under-parent",
														summary = "新增二级类型",
														value = "{\"name\":\"示例子类型\",\"sort\":1,\"parent_id\":1,\"is_show\":true}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（名称必填且不能超过18个字符 / 排序为0-999999的整数 / 父级ID必须大于等于0 / 名称已存在 /"
								+ " 父级数据错误，请检查后重新提交 / 只能添加到二级 / 创建失败 / 未查询到更新数据 / 创建商户类型失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantTypeCreateSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantTypeCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "name 缺失/空白/超长（嵌入 422）",
											value = "{\"data\":{\"message\":\"名称必填且不能超过18个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同公司同父级重名（嵌入 422）",
											value = "{\"data\":{\"message\":\"名称已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-parent",
											summary = "父级查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"父级数据错误，请检查后重新提交\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-level",
											summary = "父级 level≥2（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能添加到二级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.type.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**请求体 JSON 解析失败/非对象（IOException 未包装）**、"
								+ "JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（可选；归一化为多语言表后缀〔缺省 zhCN〕，写入新类型名称译文）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "merchant.type.create")
	@PostMapping(value = "/type/create", name = "新增商户类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> createType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage)
			throws IOException {
		Map<String, Object> params = collectCreateTypeParams(request);

		long companyId = requireOperatorCompanyId(request);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> result = merchantTypeCreateService.createMerchantType(companyId, params, acceptLanguage);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private Map<String, Object> collectCreateTypeParams(HttpServletRequest request) throws IOException {
		Map<String, Object> merged = new LinkedHashMap<>();
		for (String key : CREATE_TYPE_PARAM_KEYS) {
			String[] vals = request.getParameterValues(key);
			if (vals == null || vals.length == 0) {
				vals = request.getParameterValues(key + "[]");
			}
			if (vals != null && vals.length > 0) {
				if (vals.length == 1) {
					merged.put(key, vals[0]);
				} else {
					merged.put(key, new ArrayList<>(Arrays.asList(vals)));
				}
			}
		}
		String ct = request.getContentType();
		if (ct != null) {
			String ctl = ct.toLowerCase(Locale.ROOT);
			if (ctl.contains("application/json")) {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length > 0) {
					Map<String, Object> jsonMap = objectMapper.readValue(buf, new TypeReference<Map<String, Object>>() {});
					for (String k : CREATE_TYPE_PARAM_KEYS) {
						if (jsonMap.containsKey(k)) {
							merged.put(k, jsonMap.get(k));
						}
					}
				}
			}
		}
		return merged;
	}

	private Map<String, Object> requireOperatorUserMap(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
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
		return user;
	}

	private long requireOperatorCompanyId(HttpServletRequest request) {
		Map<String, Object> user = requireOperatorUserMap(request);
		return toLong(user.get("company_id"));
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

	@Operation(
			summary = "更新商户类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。**无路由权限校验**。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的类型ID」（类级 badRequest=NONE（缺省））。"
							+ "body 4 键 name/sort/parent_id/is_show（均可选键），双通道：query/form（同名 key 或 key[] 别名）与 application/json body 同名键等价，**JSON body 逐键覆盖**；"
							+ "**JSON 解析失败/非对象 → IOException 未捕获 → 真实 500**。"
							+ "校验（键存在才校验）：name null/空白 → 422「名称必填且不能超过18个字符」、trim >18 字符 → 422「名称不能超过18个字符」；"
							+ "sort 须 0-999999 整数 → 否则 422「排序为0-999999的整数」；parent_id 须 ≥0 整数 → 否则 422「父级ID必须大于等于0」（**仅校验，不参与 UPDATE**）；"
							+ "is_show 无校验、**恒写入**（布尔原样；其他值归一化 ==\"1\" → true 否则 false；键缺省 → false）。"
							+ "服务（@Transactional，公司范围）：查无 → 422「数据不存在」；同父级重名（排除自身）→ 422「名称已存在」；"
							+ "UPDATE is_show/updated（+name/sort 键存在时），0 行 → 422「未查询到更新数据」；name 键存在时写多语言（**Accept-Language 生效**）；"
							+ "通用异常包装 → 422「更新商户类型失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：上述 UPDATE + 多语言写入；**无操作日志**。"
							+ "@Activated(merchant.type.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.type.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新商户类型请求体（name/sort/parent_id/is_show 4 可选键；同名 query/form 参数〔含 key[] 别名〕等价，JSON body 逐键覆盖；is_show 恒写入，缺省 false）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantTypeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"示例类型\",\"sort\":0,\"is_show\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（名称必填且不能超过18个字符 / 名称不能超过18个字符 / 排序为0-999999的整数 / 父级ID必须大于等于0 /"
								+ " 数据不存在 / 名称已存在 / 未查询到更新数据 / 更新商户类型失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantTypeUpdateSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantTypeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "name 键存在但空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"名称必填且不能超过18个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同父级重名（嵌入 422）",
											value = "{\"data\":{\"message\":\"名称已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "公司内类型查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.type.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的类型ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的类型ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**请求体 JSON 解析失败/非对象（IOException 未包装）**、"
								+ "JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户类型 ID（trim 后 parseLong 且 >0，否则真实 400「无效的类型ID」；公司范围内查无 → 嵌入 422「数据不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（可选；**name 键存在时生效**：归一化为多语言表后缀〔缺省 zhCN〕，同步更新类型名称译文）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "merchant.type.update")
	@PutMapping(value = "/type/{id}", name = "更新商户类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage)
			throws IOException {
		Map<String, Object> params = collectCreateTypeParams(request);

		long companyId = requireOperatorCompanyId(request);
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long typeId;
		try {
			typeId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的类型ID");
		}
		if (typeId <= 0) {
			throw new BadRequestException("无效的类型ID");
		}

		merchantTypeUpdateService.updateMerchantType(companyId, typeId, params, acceptLanguage);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "删除商户类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**路由权限**（assertMerchantTypeDeleteAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的类型ID」（类级 badRequest=NONE（缺省））。无 query/body 入参。"
							+ "删除（@Transactional，**公司范围**）：DELETE merchant_type WHERE company_id AND id；存在直接子类型（parent_id=该 ID）时**级联删除子类型**；"
							+ "**不校验存在性**（repository 恒返回 true，DELETE 0 行也成功）；「删除失败」嵌入 422 仅理论路径。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：上述 DELETE（含级联）+ 操作日志 addLogs（log_type=operator；异常吞掉）；JWT operator_id/merchant_id 非数字 → 真实 500。"
							+ "@Activated(merchant.type.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.type.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（不校验存在性）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）、422（删除失败〔理论路径〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantTypeDeleteSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantTypeDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.type.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的类型ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的类型ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/operator_id/merchant_id 非数字"
								+ "（NumberFormatException）、DB 异常（@Transactional 回滚后上抛）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户类型 ID（trim 后 parseLong 且 >0，否则真实 400「无效的类型ID」；不校验存在性，公司范围内 DELETE 0 行也成功）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "merchant.type.delete")
	@DeleteMapping(value = "/type/{id}", name = "删除商户类型")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Map<String, Object> user = requireOperatorUserMap(request);
		long companyId = toLong(user.get("company_id"));
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		merchantShopRoutePermissionPort.assertMerchantTypeDeleteAllowed(user);

		String tid = id == null ? "" : id.trim();
		long typeId;
		try {
			typeId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的类型ID");
		}
		if (typeId <= 0) {
			throw new BadRequestException("无效的类型ID");
		}

		merchantTypeDeleteService.deleteMerchantType(companyId, typeId);

		Map<?, ?> ud = (Map<?, ?>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", request.getRequestURI());
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", typeId)));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(typeId));
		}
		logCtx.put("operator_name", "删除商户类型");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "可见商户类型列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**路由权限**（assertMerchantVisibleTypeListAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "query 2 键均可选：parent_id（缺省 0；null/空白 → 0；trim parseLong 失败或 <0 → **真实 400 标准 ApiResult**「无效的 parent_id」）；"
							+ "name（trim 非空 → LIKE %值%〔未转义〕；空白忽略）。**语言硬编码 zh-CN**（无 country_code/Accept-Language 入参）。"
							+ "查询恒含 **is_show=true** 过滤；sort ASC + created ASC：parent_id>0 → 该父级直接子级（name 过滤生效）；"
							+ "parent_id=0 → **仅返回有可见子级的顶级类型**（顶级 name 过滤 → 子级计数〔无 name 过滤〕→ 按有子级的顶级 ID 集合重查）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 直接为扁平数组**（行恒 10 键，无 children/cur_level；name 经 zh-CN 多语言解析）。"
							+ "**本端点无 422 业务失败路径**。副作用：无（只读）。"
							+ "@Activated(merchant.visibletype.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.visibletype.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为可见类型扁平数组（行恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）。本端点无 422 业务失败路径。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantVisibleTypeListSuccessEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantVisibleTypeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可见类型成功（扁平行恒 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"company_id\":1,\"name\":\"示例类型\",\"parent_id\":0,"
															+ "\"path\":\"1\",\"sort\":0,\"level\":1,\"created\":1700000000,\"updated\":1700000000,\"is_show\":1}]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.visibletype.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：parent_id trim 后非数字或 <0 →「无效的 parent_id」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-parent-id",
												value = "{\"code\":400,\"msg\":\"无效的 parent_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "parent_id", required = false,
			description = "父级 ID（可选；缺省 0；null/空白 → 0；>0 → 该父级直接可见子级；0 → 仅有可见子级的顶级类型；trim 后非数字或 <0 → 真实 400「无效的 parent_id」）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "类型名称筛选（可选；trim 非空 → LIKE %值%〔未转义〕；空白忽略）",
			schema = @Schema(type = "string"), example = "示例类型")
	@Activated(routeAlias = "merchant.visibletype.list")
	@GetMapping(value = "/visibletype/list", name = "可见商户类型列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getVisibleTypeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "parent_id", required = false, defaultValue = "0") String parentIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name) {
		Map<String, Object> user = requireOperatorUserMap(request);
		long companyId = toLong(user.get("company_id"));
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		merchantShopRoutePermissionPort.assertMerchantVisibleTypeListAllowed(user);

		long parentId = parseParentId(parentIdRaw);
		List<Map<String, Object>> data =
				merchantTypeVisibleListQueryService.queryVisibleTypeList(companyId, parentId, name, "zh-CN");
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseParentId(String parentIdRaw) {
		if (parentIdRaw == null) {
			return 0L;
		}
		String t = parentIdRaw.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			long v = Long.parseLong(t);
			if (v < 0) {
				throw new BadRequestException("无效的 parent_id");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的 parent_id");
		}
	}
}
