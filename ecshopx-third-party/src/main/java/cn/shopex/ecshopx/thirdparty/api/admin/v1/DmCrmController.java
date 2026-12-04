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

package cn.shopex.ecshopx.thirdparty.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingSetBodyDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyDmCrmSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmSettingAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-达摩CRM", description = "达摩 CRM 对接配置（third-party dmcrm）")
@RestController("thirdPartyDmCrmAdminV1")
@RequestMapping("/api/v1")
public class DmCrmController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final DmCrmSettingAdminService dmCrmSettingAdminService;

	public DmCrmController(DmCrmSettingAdminService dmCrmSettingAdminService) {
		this.dmCrmSettingAdminService = dmCrmSettingAdminService;
	}

	@Operation(
			summary = "达摩CRM配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **UnauthorizedException「未登录」→ unauthorized=true 包装 → 真实 401 固定文案 code=401001*"
					+ "*；≤0 不拦截）。**@FlexibleBody(required=false) Map + mergeInputLikeFlexibleResolver**：jsonLik"
					+ "e → query/表单参数与 body 合并（body 同名覆盖）；否则 body 优先，body null 用参数表；JSON body 非法 JSON → 真实 400「"
					+ "请求体格式错误」。ent_sign/app_key/app_secret 键存在且非 null 必填（缺失 → 422「缺少参数 {名}」，保存值 trim）；is_open "
					+ "Boolean 原样、其余仅「true」→ true（缺省 false）；url 可选 trim 缺省空串；未知键忽略。副作用：Redis SET DmCrmSetting:{"
					+ "sha1(companyId)}（恒 7 键 JSON，**encodeAESKey=app_secret 原文**，无 TTL，无 DB 写入）；序列化失败 → 422「配置"
					+ "序列化失败」；写入 DataAccessException → 422「Redis 不可用，请稍后重试」。成功为**裸 {data:{status:true}} 信封（无 co"
					+ "de/msg）**。POST 触发类级 @ShopLog。@Activated(third.dmcrm.setting.set) 失败 → HTTP 200 + data.st"
					+ "atus_code=500 + data.code（400500/400002/42014）。",
			operationId = "third.dmcrm.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "jsonLike 时 query/表单参数与 body 合并（body 覆盖）；非 jsonLike body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThirdPartyDmCrmSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "开启并保存全部配置",
															value =
															"{\"ent_sign\":\"shopex-demo\",\"app_key\":\"dm-app-key\",\"app_secret\":\"dm-app-secret"
															+ "\",\"is_open\":true,\"url\":\"https://dm.example.com/api\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:{status:true}}。参数/业务失败：data.status_code=422（缺少参数 ent_sign/app_key/ap"
						+ "p_secret / 配置序列化失败 / Redis 不可用，请稍后重试）。@Activated 失败：data.status_code=500 + code（400500/4"
						+ "00002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyDmCrmSettingSetSuccessEnvelopeDoc.class,
													ThirdPartyDmCrmSettingSetBizFailEnvelopeDoc.class,
													ThirdPartyDmCrmSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-ent-sign",
											summary = "缺少 ent_sign（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少参数 ent_sign\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.dmcrm.setting.set】\",\"status_code\":500,\"code\""
													+ ":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.dmcrm.setting.set")
	@PostMapping(value = "/third/dmcrm/setting", name = "达摩CRM配置信息保存")
	public ResponseEntity<Map<String, Object>> setSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		dmCrmSettingAdminService.setSetting(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取达摩CRM配置信息保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **UnauthorizedException「未登录」→ unauthorized=true 包装 → 真实 401 {data:{message:Un"
					+ "able to authenticate user.,code:401001,status_code:401}}**，原文案不透传；company_id ≤0 不拦截）。无 q"
					+ "uery/path/body 入参。**mapping.name 历史误名「获取达摩CRM配置信息保存」，实为查询**。只读 Redis DmCrmSetting:{sha1("
					+ "companyId)}：未配置/「0」/空白 → data 仅 {is_open:false}；命中 JSON readValue 原样透传（setSetting 写入恒 7 "
					+ "键 is_open/ent_sign/app_key/app_secret/encodeAESKey/url/company_id；encodeAESKey 恒等于写入时 ap"
					+ "p_secret 原文）；非法 JSON → data=null。成功为**裸 {data:...} 信封（无 code/msg）**。读取 DataAccessExcepti"
					+ "on → HTTP 200 + data.status_code=422「Redis 不可用，请稍后重试」。@Activated(third.dmcrm.setting.get"
					+ ") 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "third.dmcrm.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:...}（已配置恒 7 键 / 未配置仅 is_open=false / 非法 JSON → null）。业务失败：data.statu"
						+ "s_code=422（Redis 不可用，请稍后重试）。@Activated 失败：data.status_code=500 + code（400500/400002/4201"
						+ "4）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyDmCrmSettingGetSuccessEnvelopeDoc.class,
													ThirdPartyDmCrmSettingGetBizFailEnvelopeDoc.class,
													ThirdPartyDmCrmSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（恒 7 键）",
											value =
													"{\"data\":{\"is_open\":true,\"ent_sign\":\"shopex-demo\",\"app_key\":\"dm-app-key\",\"ap"
													+ "p_secret\":\"dm-app-secret\",\"encodeAESKey\":\"dm-app-secret\",\"url\":\"https://dm.exa"
													+ "mple.com/api\",\"company_id\":1}}"),
									@ExampleObject(
											name = "success-closed",
											summary = "未配置/「0」/空白（仅 is_open=false）",
											value = "{\"data\":{\"is_open\":false}}"),
									@ExampleObject(
											name = "success-invalid-json",
											summary = "存储非法 JSON（data=null）",
											value = "{\"data\":null}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 不可用（嵌入 422）",
											value = "{\"data\":{\"message\":\"Redis 不可用，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.dmcrm.setting.get】\",\"status_code\":500,\"code\""
													+ ":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.dmcrm.setting.get")
	@GetMapping(value = "/third/dmcrm/setting", name = "获取达摩CRM配置信息保存")
	public ResponseEntity<Map<String, Object>> getSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Object data = dmCrmSettingAdminService.getSetting(companyId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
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
