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
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingSetBodyDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyOmsSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.thirdparty.service.oms.OmsSettingAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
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
@Tag(name = "管理端-OMS对接", description = "OMS 对接配置（third-party oms）")
@RestController("thirdPartyOmsAdminV1")
@RequestMapping("/api/v1")
public class OmsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final OmsSettingAdminService omsSettingAdminService;

	public OmsController(OmsSettingAdminService omsSettingAdminService) {
		this.omsSettingAdminService = omsSettingAdminService;
	}

	@Operation(
			summary = "OMS对接配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。**@FlexibleBody(required=false) Map + mer"
					+ "geInputLikeFlexibleResolver**：jsonLike → query/表单与 body 合并（body 覆盖）；否则 body 优先；JSON body"
					+ " 非法 → 真实 400「请求体格式错误」。**仅读取 config 键**（其余键忽略；config 缺失=null → 存空串，查询回 []）：字符串原样存；数字/布尔 S"
					+ "tring.valueOf；Map/List/数组/其他对象序列化（失败 → 422「配置序列化失败」）。消费方已证键（orders InvoicePushOmsJobServ"
					+ "ice）：host/node（空白回退 node_id）/secret，三者 trim 非空才推送发票。副作用：Redis SET OmsSettingReidsId:{sha"
					+ "1(companyId)}（无 TTL，无 DB 写入）；写入 DataAccessException → 422「Redis 不可用，请稍后重试」。成功为**裸 {data:"
					+ "{status:true}} 信封（无 code/msg）**。POST 触发类级 @ShopLog；produces=application/json。@Activated("
					+ "third.oms.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42"
					+ "014）。",
			operationId = "third.oms.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "仅读取 config 键；可缺省（config=null → 存空串）；jsonLike 时 query/表单与 body 合并",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThirdPartyOmsSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "保存 OMS 连接配置",
															value =
															"{\"config\":{\"host\":\"https://oms.example.com/api\",\"node\":\"node-001\",\"secret\":"
															+ "\"oms-demo-secret\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:{status:true}}。业务失败：data.status_code=422（配置序列化失败 / Redis 不可用，请稍后重试）。"
						+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyOmsSettingSetSuccessEnvelopeDoc.class,
													ThirdPartyOmsSettingSetBizFailEnvelopeDoc.class,
													ThirdPartyOmsSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 不可用（嵌入 422）",
											value = "{\"data\":{\"message\":\"Redis 不可用，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.oms.setting.set】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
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
	@Activated(routeAlias = "third.oms.setting.set")
	@PostMapping(value = "/third/oms/setting", name = "OMS对接配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> setOmsSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		omsSettingAdminService.setOmsSetting(companyId, merged.get("config"));
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		Map<String, Object> bodyOut = new LinkedHashMap<>();
		bodyOut.put("data", data);
		return bodyOut;
	}

	@Operation(
			summary = "获取OMS对接配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。无 query/path/body 入参。只读 Redis OmsSettingR"
					+ "eidsId:{sha1(companyId)}：键缺失/空串/「0」→ data=[]；命中 JSON readValue **原样透传**（对象/数组/标量均可，非固定契约"
					+ "）；非法 JSON → data=null。已证消费键（orders InvoicePushOmsJobService.omsConnectionParamsPresent）："
					+ "host/node（空白回退 node_id）/secret，三者 trim 非空才推送发票；其余键调用方自定义。成功为**裸 {data:...} 信封（无 code/msg"
					+ "）**。读取 DataAccessException → HTTP 200 + data.status_code=422「Redis 不可用，请稍后重试」。@Activated"
					+ "(third.oms.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4"
					+ "2014）。类级 @ShopLog。",
			operationId = "third.oms.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:...}（JSON 透传；未配置/「0」→ []；非法 JSON → null）。业务失败：data.status_code=422（R"
						+ "edis 不可用，请稍后重试）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyOmsSettingGetSuccessEnvelopeDoc.class,
													ThirdPartyOmsSettingGetBizFailEnvelopeDoc.class,
													ThirdPartyOmsSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（已证消费键样例）",
											value =
													"{\"data\":{\"host\":\"https://oms.example.com/api\",\"node\":\"node-001\",\"secret\":\"o"
													+ "ms-demo-secret\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/空串/「0」（data=[]）",
											value = "{\"data\":[]}"),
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
													"{\"data\":{\"message\":\"您没有操作权限【third.oms.setting.get】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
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
	@Activated(routeAlias = "third.oms.setting.get")
	@GetMapping(value = "/third/oms/setting", name = "获取OMS对接配置")
	public ResponseEntity<Map<String, Object>> getOmsSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Object data = omsSettingAdminService.getOmsSetting(companyId);
		Map<String, Object> body = new LinkedHashMap<>();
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
