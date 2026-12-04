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
import cn.shopex.ecshopx.systemlink.service.wdterp.WdtErpSettingAdminService;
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
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingSetBodyDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkWdtErpSettingSetActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-旺店通对接", description = "旺店通配置获取/保存（system-link wdterp）")
@RestController("systemLinkWdtErpAdminV1")
@RequestMapping("/api/v1")
public class WdtErpController {

	private final WdtErpSettingAdminService wdtErpSettingAdminService;

	public WdtErpController(WdtErpSettingAdminService wdtErpSettingAdminService) {
		this.wdtErpSettingAdminService = wdtErpSettingAdminService;
	}

	@Operation(
			summary = "旺店通配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**；0/负数被接受）。**@FlexibleBody(requ"
					+ "ired=false) Map，读取 is_open/sid/app_key/app_secret/shop_no 五键**；JSON 请求 query+body 合并（bod"
					+ "y 覆盖），非 JSON body 优先 query 兜底。is_open **仅布尔 true 或字符串 \"true\"（大小写敏感）判开启**；其余四键 trim（缺省空"
					+ "串）。**开启时同步调旺店通 setting.Shop.queryShop**（platform_id=127+shop_no，用本次凭据）：调用异常/fail_msg → 4"
					+ "22「调用旺店通失败:{原因}」；total_count=0/details 空/shop_id 缺失 → 422「店铺编码不存在」；通过则写 shop_id（Long，非数字"
					+ " → 422 invalid shop_id）。**保存语义：全量覆盖写 Redis（恒 6 键+开启时 shop_id；不保留旧缓存其他键），校验失败缓存不写入**。**成功"
					+ "直接返回 {\"data\":{\"status\":true}}（无 code/msg 包装）**。@Activated(third.wdterp.setting.set) "
					+ "失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。POST 触发 @ShopLog。",
			operationId = "third.wdterp.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SystemLinkWdtErpSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "开启对接（触发店铺编码远程校验；键亦可走 query）",
													value =
													"{\"is_open\":\"true\",\"sid\":\"wdt-sid-001\",\"app_key\":\"wdt-ak-001\",\"app_secret\":"
													+ "\"wdt-secret-abc123\",\"shop_no\":\"SHOP-001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{\"status\":true}}（无 code/msg 包装）**。"
								+ "业务失败：data.status_code=422（调用旺店通失败:{原因} / 店铺编码不存在 / 配置序列化失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SystemLinkWdtErpSettingSetSuccessEnvelopeDoc.class,
													SystemLinkWdtErpSettingSetBizFailEnvelopeDoc.class,
													SystemLinkWdtErpSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（店铺校验通过）",
													value =
													"{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "店铺编码不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺编码不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-call",
											summary = "远程调用失败（嵌入 422，原因透传）",
											value = "{\"data\":{\"message\":\"调用旺店通失败:connect timeout\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.wdterp.setting.set】\",\"status_code\":500,\"code"
													+ "\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态（远程调用异常已包装 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.wdterp.setting.set")
	@PostMapping(value = "/third/wdterp/setting", name = "旺店通配置信息保存")
	public ResponseEntity<Map<String, Object>> setSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		wdtErpSettingAdminService.setSetting(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取旺店通配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**；0/负数被接受）。无业务入参；只读 Redis，无写副作用"
					+ "。**mapping.name「获取旺店通配置信息保存」为历史命名，实际为获取**。数据源 Redis 键 WdtErpSetting:{sha1(company_id)}（保"
					+ "存端写入恒 6 键 is_open/sid/app_key/app_secret/shop_no/company_id，开启时另含 shop_id）；缺失/非法 → {is_o"
					+ "pen:false}；正常整体透传。**成功直接返回 {\"data\":{...}}（无 code/msg 包装）**；**app_secret 明文返回（无掩码）**。@A"
					+ "ctivated(third.wdterp.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（4005"
					+ "00/400002/42014）。类级 @ShopLog。",
			operationId = "third.wdterp.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{...}}（无 code/msg 包装）**；无缓存默认 {is_open:false}。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SystemLinkWdtErpSettingGetSuccessEnvelopeDoc.class,
													SystemLinkWdtErpSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已开启（7 键含 shop_id，secret 明文）",
													value =
													"{\"data\":{\"is_open\":true,\"sid\":\"wdt-sid-001\",\"app_key\":\"wdt-ak-001\",\"app_sec"
													+ "ret\":\"wdt-secret-abc123\",\"shop_no\":\"SHOP-001\",\"company_id\":1,\"shop_id\":888}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（is_open=false）",
											value = "{\"data\":{\"is_open\":false}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.wdterp.setting.get】\",\"status_code\":500,\"code"
													+ "\":400500}}")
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
	@Activated(routeAlias = "third.wdterp.setting.get")
	@GetMapping(value = "/third/wdterp/setting", name = "获取旺店通配置信息保存")
	public ResponseEntity<Map<String, Object>> getSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> data = wdtErpSettingAdminService.getSetting(companyId);
		return ResponseEntity.ok(Map.of("data", data));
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
