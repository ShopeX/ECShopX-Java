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

package cn.shopex.ecshopx.im.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImEchatGetForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImEchatGetPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImEchatGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImEchatSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImEchatSaveBodyDoc;
import cn.shopex.ecshopx.im.service.EChatConfigService;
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

@AdminAuth
@ShopLog
@DingoResponse(badRequest = DingoResponse.BadRequestStyle.DINGO_FIXED)
@Tag(name = "管理端-IM客服", description = "一洽客服配置读写（im echat）")
@RestController("imEChatAdminV1")
@RequestMapping("/api/v1")
public class EChatController {

	private final EChatConfigService eChatConfigService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public EChatController(
			EChatConfigService eChatConfigService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.eChatConfigService = eChatConfigService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取一洽配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "**无显式入参**（不读取 body/query）；**无 @Activated**（无激活/菜单权限失败形态）。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」，GlobalExceptionHandler 检测到类级 Dingo 注解存在 → "
							+ "**HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → NumberFormatException → 真实 500。"
							+ "读取：Redis im:echat:{companyId}；空/解析失败/null → 默认 {is_open:false,echat_url:\"\"}；"
							+ "命中 → 存储 JSON 透传 + is_open 缺失/null 补 Boolean false、echat_url 缺失/null 补 \"\""
							+ "（保存端点仅写 is_open 归一字符串 \"true\"/\"false\" 与 echat_url 两键）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{is_open,echat_url}}**。只读 Redis，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "im.echat.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={is_open,echat_url}（无配置返回默认值）；"
								+ "公司未激活（ForbiddenException + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImEchatGetSuccessEnvelopeDoc.class,
													ImEchatGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已保存配置（is_open 存储字符串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":\"true\",\"echat_url\":\"https://echat.example.com/chat\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（默认值，is_open 布尔 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"echat_url\":\"\"}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImEchatGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/im/echat", name = "获取一洽配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);
		Map<String, Object> result = eChatConfigService.getInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "保存一洽配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "**无 @Activated**（无激活/菜单权限失败形态）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」→ **HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → 真实 500。"
							+ "**仅读取 is_open/echat_url 两键**：is_open 归一（null → \"false\"；Boolean 原值；**Number 0 → \"true\"、非 0 → \"false\"**；"
							+ "字符串严格等于 \"true\" → \"true\"，其余 → \"false\"；归一后恒非空，「开启状态必填」校验不可达）；"
							+ "echat_url 必填（null/空白 → BadRequestException「一洽客服链接地址必填」，类级 badRequest=DINGO_FIXED → **HTTP 200 包装 422**）。其余键不读取。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{is_open,echat_url}}**（写 Redis 后返回 getInfo 结果，契约同读取端点）。"
							+ "副作用：Redis im:echat:{companyId} 写入（payload 仅 is_open/echat_url）；显式操作员日志（operator_name=保存一洽配置，"
							+ "params=合并入参 JSON，ip=X-Forwarded-For 首值/remoteAddr；日志异常忽略不影响响应）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "im.echat.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存一洽配置入参（@FlexibleBody；echat_url 必填；is_open 可选归一；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ImEchatSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "open",
														summary = "开启并设置客服链接",
														value = "{\"is_open\":\"true\",\"echat_url\":\"https://echat.example.com/chat\"}"),
												@ExampleObject(
														name = "close",
														summary = "关闭（is_open 缺省即 false）",
														value = "{\"echat_url\":\"https://echat.example.com/chat\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={is_open,echat_url}（契约同读取端点）；"
								+ "echat_url 缺失（类级 DINGO_FIXED 包装）→ {data:{message,status_code:422}}；"
								+ "公司未激活（Forbidden + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImEchatGetSuccessEnvelopeDoc.class,
													ImEchatSaveBizFailEnvelopeDoc.class,
													ImEchatGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（返回写入后配置）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":\"true\",\"echat_url\":\"https://echat.example.com/chat\"}}"),
									@ExampleObject(
											name = "biz-url-missing",
											summary = "echat_url 缺失/空白（包装 422）",
											value = "{\"data\":{\"message\":\"一洽客服链接地址必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImEchatGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/im/echat", name = "保存一洽配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("is_open", normalizeIsOpen(merged.get("is_open")));
		Object urlObj = merged.get("echat_url");
		payload.put("echat_url", urlObj != null ? urlObj : null);

		Map<String, Object> result = eChatConfigService.saveInfo(companyId, payload);

		int operatorIdInt = readOperatorIdForLog(ud);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", operatorIdInt);
		logCtx.put("request_uri", "/api/v1/im/echat");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "保存一洽配置");
		logCtx.put("log_type", "operator");
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
			// align with middleware: logging must not affect the response
		}

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String normalizeIsOpen(Object v) {
		if (v == null) {
			return "false";
		}
		if (v instanceof Boolean b) {
			return Boolean.TRUE.equals(b) ? "true" : "false";
		}
		if (v instanceof Number n) {
			return n.doubleValue() == 0.0 ? "true" : "false";
		}
		if (v instanceof CharSequence cs) {
			return "true".contentEquals(cs) ? "true" : "false";
		}
		String str = String.valueOf(v);
		return "true".contentEquals(str) ? "true" : "false";
	}

	private static Map<String, Object> requireOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		return user;
	}

	private static long requireCompanyId(Map<String, Object> user) {
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		return companyId;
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

	private static int readOperatorIdForLog(Map<String, Object> ud) {
		Object opIdObj = ud.get("operator_id");
		if (opIdObj instanceof Number n) {
			return (int) n.longValue();
		}
		if (opIdObj != null) {
			try {
				return (int) Long.parseLong(opIdObj.toString());
			} catch (NumberFormatException e) {
				return 0;
			}
		}
		return 0;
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
