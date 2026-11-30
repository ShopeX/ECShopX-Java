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
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigListService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigUpdateService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigRoutesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigRoutesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxExternalConfigUpdateSuccessEnvelopeDoc;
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
@Tag(name = "管理端-外部小程序配置", description = "外部小程序配置（wx_external_config）与路径（wx_external_routes）增删改查")
@RestController("companysAdminV1WxExternalConfig")
@RequestMapping("/api/v1")
public class WxExternalConfigController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final WxExternalConfigCreateService wxExternalConfigCreateService;
	private final WxExternalConfigUpdateService wxExternalConfigUpdateService;
	private final WxExternalConfigListService wxExternalConfigListService;
	private final WxExternalConfigRoutesListService wxExternalConfigRoutesListService;
	private final WxExternalConfigDeleteService wxExternalConfigDeleteService;

	public WxExternalConfigController(
			WxExternalConfigCreateService wxExternalConfigCreateService,
			WxExternalConfigUpdateService wxExternalConfigUpdateService,
			WxExternalConfigListService wxExternalConfigListService,
			WxExternalConfigRoutesListService wxExternalConfigRoutesListService,
			WxExternalConfigDeleteService wxExternalConfigDeleteService) {
		this.wxExternalConfigCreateService = wxExternalConfigCreateService;
		this.wxExternalConfigUpdateService = wxExternalConfigUpdateService;
		this.wxExternalConfigListService = wxExternalConfigListService;
		this.wxExternalConfigRoutesListService = wxExternalConfigRoutesListService;
		this.wxExternalConfigDeleteService = wxExternalConfigDeleteService;
	}

	@Operation(
			summary = "获取外部小程序配置列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读，无副作用。"
							+ "按 company_id 过滤；app_name trim 非空时模糊匹配（\\ % _ 转义）；created_at 倒序。"
							+ "page/page_size 缺省 1/20，<1 归 1/20；非数值 → 真实 HTTP 400"
							+ "「参数类型错误: page/page_size」。data 恒 2 键 total_count + list"
							+ "（total_count=0 → list=[]）；行恒 7 键，**时间为 yyyy-MM-dd HH:mm:ss 字符串**"
							+ "（与创建/更新的 Carbon 嵌套不同），id/company_id 为字符串。无 422 业务分支。"
							+ "@Activated(wxexternalconfig.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalconfig.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count + list"
								+ "（行恒 7 键）。@Activated 失败也走 HTTP 200：data.status_code=500 + data.code"
								+ "（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalConfigListSuccessEnvelopeDoc.class,
													CompanysWxExternalConfigListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 7 键，时间字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"wx_external_config_id\":\"1\",\"company_id\":\"100\","
															+ "\"app_id\":\"wx1234567890abcdef\",\"app_name\":\"示例小程序\","
															+ "\"app_desc\":\"外部小程序描述\","
															+ "\"created_at\":\"2026-01-01 12:00:00\","
															+ "\"updated_at\":\"2026-01-01 12:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalconfig.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：page/page_size 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: 参数名\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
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
	@Activated(routeAlias = "wxexternalconfig.list")
	@GetMapping(value = "/wxexternalconfig/list", name = "获取外部小程序配置列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxExternalConfigList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（可选；缺省 1，<1 归 1；非数值 → 真实 400 参数类型错误: page）",
					example = "1",
					schema = @Schema(type = "integer", defaultValue = "1"))
			@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(
					description = "每页条数（可选；缺省 20，<1 归 20；非数值 → 真实 400 参数类型错误: page_size）",
					example = "20",
					schema = @Schema(type = "integer", defaultValue = "20"))
			@RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(
					description = "小程序名称模糊过滤（可选；trim 非空时 like 匹配，\\ % _ 转义）",
					example = "示例",
					schema = @Schema(type = "string"))
			@RequestParam(name = "app_name", required = false) String appName) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				wxExternalConfigListService.getWxExternalConfigList(companyId, appName, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建外部小程序配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**"
							+ "（控制器未合并 query）；仅读 app_id/app_name/app_desc 三键，其余键忽略。"
							+ "app_id/app_name 必填（null/空白 → 422 请填写app_id / 请填小程序名称）；"
							+ "app_desc 缺失/null 归空串。**app_id 全局唯一（跨公司查重）**，已存在 → 422 app_id已存在。"
							+ "副作用：wx_external_config 行插入（created_at/updated_at 服务端当前时间）；DB 异常 → 500。"
							+ "成功 data 恒 7 键（id/company_id 为字符串；时间为 Carbon 风格嵌套对象"
							+ " date/timezone_type=3/timezone=PRC）。"
							+ "@Activated(wxexternalconfig.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalconfig.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxExternalConfigCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "完整创建",
														value =
																"{\"app_id\":\"wx1234567890abcdef\",\"app_name\":\"示例小程序\","
																		+ "\"app_desc\":\"外部小程序描述\"}"),
												@ExampleObject(
														name = "minimal",
														summary = "仅必填（app_desc 归空串）",
														value = "{\"app_id\":\"wx1234567890abcdef\",\"app_name\":\"示例小程序\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 7 键新建回显。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请填写app_id / 请填小程序名称 / app_id已存在）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalConfigCreateSuccessEnvelopeDoc.class,
													CompanysWxExternalConfigCreateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（恒 7 键，Carbon 风格时间）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_external_config_id\":\"1\",\"company_id\":\"100\","
															+ "\"app_id\":\"wx1234567890abcdef\",\"app_name\":\"示例小程序\","
															+ "\"app_desc\":\"外部小程序描述\","
															+ "\"created_at\":{\"date\":\"2026-01-01 12:00:00.000000\","
															+ "\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-01 12:00:00.000000\","
															+ "\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "fail-app-id",
											summary = "app_id 缺失/空白（422）",
											value = "{\"data\":{\"message\":\"请填写app_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "app_id 全局已存在（422）",
											value = "{\"data\":{\"message\":\"app_id已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalconfig.create】\","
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
	@Activated(routeAlias = "wxexternalconfig.create")
	@PostMapping(value = "/wxexternalconfig/create", name = "创建外部小程序配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> createWxExternalConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = wxExternalConfigCreateService.create(body == null ? Map.of() : body, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	@Operation(
			summary = "更新外部小程序配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 app_name/app_id/app_desc 三键，其余键忽略。路径 id trim 空白 → 422 请填写配置ID"
							+ "（String 路径，非数值由 DB 比较决定，通常 422 未查询到更新数据）。"
							+ "app_name 必填（null/空白 → 422 请填写小程序名称）；app_id 携带且 trim 非空才更新"
							+ "（**全局唯一排除自身查重（跨公司）**，已存在 → 422 app_id已存在）；"
							+ "app_desc 携带且非 null 才更新；缺失键保留原值。"
							+ "配置行按 company_id + id 查无/更新 0 行/重查空 → 422 未查询到更新数据。"
							+ "副作用：wx_external_config 行 app_name/updated_at（条件 app_id/app_desc）更新。"
							+ "成功 data 恒 7 键回显（Carbon 风格时间）。"
							+ "@Activated(wxexternalconfig.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalconfig.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxExternalConfigUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "更新名称/APPID/描述",
														value =
																"{\"app_name\":\"示例小程序\",\"app_id\":\"wx1234567890abcdef\","
																		+ "\"app_desc\":\"外部小程序描述\"}"),
												@ExampleObject(
														name = "name-only",
														summary = "仅改名称（app_id/app_desc 保留原值）",
														value = "{\"app_name\":\"新名称\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 7 键更新回显。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请填写配置ID / 请填写小程序名称 / 未查询到更新数据 / app_id已存在）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalConfigUpdateSuccessEnvelopeDoc.class,
													CompanysWxExternalConfigUpdateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（恒 7 键，Carbon 风格时间）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_external_config_id\":\"1\",\"company_id\":\"100\","
															+ "\"app_id\":\"wx1234567890abcdef\",\"app_name\":\"示例小程序\","
															+ "\"app_desc\":\"外部小程序描述\","
															+ "\"created_at\":{\"date\":\"2026-01-01 12:00:00.000000\","
															+ "\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-02 12:00:00.000000\","
															+ "\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "配置查无/更新 0 行（422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "app_id 全局已存在（排除自身，422）",
											value = "{\"data\":{\"message\":\"app_id已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalconfig.update】\","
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
	@Activated(routeAlias = "wxexternalconfig.update")
	@PutMapping(value = "/wxexternalconfig/update/{wx_external_config_id}", name = "更新外部小程序配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateWxExternalConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"外部小程序配置 id（String；trim 空白 → 422 请填写配置ID；"
									+ "按 company_id + id 查无 → 422 未查询到更新数据）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("wx_external_config_id") String wxExternalConfigIdRaw,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				wxExternalConfigUpdateService.updateWxExternalConfig(
						companyId, wxExternalConfigIdRaw, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除外部小程序配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。"
							+ "路径 wx_external_config_id 为 String，服务内校验：trim 空白/非整数/≤0 →"
							+ " HTTP 200 + data.status_code=422「配置不存在」（无真实 400 类型不匹配形态）。"
							+ "副作用（@Transactional）：按 company_id + id 删除 wx_external_config 行，"
							+ "并级联删除 wx_external_routes 同配置路径行；**无存在性检查**，id 不存在删除 0 行仍"
							+ " status=true；跨公司 id 不匹配亦静默成功。DB 异常 → 500。"
							+ "@Activated(wxexternalconfig.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalconfig.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（配置不存在）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalConfigDeleteSuccessEnvelopeDoc.class,
													CompanysWxExternalConfigDeleteActivatedFailEnvelopeDoc.class,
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
											value = "{\"data\":{\"message\":\"配置不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalconfig.delete】\","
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
	@Activated(routeAlias = "wxexternalconfig.delete")
	@DeleteMapping(value = "/wxexternalconfig/{wx_external_config_id}", name = "删除外部小程序配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteWxExternalConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"外部小程序配置 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 配置不存在）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("wx_external_config_id") String wxExternalConfigIdRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		wxExternalConfigDeleteService.deleteWxExternalConfig(companyId, wxExternalConfigIdRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取外部小程序配置路径列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读，无副作用。"
							+ "config RIGHT JOIN routes，按 config.company_id 过滤；app_id 非空白时**精确匹配**；"
							+ "route_info 非空白时 LIKE 模糊（\\ % _ 转义）；wx_external_routes_id 升序。"
							+ "page 缺省 1，<1 归 1；page_size 缺省 20，**≤0 → 不分页返回全部行**；"
							+ "page/page_size 非数值 → 真实 HTTP 400 参数类型错误。"
							+ "data 恒 2 键 total_count + list（total_count=0 → list=[]）；"
							+ "行恒 8 键（配置 4 键 + 路径 4 键，全部字符串化，null 保留，**无时间字段**）。无 422 业务分支。"
							+ "@Activated(wxexternalconfigroutes.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "wxexternalconfigroutes.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count + list"
								+ "（行恒 8 键）。@Activated 失败也走 HTTP 200：data.status_code=500 + data.code"
								+ "（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxExternalConfigRoutesListSuccessEnvelopeDoc.class,
													CompanysWxExternalConfigRoutesListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 8 键，无时间字段）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"wx_external_config_id\":\"1\",\"app_id\":\"wx1234567890abcdef\","
															+ "\"app_name\":\"示例小程序\",\"app_desc\":\"外部小程序描述\","
															+ "\"wx_external_routes_id\":\"10\",\"route_name\":\"首页\","
															+ "\"route_info\":\"pages/index/index\",\"route_desc\":\"小程序首页\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxexternalconfigroutes.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：page/page_size 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: 参数名\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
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
	@Activated(routeAlias = "wxexternalconfigroutes.list")
	@GetMapping(value = "/wxexternalconfigroutes/list", name = "获取外部小程序配置路径列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfigRoutesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（可选；缺省 1，<1 归 1；非数值 → 真实 400 参数类型错误: page）",
					example = "1",
					schema = @Schema(type = "integer", defaultValue = "1"))
			@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(
					description =
							"每页条数（可选；缺省 20；**≤0 → 不分页返回全部行**；非数值 → 真实 400 参数类型错误: page_size）",
					example = "20",
					schema = @Schema(type = "integer", defaultValue = "20"))
			@RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(
					description = "小程序 APPID 过滤（可选；非空白时精确匹配 config.app_id）",
					example = "wx1234567890abcdef",
					schema = @Schema(type = "string"))
			@RequestParam(name = "app_id", required = false) String appId,
			@Parameter(
					description = "页面路径模糊过滤（可选；非空白时 LIKE 匹配 routes.route_info，\\ % _ 转义）",
					example = "pages/index",
					schema = @Schema(type = "string"))
			@RequestParam(name = "route_info", required = false) String routeInfo) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String appIdFilter = StringUtils.hasText(appId) ? appId : null;
		String routeInfoFilter = StringUtils.hasText(routeInfo) ? routeInfo : null;
		Map<String, Object> data = wxExternalConfigRoutesListService.getConfigRoutesList(
				companyId, appIdFilter, routeInfoFilter, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
