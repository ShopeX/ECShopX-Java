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

package cn.shopex.ecshopx.companys.api.pos.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.PosJwtIssuerPort;
import cn.shopex.ecshopx.common.auth.PosJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosEmptyBody422EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosFilter401EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosLogoutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosMeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.pos.v1.doc.CompanysPosUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.companys.service.posauth.PosAuthMessages;
import cn.shopex.ecshopx.companys.service.posauth.PosAuthService;
import cn.shopex.ecshopx.companys.service.posauth.PosMeService;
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
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** POS 终端鉴权入口（ECX-10532 登录）。 */
@Tag(name = "POS-账号鉴权", description = "POS 终端登录、登出与角色权限查询（独立 POS JWT，非 admin/front 分组）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		unauthorizedPassMessage = true,
		notFound = false)
@RestController("companysPosV1PosAuth")
@RequestMapping("/api/v1/pos/auth")
public class PosAuthController {

	private final PosAuthService posAuthService;
	private final PosJwtIssuerPort posJwtIssuerPort;
	private final PosMeService posMeService;
	private final MessageSource messageSource;

	public PosAuthController(
			PosAuthService posAuthService,
			PosJwtIssuerPort posJwtIssuerPort,
			PosMeService posMeService,
			MessageSource messageSource) {
		this.posAuthService = posAuthService;
		this.posJwtIssuerPort = posJwtIssuerPort;
		this.posMeService = posMeService;
		this.messageSource = messageSource;
	}

