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

package cn.shopex.ecshopx.shuyun.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.shuyun.service.openplatform.OpenPlatformConfigService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigPutBodyDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigPutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigPutBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunOpenPlatformConfigPutActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-数云开放网关", description = "数云开放平台配置获取/保存（shuyun open-platform）")
@RestController("shuyunOpenPlatformConfigAdminV1")
@RequestMapping("/api/v1")
public class ShuyunOpenPlatformConfigController {

	/** 与 OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA 同值；避免 shuyun→espier 循环依赖。 */
	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final OpenPlatformConfigService openPlatformConfigService;

	public ShuyunOpenPlatformConfigController(OpenPlatformConfigService openPlatformConfigService) {
		this.openPlatformConfigService = openPlatformConfigService;
	}

	@Operation(
			summary = "数云开放网关配置-获取",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → UnauthorizedException（未登录）→ **unauthorized=true → 真实 401 包装 code=401001**）。"
					+ "无业务入参；只读，无写副作用。data 恒 7 键（company_id/plat_code/app_id/app_secret_masked/access_token/is_"
					+ "enabled/is_over_due）；无配置记录 → 默认视图（plat_code=OFFLINE、字符串空串、is_enabled=false）。**app_secret"
					+ "_masked 与 access_token 均为掩码（ECX-10945 不返回原文）**：空白 → 空串；≤4 位 → ****；否则 ****+末 4 位。is_over"
					+ "_due 为字符串 \"0\"/\"1\"（无记录空串）。成功为标准 ApiResult {code:200,msg:success,data}。@Activated(shuy"
					+ "un.open_platform.config.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400"
					+ "002/42014）。",
			operationId = "shuyun.open_platform.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 7 键（含无记录默认视图）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShuyunOpenPlatformConfigGetSuccessEnvelopeDoc.class,
													ShuyunOpenPlatformConfigGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（密钥/令牌掩码）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"plat_code\":\"OFFLINE\","
													+ "\"app_id\":\"sy-app-001\",\"app_secret_masked\":\"****9f3a\",\"access_token\":\"****b7c2"
													+ "\",\"is_enabled\":true,\"is_over_due\":\"0\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置记录（默认视图）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"plat_code\":\"OFFLINE\","
											+ "\"app_id\":\"\",\"app_secret_masked\":\"\",\"access_token\":\"\",\"is_enabled\":false,\""
											+ "is_over_due\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shuyun.open_platform.config.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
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
													ShuyunAuthFailDingoEnvelopeDoc.class,
													ShuyunAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = ShuyunForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shuyun.open_platform.config.get")
	@GetMapping(value = "/shuyun/open-platform/config", name = "数云开放网关配置-获取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = companyId(request);
		Map<String, Object> data = openPlatformConfigService.getAdminView(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "数云开放网关配置-保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**）。**@FlexibleBody(required=fal"
					+ "se) Map，仅读取 app_id/app_secret/access_token/enabled/is_enabled**（其余键忽略；仅 body 通道，无 query "
					+ "回填）。**补丁分类门控**：凭据引导（app_id/app_secret 子集）可新建记录；仅 access_token 补丁须库中凭据齐全；仅启用开关/其他组合/空 bod"
					+ "y 须已有记录（各 422 文案见 BizFailData）。access_token 键存在且空白 → **清空 token**；非空白 → 更新并置 is_over_due"
					+ "=0。enabled 优先于 is_enabled（真值 true/非零/1/true/yes/on）；**置真须有效 token**（缺失/过期各 422）。plat_cod"
					+ "e 恒置 OFFLINE；auth_value 空时回填配置项。成功为标准 ApiResult {code:200,msg:success,data:{ok:true}}。副作"
					+ "用：INSERT/UPDATE company_shuyun_open_platform_config（updated=now）。PUT 触发 @ShopLog。@Activa"
					+ "ted(shuyun.open_platform.config.put) 失败 → HTTP 200 + data.status_code=500 + data.code（40"
					+ "0500/400002/42014）。",
			operationId = "shuyun.open_platform.config.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunOpenPlatformConfigPutBodyDoc.class),
											examples =
													@ExampleObject(
															name = "put-body",
															summary = "凭据引导（首次保存 app_id/app_secret，可新建记录）",
													value =
													"{\"app_id\":\"sy-app-001\",\"app_secret\":\"secret-abcdef123456\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={ok:true}。"
								+ "业务失败：data.status_code=422（文案清单见 ShuyunOpenPlatformConfigPutBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShuyunOpenPlatformConfigPutSuccessEnvelopeDoc.class,
													ShuyunOpenPlatformConfigPutBizFailEnvelopeDoc.class,
													ShuyunOpenPlatformConfigPutActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ok\":true}}"),
									@ExampleObject(
											name = "fail-norecord",
											summary = "无记录且非凭据引导（嵌入 422）",
											value = "{\"data\":{\"message\":\"无配置记录，请先保存应用凭据。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-token",
											summary = "无有效 token 即开启（嵌入 422）",
											value = "{\"data\":{\"message\":\"须先获取有效 access_token 后再开启数云同步。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shuyun.open_platform.config.put】\",\"status_code\":500,"
													+ "\"code\":400500}}")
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
													ShuyunAuthFailDingoEnvelopeDoc.class,
													ShuyunAuthFailWrappedEnvelopeDoc.class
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
								schema = @Schema(implementation = ShuyunForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shuyun.open_platform.config.put")
	@PutMapping(value = "/shuyun/open-platform/config", name = "数云开放网关配置-保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> putConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = companyId(request);
		Map<String, Object> input = body == null ? Map.of() : body;
		openPlatformConfigService.saveFromAdmin(companyId, input);
		Map<String, Object> ok = new LinkedHashMap<>();
		ok.put("ok", true);
		return ResponseEntity.ok(ApiResult.ok(ok));
	}

	private static long companyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> map)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = map.get("company_id");
		if (cid instanceof Number n) {
			return n.longValue();
		}
		if (cid != null) {
			try {
				return Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ignored) {
				// fall through
			}
		}
		throw new UnauthorizedException("未登录");
	}
}
