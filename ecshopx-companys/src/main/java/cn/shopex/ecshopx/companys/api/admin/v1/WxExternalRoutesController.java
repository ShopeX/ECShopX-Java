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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalRoutesUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesUpdateService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-外部小程序路径", description = "外部小程序路径（wx_external_routes）增删改查")
@RestController("companysAdminV1WxExternalRoutes")
@RequestMapping("/api/v1/wxexternalroutes")
public class WxExternalRoutesController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final WxExternalRoutesListService wxExternalRoutesListService;
	private final WxExternalRoutesCreateService wxExternalRoutesCreateService;
	private final WxExternalRoutesUpdateService wxExternalRoutesUpdateService;
	private final WxExternalRoutesDeleteService wxExternalRoutesDeleteService;

	public WxExternalRoutesController(
			WxExternalRoutesListService wxExternalRoutesListService,
			WxExternalRoutesCreateService wxExternalRoutesCreateService,
			WxExternalRoutesUpdateService wxExternalRoutesUpdateService,
			WxExternalRoutesDeleteService wxExternalRoutesDeleteService) {
		this.wxExternalRoutesListService = wxExternalRoutesListService;
		this.wxExternalRoutesCreateService = wxExternalRoutesCreateService;
		this.wxExternalRoutesUpdateService = wxExternalRoutesUpdateService;
		this.wxExternalRoutesDeleteService = wxExternalRoutesDeleteService;
	}

	@Operation(
			summary = "获取外部小程序路径列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。按 company_id + wx_external_config_id 过滤；"
							+ "wx_external_config_id 缺失/空白/非正整数 → HTTP 200 + data.status_code=422「配置ID必填」；"
							+ "route_name trim 非空时按精确等值匹配；created_at 倒序。"
							+ "page/page_size 缺省 1/20，<1 归 1/20；非数值 → 真实 HTTP 400 参数类型错误。"
							+ "成功 data 恒 2 键 total_count + list（行恒 8 键，时间为 yyyy-MM-dd HH:mm:ss 字符串，ID 为字符串）。",
			operationId = "wxexternalroutes.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count + list（行 8 键）。"
								+ "业务失败：data.message + data.status_code=422（配置ID必填）。"
								+ "@Activated 失败：data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalRoutesListSuccessEnvelopeDoc.class,
													CompanysWxExternalRoutesListActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "路径列表（行 8 键，时间字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"wx_external_routes_id\":\"12\",\"company_id\":\"127\","
															+ "\"wx_external_config_id\":\"5\",\"route_name\":\"首页\","
															+ "\"route_info\":\"pages/index/index\",\"route_desc\":\"小程序首页\","
															+ "\"created_at\":\"2026-12-21 10:30:05\","
															+ "\"updated_at\":\"2026-12-21 11:00:00\"}]}}"),
									@ExampleObject(
											name = "fail-missing-config-id",
											summary = "wx_external_config_id 缺失/空白（422）",
											value = "{\"data\":{\"message\":\"配置ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：page/page_size 非数值。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401（过滤器 Dingo 形态或控制器 company_id 非法包装形态）。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403。",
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
				description = "未处理异常，固定文案。",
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
	public ResponseEntity<ApiResult<Map<String, Object>>> getwxexternalroutesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "外部小程序配置 ID（业务必填；缺失/空白/≤0 → 422 配置ID必填）",
					example = "5",
					schema = @Schema(type = "string"))
			@RequestParam(name = "wx_external_config_id", required = false) String wxExternalConfigId,
			@Parameter(
					description = "页码（可选；缺省 1，<1 归 1）",
					example = "1",
					schema = @Schema(type = "integer", defaultValue = "1"))
			@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(
					description = "每页条数（可选；缺省 20，<1 归 20）",
					example = "20",
					schema = @Schema(type = "integer", defaultValue = "20"))
			@RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(
					description = "页面名称精确过滤（可选；trim 非空时按 = 精确匹配）",
					example = "首页",
					schema = @Schema(type = "string"))
			@RequestParam(name = "route_name", required = false) String routeName) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				wxExternalRoutesListService.getWxExternalRoutesList(
						companyId, wxExternalConfigId, routeName, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建外部小程序路径",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT。"
							+ "必填：wx_external_config_id / route_name / route_info；"
							+ "校验同 company_id 下外部小程序配置存在及同配置下 route_info 唯一。"
							+ "成功 data 恒 8 键（Carbon 风格时间对象）。",
			operationId = "wxexternalroutes.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxExternalRoutesCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "full",
															value =
																	"{\"wx_external_config_id\":5,\"route_name\":\"首页\","
																			+ "\"route_info\":\"pages/index/index\",\"route_desc\":\"小程序首页\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 8 键新建回显。"
								+ "业务失败：data.message + data.status_code=422；"
								+ "@Activated 失败：data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalRoutesCreateSuccessEnvelopeDoc.class,
													CompanysWxExternalRoutesCreateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_external_routes_id\":\"12\",\"company_id\":\"127\","
															+ "\"wx_external_config_id\":\"5\",\"route_name\":\"首页\","
															+ "\"route_info\":\"pages/index/index\",\"route_desc\":\"小程序首页\","
															+ "\"created_at\":{\"date\":\"2026-12-21 10:30:05.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-12-21 10:30:05.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "fail-duplicate",
											value = "{\"data\":{\"message\":\"路径已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常，固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class)))
	})
	@Activated(routeAlias = "wxexternalroutes.create")
	@PostMapping(value = "/create", name = "创建外部小程序路径")
	public ResponseEntity<ApiResult<Map<String, Object>>> createwxexternalroutes(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				wxExternalRoutesCreateService.create(body == null ? Map.of() : body, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新外部小程序路径",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT。"
							+ "wx_external_routes_id 优先读取 body，缺失时回退取路径参数 wx_external_config_id；"
							+ "route_name / route_info 必填；排除自身校验同配置下 route_info 唯一；"
							+ "按 company_id + wx_external_routes_id 更新并返回 8 键回显。",
			operationId = "wxexternalroutes.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxExternalRoutesUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "full",
															value =
																	"{\"wx_external_routes_id\":12,\"wx_external_config_id\":5,"
																			+ "\"route_name\":\"首页\",\"route_info\":\"pages/index/index\","
																			+ "\"route_desc\":\"小程序首页\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 8 键更新回显。"
								+ "业务失败：data.message + data.status_code=422；"
								+ "@Activated 失败：data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalRoutesUpdateSuccessEnvelopeDoc.class,
													CompanysWxExternalRoutesUpdateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_external_routes_id\":\"12\",\"company_id\":\"127\","
															+ "\"wx_external_config_id\":\"5\",\"route_name\":\"首页\","
															+ "\"route_info\":\"pages/index/index\",\"route_desc\":\"小程序首页\","
															+ "\"created_at\":{\"date\":\"2026-12-21 10:30:05.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-12-21 11:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "fail-not-found",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalroutes.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常，固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class)))
	})
	@Activated(routeAlias = "wxexternalroutes.update")
	@PutMapping(value = "/update/{wx_external_config_id}", name = "更新外部小程序路径")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatewxexternalroutes(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "路径 id（变量名 wx_external_config_id，作为 body.wx_external_routes_id 缺失时的回退）",
					required = true,
					example = "12",
					schema = @Schema(type = "string"))
			@PathVariable("wx_external_config_id") String id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				wxExternalRoutesUpdateService.updateWxExternalRoutes(
						companyId, id, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(data));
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