	@Operation(
			summary = "POS账号登录",
			description =
					"鉴权面：**公开端点（无需 token）**，本控制器在 `api.pos` 包，"
							+ "**不属于 admin/front/openapi 任一分组**，仅出现在默认规格 `/v3/api-docs`。"
							+ "**入参只读 employee_no 与 password 两键**；`@FlexibleBody` **required=true**："
							+ "JSON 分支读原始 body（空 body → 嵌入 422「请求体不能为空」，HTTP 200）；"
							+ "**非 JSON 走 request 参数表**（form-urlencoded，**query 参数同样参与**），表空同样 422。"
							+ "**JSON 分支不合并 query**。"
							+ "校验顺序：employee_no trim 后非空且 **长度≤30** → password 非空（**不 trim**）→ "
							+ "按 employee_no 查账号（**列 collation 大小写不敏感**）→ 无记录/解密失败/密码不符 → 401「账号或密码错误」；"
							+ "**同员工号多行 → 401「账号数据异常，请联系管理员」**；"
							+ "status=disabled → 401「账号已禁用」、resigned → 401「账号已离职」、其它非 enabled → 401「账号或密码错误」。"
							+ "门店校验：company_id/distributor_id 须 >0 且门店存在，"
							+ "**is_valid ∈ {true,false,1,0} 均可登录**（禁用门店也放行）；"
							+ "closed → 401「门店已闭店，无法登录」、delete → 401「门店已撤店，无法登录」、其它/缺失 → 401「门店不存在，无法登录」。"
							+ "**所有失败均为真实 HTTP 401**（类级 unauthorizedPassMessage=true，Dingo 信封 code 401001，文案随语言切换）。"
							+ "**成功为标准 ApiResult，data 恒 8 键**（token/id/employee_no/name/role/company_id/distributor_id/status），"
							+ "**不含 mobile/email/密码密文**；name 为 null 输出空串；status 恒 enabled。"
							+ "**副作用**：签发并登记 POS JWT（token_kind=pos）。",
			operationId = "pos.auth.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "POS 登录入参（employee_no + password；body 为空 → 嵌入 422）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = CompanysPosLoginBodyDoc.class),
										examples =
												@ExampleObject(
														name = "login-json",
														value = "{\"employee_no\":\"A01\",\"password\":\"Passw0rd!\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = CompanysPosLoginBodyDoc.class),
										examples =
												@ExampleObject(
														name = "login-form",
														value = "employee_no=A01&password=Passw0rd%21"))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 8 键。"
								+ "请求体缺失同 200：{data:{message:请求体不能为空,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									CompanysPosLoginSuccessEnvelopeDoc.class,
									CompanysPosEmptyBody422EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（含 POS JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJ0b2tlbl9raW5kIjoicG9zIn0.signature\","
															+ "\"id\":12,\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"role\":\"clerk\",\"company_id\":38,"
															+ "\"distributor_id\":1024,\"status\":\"enabled\"}}"),
									@ExampleObject(
											name = "empty-body",
											summary = "请求体缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：凭据/账号状态/门店校验失败 → "
								+ "Dingo {data:{message:业务文案,code:401001,status_code:401}}（文案随 MessageSource 语言切换）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosUnauthorized401EnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value = "{\"data\":{\"message\":\"账号或密码错误\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "account-disabled",
											value = "{\"data\":{\"message\":\"账号已禁用\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "shop-closed",
											value = "{\"data\":{\"message\":\"门店已闭店，无法登录\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/login", name = "POS账号登录")
	public ResponseEntity<ApiResult<Map<String, Object>>> login(
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> b = body == null ? Map.of() : body;
		String employeeNo = str(b.get("employee_no"));
		String password = str(b.get("password"));
		return ResponseEntity.ok(ApiResult.ok(posAuthService.login(employeeNo, password)));
	}

	@Operation(
			summary = "POS账号登出",
			description =
					"鉴权面：**POS JWT（Authorization: Bearer {token}，token_kind=pos）**，"
							+ "由 PosJwtAuthenticationFilter 校验；本控制器在 `api.pos` 包，"
							+ "**不属于 admin/front/openapi 分组**，仅出现在默认规格 `/v3/api-docs`，"
							+ "故 security 用 header 参数表达（不套用分组 scheme）。无 body、无 query。"
							+ "**过滤器先拦截**：路径白名单（POST /pos/auth/logout 在内）、黑名单、签名与 exp、"
							+ "token_kind/iss、**会话仍有效**（账号存在且 status=enabled，"
							+ "且 claims 的 status/distributor_id/role 与库一致）；"
							+ "任一不过 → **过滤器自写 401 {data:{message,status_code:401}}（无 code 字段）**。"
							+ "进入方法后再查 POS_JWT_USER_DATA 属性与 Bearer 前缀，缺失 → "
							+ "**401 {data:{message:登录验证错误,code:401001,status_code:401}}**。"
							+ "**成功为标准 ApiResult，data 恒 1 键 status=true（布尔）**。"
							+ "**副作用**：当前 token 加入 POS JWT 黑名单（TTL 至 exp），此后同 token 一律 401。",
			operationId = "pos.auth.logout",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization",
						required = true,
						description = "POS JWT：`Bearer {token}`（前缀大小写不敏感；token 为登录返回的 POS 专用 JWT）",
						example = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJ0b2tlbl9raW5kIjoicG9zIn0.signature",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult，data.status 恒布尔 true。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosLogoutSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401，**两种信封**：过滤器拦截 → {data:{message,status_code}}（**无 code**）；"
								+ "方法内属性/Bearer 缺失 → {data:{message,code:401001,status_code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									CompanysPosFilter401EnvelopeDoc.class,
									CompanysPosUnauthorized401EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "filter-denied",
											summary = "过滤器拦截（黑名单/过期/会话失效；无 code）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-token",
											summary = "方法内校验失败（含 code 401001）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/logout", name = "POS账号登出")
	public ResponseEntity<ApiResult<Map<String, Object>>> logout(
			@Parameter(hidden = true) HttpServletRequest request) {
		if (request.getAttribute(PosJwtRequestAttributes.POS_JWT_USER_DATA) == null) {
			throw new UnauthorizedException(PosAuthMessages.loginInvalid(messageSource));
		}
		String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (auth == null || !auth.regionMatches(true, 0, "Bearer ", 0, 7)) {
			throw new UnauthorizedException(PosAuthMessages.loginInvalid(messageSource));
		}
		String token = auth.substring(7).trim();
		posJwtIssuerPort.invalidate(token);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "POS账号角色及权限",
			description =
					"鉴权面：**POS JWT（Authorization: Bearer {token}）**，由 PosJwtAuthenticationFilter 校验"
							+ "（GET /pos/auth/me 在路径白名单内，含黑名单/exp/会话有效性检查）；"
							+ "`api.pos` 包**不属于 admin/front/openapi 分组**，仅出现在默认规格 `/v3/api-docs`。"
							+ "无 body、无 query。账号 ID 取 claims.pos_store_account_id，缺失回落 claims.id；"
							+ "**≤0 / 账号不存在 / status≠enabled → 真实 401「登录验证错误」**。"
							+ "**成功为标准 ApiResult，data 恒 14 键**：**含 mobile 与 email**（与登录不同，null → 空串）；"
							+ "role_name：store_manager→店长、supervisor→主管、clerk→店员、其它原样返回角色码；"
							+ "**门店仅在 company_id 非空且 distributor_id>0 时查询，查不到 → shop_code/shop_name 空串**"
							+ "（不校验 is_valid）；status 恒 enabled。"
							+ "**permissions 恒 8 个布尔键**：store_manager 全 true、supervisor 除 store_setting 外全 true、"
							+ "clerk 仅 cashier/shift_handover/member_query 为 true、其它角色全 false；"
							+ "**doc_policy 恒 2 键**：view 恒 store_all，operate 为 clerk→own_only 否则 store_all。"
							+ "副作用：无（只读账号表与门店表）。",
			operationId = "pos.auth.me",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization",
						required = true,
						description = "POS JWT：`Bearer {token}`（登录返回的 POS 专用 JWT）",
						example = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJ0b2tlbl9raW5kIjoicG9zIn0.signature",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult，data 恒 14 键（含 permissions 8 键与 doc_policy 2 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosMeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "clerk",
											summary = "店员（3 项权限为 true，operate=own_only）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":12,\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"mobile\":\"13800000000\",\"email\":\"clerk@example.com\","
															+ "\"role\":\"clerk\",\"role_name\":\"店员\",\"company_id\":38,"
															+ "\"distributor_id\":1024,\"shop_code\":\"S001\","
															+ "\"shop_name\":\"南京西路店\",\"status\":\"enabled\","
															+ "\"permissions\":{\"cashier\":true,\"refund\":false,"
															+ "\"day_close\":false,\"shift_handover\":true,"
															+ "\"member_query\":true,\"stock_check\":false,"
															+ "\"report\":false,\"store_setting\":false},"
															+ "\"doc_policy\":{\"view\":\"store_all\",\"operate\":\"own_only\"}}}"),
									@ExampleObject(
											name = "store-manager",
											summary = "店长（全权限；门店查不到时 shop_* 为空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":3,\"employee_no\":\"M01\",\"role\":\"store_manager\","
															+ "\"role_name\":\"店长\",\"shop_code\":\"\",\"shop_name\":\"\","
															+ "\"status\":\"enabled\","
															+ "\"permissions\":{\"cashier\":true,\"refund\":true,"
															+ "\"day_close\":true,\"shift_handover\":true,"
															+ "\"member_query\":true,\"stock_check\":true,"
															+ "\"report\":true,\"store_setting\":true},"
															+ "\"doc_policy\":{\"view\":\"store_all\",\"operate\":\"store_all\"}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401，**两种信封**：过滤器拦截 → {data:{message,status_code}}（**无 code**）；"
								+ "方法/服务内账号校验失败 → {data:{message:登录验证错误,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									CompanysPosFilter401EnvelopeDoc.class,
									CompanysPosUnauthorized401EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "filter-denied",
											summary = "过滤器拦截（无 code）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "account-invalid",
											summary = "账号不存在或已禁用（含 code 401001）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPosServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/me", name = "POS账号角色及权限")
	@SuppressWarnings("unchecked")
	public ResponseEntity<ApiResult<Map<String, Object>>> me(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(PosJwtRequestAttributes.POS_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException(PosAuthMessages.loginInvalid(messageSource));
		}
		return ResponseEntity.ok(ApiResult.ok(posMeService.me((Map<String, Object>) raw)));
	}

	private static String str(Object v) {
		return v == null ? "" : v.toString();
	}
}
