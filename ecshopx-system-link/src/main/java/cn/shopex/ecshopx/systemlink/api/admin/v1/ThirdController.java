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

package cn.shopex.ecshopx.systemlink.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.systemlink.service.third.ThirdShopexErpSettingAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingSetBodyDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkShopexErpSettingSetActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-ShopexERP对接", description = "shopexerp 配置获取/保存（system-link third）")
@RestController("systemLinkThirdAdminV1")
@RequestMapping("/api/v1")
public class ThirdController {

	private final ThirdShopexErpSettingAdminService thirdShopexErpSettingAdminService;

	public ThirdController(ThirdShopexErpSettingAdminService thirdShopexErpSettingAdminService) {
		this.thirdShopexErpSettingAdminService = thirdShopexErpSettingAdminService;
	}

	@Operation(
			summary = "shopexerp配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**；0/负数被接受）。**@FlexibleBody(requ"
					+ "ired=false) Map，读取 node_id/is_open/openapi_flag/openapi_token/is_openapi_open 五键**；JSON "
					+ "请求 query+body 合并（body 覆盖），非 JSON body 优先 query 兜底。is_open/is_openapi_open **仅布尔 true 或字符"
					+ "串 \"true\"（大小写敏感）判开启**；其余三键 toString+trim（缺省空串）。**保存语义：五键全量覆盖写 Redis（不保留旧缓存其他键——与聚水潭保存不同"
					+ "）**。**成功直接返回 {\"data\":{\"status\":true}}（无 code/msg 包装）**。@Activated(third.shopexerp.se"
					+ "tting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。POST 触发"
					+ " @ShopLog。",
			operationId = "third.shopexerp.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SystemLinkShopexErpSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "开启 ERP 与 openapi（键亦可走 query）",
													value =
													"{\"node_id\":\"erp-node-01\",\"is_open\":\"true\",\"openapi_flag\":\"1\",\"openapi_token"
													+ "\":\"token-abc123\",\"is_openapi_open\":\"true\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{\"status\":true}}（无 code/msg 包装）**。"
								+ "业务失败：data.status_code=422（配置序列化失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SystemLinkShopexErpSettingSetSuccessEnvelopeDoc.class,
													SystemLinkShopexErpSettingSetBizFailEnvelopeDoc.class,
													SystemLinkShopexErpSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
													value =
													"{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "序列化失败（嵌入 422，实际难以触发）",
											value = "{\"data\":{\"message\":\"配置序列化失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.shopexerp.setting.set】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 无效 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.shopexerp.setting.set")
	@PostMapping(value = "/third/shopexerp/setting", name = "shopexerp配置信息保存")
	public ResponseEntity<Map<String, Object>> setShopexErpSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		thirdShopexErpSettingAdminService.setShopexErpSetting(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取shopexerp配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**；0/负数被接受）。无业务入参；只读 Redis，无写副作用"
					+ "。**mapping.name「获取shopexerp配置信息保存」为历史命名，实际为获取**。数据源 Redis（ShopexErpSettingRedisAccessor；"
					+ "保存端写入恒 5 键 node_id/is_open/openapi_flag/openapi_token/is_openapi_open）。**成功直接返回 {\"data"
					+ "\":{...}}（无 code/msg 包装）**：键缺失 → 默认 {is_open:false,node_id:\"\"}；**缓存 JSON 解析失败 → data=n"
					+ "ull（仍 200）**；openapi_token 明文返回（无掩码）。@Activated(third.shopexerp.setting.get) 失败 → HTTP 2"
					+ "00 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "third.shopexerp.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{...}}（无 code/msg 包装）**；无缓存默认 2 键；解析失败 data=null。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SystemLinkShopexErpSettingGetSuccessEnvelopeDoc.class,
													SystemLinkShopexErpSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（5 键，token 明文）",
													value =
													"{\"data\":{\"node_id\":\"erp-node-01\",\"is_open\":true,\"openapi_flag\":\"1\",\"openapi"
													+ "_token\":\"token-abc123\",\"is_openapi_open\":true}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（默认 2 键）",
											value = "{\"data\":{\"is_open\":false,\"node_id\":\"\"}}"),
									@ExampleObject(
											name = "success-null",
											summary = "缓存解析失败（data=null）",
											value = "{\"data\":null}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.shopexerp.setting.get】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 无效 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.shopexerp.setting.get")
	@GetMapping(value = "/third/shopexerp/setting", name = "获取shopexerp配置信息保存")
	public ResponseEntity<Map<String, Object>> getShopexErpSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> payload = thirdShopexErpSettingAdminService.getShopexErpSetting(companyId);
		Map<String, Object> body = new LinkedHashMap<>(2);
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		if (body != null) {
			return new LinkedHashMap<>(body);
		}
		return new LinkedHashMap<>(parameterMapToMap(request));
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

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
