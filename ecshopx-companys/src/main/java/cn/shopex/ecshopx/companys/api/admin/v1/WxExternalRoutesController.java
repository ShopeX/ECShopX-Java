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
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesDeleteService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesUpdateActivatedFailEnvelopeDoc;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-外部小程序路径", description = "外部小程序路径（wx_external_routes）删除（列表/创建/更新为占位空响应）")
@RestController("companysAdminV1WxExternalRoutes")
@RequestMapping("/api/v1/wxexternalroutes")
public class WxExternalRoutesController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final WxExternalRoutesDeleteService wxExternalRoutesDeleteService;

	public WxExternalRoutesController(WxExternalRoutesDeleteService wxExternalRoutesDeleteService) {
		this.wxExternalRoutesDeleteService = wxExternalRoutesDeleteService;
	}

	@Operation(
			summary = "获取外部小程序路径列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**占位实现**：方法无入参、无服务调用，成功恒 HTTP 200 **空响应体**"
							+ "（ResponseEntity.ok().build()），不返回任何数据。无 422 业务分支。"
							+ "真实路径列表见 GET /api/v1/wxexternalconfigroutes/list。"
							+ "@Activated(wxexternalroutes.list) 失败 → HTTP 200 + data.status_code=500 + data.code"
							+ "（200 唯一有体形态）。",
			operationId = "wxexternalroutes.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**空响应体**（占位实现，无数据返回）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code"
								+ "（400500/400002/42014）——以下 schema 仅描述该失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysWxExternalRoutesListActivatedFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												summary = "@Activated 菜单权限失败（成功时为空体）",
												value =
														"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.list】\","
																+ "\"status_code\":500,\"code\":400500}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-bad-credentials",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "wxexternalroutes.list")
	@GetMapping(value = "/list", name = "获取外部小程序路径列表")
	public ResponseEntity<Void> getwxexternalroutesList() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "创建外部小程序路径",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**占位实现**：方法无入参、无服务调用，成功恒 HTTP 200 **空响应体**"
							+ "（ResponseEntity.ok().build()），不创建任何数据。无 422 业务分支。"
							+ "@Activated(wxexternalroutes.create) 失败 → HTTP 200 + data.status_code=500 + data.code"
							+ "（200 唯一有体形态）。",
			operationId = "wxexternalroutes.create")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**空响应体**（占位实现，无数据创建）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code"
								+ "（400500/400002/42014）——以下 schema 仅描述该失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysWxExternalRoutesCreateActivatedFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												summary = "@Activated 菜单权限失败（成功时为空体）",
												value =
														"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.create】\","
																+ "\"status_code\":500,\"code\":400500}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-bad-credentials",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "wxexternalroutes.create")
	@PostMapping(value = "/create", name = "创建外部小程序路径")
	public ResponseEntity<Void> createwxexternalroutes() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "更新外部小程序路径",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**占位实现**：路径参数 wx_external_config_id 声明但**未使用**，无服务调用，"
							+ "成功恒 HTTP 200 **空响应体**（ResponseEntity.ok().build()），不更新任何数据。"
							+ "无 422 业务分支。"
							+ "@Activated(wxexternalroutes.update) 失败 → HTTP 200 + data.status_code=500 + data.code"
							+ "（200 唯一有体形态）。",
			operationId = "wxexternalroutes.update")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**空响应体**（占位实现，无数据更新）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code"
								+ "（400500/400002/42014）——以下 schema 仅描述该失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysWxExternalRoutesUpdateActivatedFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												summary = "@Activated 菜单权限失败（成功时为空体）",
												value =
														"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.update】\","
																+ "\"status_code\":500,\"code\":400500}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-bad-credentials",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "wxexternalroutes.update")
	@PutMapping(value = "/update/{wx_external_config_id}", name = "更新外部小程序路径")
	public ResponseEntity<Void> updatewxexternalroutes(
			@Parameter(
					description = "路径 id（占位实现声明但未使用；任意字符串均返回空体 200）",
					required = true,
					example = "10",
					schema = @Schema(type = "string"))
			@PathVariable("wx_external_config_id") String id) {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "删除外部小程序路径",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。"
							+ "路径变量名为 wx_external_config_id，但服务实际按 **wx_external_routes_id**（路径表主键）"
							+ "删除（代码事实）：trim 空白/非整数/≤0 → HTTP 200 + data.status_code=422「路径不存在」"
							+ "（String 路径，无真实 400 类型不匹配形态）。"
							+ "副作用：按 company_id + wx_external_routes_id 删除 wx_external_routes 行；"
							+ "**无存在性检查**，id 不存在/跨公司删除 0 行仍 status=true。DB 异常 → 500。"
							+ "@Activated(wxexternalroutes.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalroutes.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（路径不存在）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalRoutesDeleteSuccessEnvelopeDoc.class,
													CompanysWxExternalRoutesDeleteActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-exist",
											summary = "路径 id 空白/非整数/≤0（422）",
											value = "{\"data\":{\"message\":\"路径不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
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
											summary = "控制器 company_id 非法（code=401001）",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxexternalroutes.delete")
	@DeleteMapping(value = "/{wx_external_config_id}", name = "删除外部小程序路径")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteWxExternalRoutes(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"路径 id（变量名 wx_external_config_id，实际按 wx_external_routes_id 删除；"
									+ "String，服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 路径不存在）",
					required = true,
					example = "10",
					schema = @Schema(type = "string"))
			@PathVariable("wx_external_config_id") String wxExternalConfigId) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		wxExternalRoutesDeleteService.deleteWxExternalRoutes(companyId, wxExternalConfigId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}
}
