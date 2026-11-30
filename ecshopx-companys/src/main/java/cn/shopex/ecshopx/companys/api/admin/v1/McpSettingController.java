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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMcpSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMcpSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMcpSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMcpSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMcpSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.setting.McpSettingRedisService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-MCP 设置", description = "公司 MCP 服务开关与端点信息的读取与保存")
@RestController("companysAdminV1McpSetting")
@RequestMapping("/api/v1")
public class McpSettingController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final McpSettingRedisService mcpSettingRedisService;

	public McpSettingController(McpSettingRedisService mcpSettingRedisService) {
		this.mcpSettingRedisService = mcpSettingRedisService;
	}

	@Operation(
			summary = "获取 MCP 设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=setting.mcp.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（属性空/company_id null/非数字 → UnauthorizedException「未登录」；"
							+ "unauthorized=true 不透传 → 401 包装 code=401001；本控制器不做 ≤0 校验）。"
							+ " 无显式请求参数；隐含头 X-Forwarded-Proto + X-Forwarded-Host（两者均非空白时作为请求基址，"
							+ "否则 requestURL 去 URI）用于 mcp_url 回退拼接。"
							+ " 读 Redis mcpSetting:{companyId}：缺失/读取/解析失败静默归 enabled=false。"
							+ " 成功 data 恒 3 键：enabled（存储归一：Boolean 原样 / \"1\"/\"true\"/\"yes\" 不分大小写 true /"
							+ " \"0\"/\"false\"/\"no\" false / 其余含缺失 false）、mcp_url（ecx.mcp.public-base-url 优先，"
							+ "否则请求基址；去尾 / 后拼 ecx.mcp.path 缺省 /api/mcp）、server_name（恒 ecshopx-admin）。"
							+ " 无业务 422 形态；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 只读；无写库、无第三方网络。",
			operationId = "companys.mcp.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 3 键 enabled/mcp_url/server_name。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysMcpSettingGetSuccessEnvelopeDoc.class,
													CompanysMcpSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未开启（enabled=false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":false,"
															+ "\"mcp_url\":\"https://shop.example.com/api/mcp\",\"server_name\":\"ecshopx-admin\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器「未登录」（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器未登录（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "setting.mcp.get")
	@GetMapping(value = "/setting/mcp", name = "获取 MCP 设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMcpSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = mcpSettingRedisService.getSetting(companyId, requestBaseUrl(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存 MCP 设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=setting.mcp.set)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（属性空/company_id null/非数字 → UnauthorizedException「未登录」；"
							+ "unauthorized=true 不透传 → 401 包装 code=401001；本控制器不做 ≤0 校验）。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)。仅读 enabled 一键：Boolean 原样 / \"1\"/\"true\"/\"yes\"（不分大小写）存 true /"
							+ " \"0\"/\"false\"/\"no\" / 缺失/其他值存 false；**未传键会被重置为 false**。"
							+ " 整键覆盖写 Redis mcpSetting:{companyId}；写入异常抛 IllegalStateException →"
							+ " **HTTP 500 固定「服务器内部错误」**（原文案不透出）。"
							+ " 成功回读 getSetting：data 恒 3 键 enabled/mcp_url/server_name（与 GET 同构；"
							+ "mcp_url 取 ecx.mcp.public-base-url 或请求基址[X-Forwarded-Proto+Host 或 requestURL 去 URI]去尾 / + ecx.mcp.path 缺省 /api/mcp）。"
							+ " 无业务 422 形态；@Activated 200+500+code；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；"
							+ "403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 整键覆盖写；无数据库写、无第三方网络。",
			operationId = "companys.mcp.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存 MCP 设置请求体（仅 enabled 一键；可改用等价 query 传参；未传键重置 false）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysMcpSettingSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "set-on",
														summary = "开启 MCP（JSON 布尔 true）",
														value = "{\"enabled\":true}"),
												@ExampleObject(
														name = "set-off",
														summary = "关闭（缺失同效）",
														value = "{\"enabled\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 3 键 enabled/mcp_url/server_name（保存后回读）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysMcpSettingSetSuccessEnvelopeDoc.class,
													CompanysMcpSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 3 键回读）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true,"
															+ "\"mcp_url\":\"https://shop.example.com/api/mcp\",\"server_name\":\"ecshopx-admin\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器「未登录」（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器未登录（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；含 Redis 写入失败"
								+ "（IllegalStateException「保存 MCP 设置失败」原文不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "setting.mcp.set")
	@PostMapping(value = "/setting/mcp", name = "保存 MCP 设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setMcpSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data =
				mcpSettingRedisService.saveSetting(companyId, merged, requestBaseUrl(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String requestBaseUrl(HttpServletRequest request) {
		String forwardedProto = request.getHeader("X-Forwarded-Proto");
		String forwardedHost = request.getHeader("X-Forwarded-Host");
		if (StringUtils.hasText(forwardedProto) && StringUtils.hasText(forwardedHost)) {
			return forwardedProto.trim() + "://" + forwardedHost.trim();
		}
		StringBuffer url = request.getRequestURL();
		String uri = request.getRequestURI();
		if (url != null && StringUtils.hasText(uri) && url.length() >= uri.length()) {
			return url.substring(0, url.length() - uri.length());
		}
		return "";
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(v));
		}
		catch (NumberFormatException ex) {
			throw new UnauthorizedException("未登录");
		}
	}
}
