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

package cn.shopex.ecshopx.datacube.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.MonitorsAddService;
import cn.shopex.ecshopx.datacube.service.MonitorsDeleteService;
import cn.shopex.ecshopx.datacube.service.MonitorsDetailService;
import cn.shopex.ecshopx.datacube.service.MonitorsListService;
import cn.shopex.ecshopx.datacube.service.MonitorsRelSourcesService;
import cn.shopex.ecshopx.datacube.service.MonitorsStatsService;
import cn.shopex.ecshopx.datacube.service.MonitorsWxaCode64Service;
import cn.shopex.ecshopx.datacube.web.DatacubeAdminFlexibleInputMerge;
import cn.shopex.ecshopx.datacube.web.TrackFlexibleInputMerge;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsAddBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsAddBodyDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesBodyDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsRelSourcesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsStatsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsStatsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMonitorsWxaCode64SuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@Tag(name = "管理端-数据立方页面监控", description = "页面监控链接与来源关联、统计、小程序码（datacube monitors/sources）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1SourcesMonitors")
@RequestMapping("/api/v1/datacube")
public class SourcesMonitorsController {

	private final CompanysActivationService companysActivationService;
	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;
	private final MonitorsAddService monitorsAddService;
	private final MonitorsDeleteService monitorsDeleteService;
	private final MonitorsDetailService monitorsDetailService;
	private final MonitorsListService monitorsListService;
	private final MonitorsRelSourcesService monitorsRelSourcesService;
	private final MonitorsStatsService monitorsStatsService;
	private final MonitorsWxaCode64Service monitorsWxaCode64Service;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public SourcesMonitorsController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			MonitorsAddService monitorsAddService,
			MonitorsDeleteService monitorsDeleteService,
			MonitorsDetailService monitorsDetailService,
			MonitorsListService monitorsListService,
			MonitorsRelSourcesService monitorsRelSourcesService,
			MonitorsStatsService monitorsStatsService,
			MonitorsWxaCode64Service monitorsWxaCode64Service,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.monitorsAddService = monitorsAddService;
		this.monitorsDeleteService = monitorsDeleteService;
		this.monitorsDetailService = monitorsDetailService;
		this.monitorsListService = monitorsListService;
		this.monitorsRelSourcesService = monitorsRelSourcesService;
		this.monitorsStatsService = monitorsStatsService;
		this.monitorsWxaCode64Service = monitorsWxaCode64Service;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取页面监控列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.list）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 2 键 total_count（Integer）+ list"
							+ "（行恒 11 键，**驼峰命名**：monitorId/companyId/wxappid/nickName/monitorPath/monitorPathParams/"
							+ "created/updated/pageName/regionauthId/regionauth_name；monitorId 倒序）。"
							+ "page/pageSize **业务必填**（String）：空白/非整数/越界 → 200 嵌入 422「获取监控列表出错.」"
							+ "（page ≥1；pageSize 1..50）；有效后 page<1→1、pageSize>100→100、≤0→10。"
							+ "wxappid/regionauth_id/monitorPath（→monitor_path）为可选 eq 过滤（存在即生效）。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(monitors.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.list",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "wxappid",
						description = "小程序 appid（可选；存在即 eq 过滤）",
						schema = @Schema(type = "string")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "regionauth_id",
						description = "区域权限 id（可选；存在即 eq 过滤）",
						schema = @Schema(type = "string")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "monitorPath",
						description = "监控页面路径（可选；存在即 eq 过滤，映射 monitor_path）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 2 键 total_count（Integer）+ list（行恒 11 键，驼峰）。"
								+ "失败也走 HTTP 200：data.status_code=422（获取监控列表出错.：page/pageSize 校验）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsListSuccessEnvelopeDoc.class,
													DatacubeMonitorsListActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行恒 11 键，驼峰命名）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"monitorId\":1,\"companyId\":1,"
															+ "\"wxappid\":\"wx1234567890abcdef\",\"nickName\":\"商城\","
															+ "\"monitorPath\":\"pages/index\",\"monitorPathParams\":\"id=1\","
															+ "\"created\":1700000000,\"updated\":1700086400,\"pageName\":\"首页\","
															+ "\"regionauthId\":\"0\",\"regionauth_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "page/pageSize 校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取监控列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.list")
	@GetMapping(value = "/monitors", name = "获取页面监控列表")
	public ResponseEntity<Map<String, Object>> getSourcesMonitors(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（String，**业务必填**；整数 ≥1；空白/非整数/越界 → 422 获取监控列表出错.）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(
					description = "每页条数（String，**业务必填**；整数 1..50；空白/非整数/越界 → 422 获取监控列表出错.）",
					required = true,
					example = "10",
					schema = @Schema(type = "string"))
			@RequestParam(name = "pageSize", required = false) String pageSizeRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsList(user);

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", companyId);
		var pm = request.getParameterMap();
		if (pm.containsKey("wxappid")) {
			String v = request.getParameter("wxappid");
			filter.put("wxappid", v != null ? v : "");
		}
		if (pm.containsKey("regionauth_id")) {
			String v = request.getParameter("regionauth_id");
			filter.put("regionauth_id", v != null ? v : "");
		}
		if (pm.containsKey("monitorPath")) {
			String v = request.getParameter("monitorPath");
			filter.put("monitor_path", v != null ? v : "");
		}

		Map<String, Object> result = monitorsListService.getMonitorsList(filter, pageRaw, pageSizeRaw);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "获取监控详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（assertMonitorsList）失败 → 403 嵌入。"
							+ "路径 monitor_id：trim 空白/非整数/≤0 → 200 嵌入 422「获取监控页面详情出错.: ...」。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 10 键（下划线）："
							+ "monitor_id/company_id/wxappid/nick_name/monitor_path/page_name/monitor_path_params/created/updated/regionauth_id。"
							+ "行不存在 → 422 monitor_id={id}的跟踪链接不存在；JWT company_id 与行不符 → 422 获取监控页面信息有误，请确认您的监控页面的ID.。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(monitors.detail) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 10 键（下划线）。"
								+ "失败也走 HTTP 200：data.status_code=422（获取监控页面详情出错.: monitor_id 不能为空/须为整数/须大于 0 /"
								+ " monitor_id={id}的跟踪链接不存在 / 获取监控页面信息有误，请确认您的监控页面的ID.）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsDetailSuccessEnvelopeDoc.class,
													DatacubeMonitorsDetailActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（data 恒 10 键）",
											value =
													"{\"data\":{\"monitor_id\":1,\"company_id\":1,\"wxappid\":\"wx1234567890abcdef\","
															+ "\"nick_name\":\"商城\",\"monitor_path\":\"pages/index\",\"page_name\":\"首页\","
															+ "\"monitor_path_params\":\"id=1\",\"created\":1700000000,"
															+ "\"updated\":1700086400,\"regionauth_id\":\"0\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "跟踪链接不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"monitor_id=1的跟踪链接不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"获取监控页面信息有误，请确认您的监控页面的ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.detail")
	@GetMapping(value = "/monitors/{monitor_id}", name = "获取监控详情")
	public ResponseEntity<Map<String, Object>> getMonitorsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "监控 id（String；trim + Long.parseLong，须整数 >0；空白/非整数/≤0 → 422 获取监控页面详情出错.）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("monitor_id") String monitorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long jwtCompanyId = toLong(companyObj);
		if (jwtCompanyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(jwtCompanyId);
		datacubeShopRoutePermissionService.assertMonitorsList(user);

		String msg = "获取监控页面详情出错.";
		if (monitorId == null || !StringUtils.hasText(monitorId.trim())) {
			throw new ResourceException(msg + ": monitor_id 不能为空");
		}
		String trimmed = monitorId.trim();
		long parsed;
		try {
			parsed = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException(msg + ": monitor_id 须为整数");
		}
		if (parsed < 1L) {
			throw new ResourceException(msg + ": monitor_id 须大于 0");
		}

		Map<String, Object> result = monitorsDetailService.getDetailMapByMonitorId(parsed);
		long rowCompanyId = toLong(result.get("company_id"));
		if (jwtCompanyId != rowCompanyId) {
			throw new ResourceException("获取监控页面信息有误，请确认您的监控页面的ID.");
		}

		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "删除监控页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.delete）失败 → 403 嵌入。"
							+ "路径 monitor_id：trim 空白/非整数/≤0 → 200 嵌入 422「删除监控页面出错.: ...」。"
							+ "**成功为 HTTP 204 无响应体**（ResponseEntity.noContent）。"
							+ "副作用：按 id 查行，不存在 → 422 monitor_id={id}的跟踪链接不存在；跨公司 → 422 删除跟踪链接信息有误.；"
							+ "物理删除（deleteById），0 行 → 422 跟踪链接不存在；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支。@Activated(monitors.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "204",
				description = "删除成功，**无响应体**（ResponseEntity.noContent().build()）。"),
		@ApiResponse(
				responseCode = "200",
				description =
						"失败走 HTTP 200（Dingo 信封）：data.status_code=422（删除监控页面出错.: monitor_id 不能为空/须为整数/须大于 0 /"
								+ " 跟踪链接id不能为空. / monitor_id={id}的跟踪链接不存在 / 删除跟踪链接信息有误.）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsDeleteActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-found",
											summary = "跟踪链接不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"monitor_id=1的跟踪链接不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除跟踪链接信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.delete")
	@DeleteMapping(value = "/monitors/{monitor_id}", name = "删除监控页面")
	public ResponseEntity<Void> deleteMonitors(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "监控 id（String；trim + Long.parseLong，须整数 >0；空白/非整数/≤0 → 422 删除监控页面出错.）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("monitor_id") String monitorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsDelete(user);

		String msg = "删除监控页面出错.";
		if (monitorId == null || !StringUtils.hasText(monitorId.trim())) {
			throw new ResourceException(msg + ": monitor_id 不能为空");
		}
		String trimmed = monitorId.trim();
		long parsed;
		try {
			parsed = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException(msg + ": monitor_id 须为整数");
		}
		if (parsed < 1L) {
			throw new ResourceException(msg + ": monitor_id 须大于 0");
		}

		monitorsDeleteService.deleteMonitor(companyId, parsed);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/monitors");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("monitor_id", monitorId)));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(Map.of("monitor_id", monitorId)));
		}
		logCtx.put("operator_name", "删除监控页面");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.noContent().build();
	}

	@Operation(
			summary = "添加监控链接",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.add）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "wxappid/monitor_path 必填（trim 非空，否则 422 添加监控链接出错: 缺少必填字段）；"
							+ "monitor_id **键必须存在**（值不被使用；缺失 → 真实 400 缺少必填字段: monitor_id）；"
							+ "monitor_path_params 可选数组（元素 param_name/value 均必填，否则 422 添加监控链接出错.；合法 → urlencode 拼接）；"
							+ "page_name/regionauth_id 可选。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**（区别于列表 Dingo 信封），data 恒 10 键（下划线）。"
							+ "副作用：公司内 wxappid+monitor_path+params+regionauth 重复 → 422 此链接已经添加过，不能重复添加.；"
							+ "插入 Monitors（created/updated 当前秒，nick_name 取 WechatAuth）；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "@Activated(monitors.add) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DatacubeMonitorsAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add",
															summary = "添加监控链接（wxappid/monitor_path/monitor_id 必填）",
															value =
																	"{\"wxappid\":\"wx1234567890abcdef\",\"monitor_path\":\"pages/index\","
																			+ "\"monitor_id\":1,\"monitor_path_params\":[{\"param_name\":\"id\",\"value\":\"1\"}],"
																			+ "\"page_name\":\"首页\",\"regionauth_id\":\"0\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 10 键（下划线）。"
								+ "失败也走 HTTP 200：data.status_code=422（添加监控链接出错: 缺少必填字段 /"
								+ " 添加监控链接出错. / 此链接已经添加过，不能重复添加.）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsAddSuccessEnvelopeDoc.class,
													DatacubeMonitorsAddActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（标准 ApiResult，data 恒 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"monitor_id\":1,\"company_id\":1,"
															+ "\"wxappid\":\"wx1234567890abcdef\",\"nick_name\":\"商城\","
															+ "\"monitor_path\":\"pages/index\",\"monitor_path_params\":\"id=1\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"page_name\":\"首页\",\"regionauth_id\":\"0\"}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "链接重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"此链接已经添加过，不能重复添加.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "缺少 wxappid/monitor_path（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"添加监控链接出错: 缺少必填字段 wxappid, monitor_path\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（平铺 ApiResult，NON_NULL data 省略，badRequest 缺省 NONE）："
								+ "monitor_id 键缺失 → BadRequestException → {code:400,msg:缺少必填字段: monitor_id}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation = DatacubeMonitorsAddBadRequestEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "monitor-id-missing",
												value = "{\"code\":400,\"msg\":\"缺少必填字段: monitor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.add")
	@PostMapping(value = "/monitors", name = "添加监控链接")
	public ResponseEntity<ApiResult<Map<String, Object>>> addMonitors(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsAdd(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.merge(request, body);

		Map<String, List<String>> requiredFieldErrors = new LinkedHashMap<>();
		Object wxObj = merged.get("wxappid");
		String wxappid = wxObj != null ? String.valueOf(wxObj).trim() : "";
		if (!StringUtils.hasText(wxappid)) {
			requiredFieldErrors.put("wxappid", List.of("The wxappid field is required."));
		}

		Object pathObj = merged.get("monitor_path");
		String monitorPath = pathObj != null ? String.valueOf(pathObj).trim() : "";
		if (!StringUtils.hasText(monitorPath)) {
			requiredFieldErrors.put("monitor_path", List.of("The monitor path field is required."));
		}

		if (!requiredFieldErrors.isEmpty()) {
			throw new ResourceException(
					"添加监控链接出错: 缺少必填字段 " + String.join(", ", requiredFieldErrors.keySet()));
		}

		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		String encodedParams = "";
		if (merged.containsKey("monitor_path_params")) {
			Object mpp = merged.get("monitor_path_params");
			if (mpp != null) {
				if (!(mpp instanceof List<?> list)) {
					fieldErrors.put(
							"monitor_path_params", List.of("The monitor path params must be an array."));
				} else {
					LinkedHashMap<String, String> urlParams = new LinkedHashMap<>();
					for (int i = 0; i < list.size(); i++) {
						Object el = list.get(i);
						String pnKey = "monitor_path_params." + i + ".param_name";
						String pnRequiredMsg = "The monitor_path_params." + i + ".param_name field is required.";
						if (!(el instanceof Map<?, ?> itemMap)) {
							fieldErrors.put(pnKey, List.of(pnRequiredMsg));
							continue;
						}
						Object pnRaw = itemMap.get("param_name");
						String paramName = pnRaw != null ? String.valueOf(pnRaw).trim() : "";
						if (!StringUtils.hasText(paramName)) {
							fieldErrors.put(pnKey, List.of(pnRequiredMsg));
							continue;
						}
						if (!itemMap.containsKey("value") || itemMap.get("value") == null) {
							fieldErrors.put(
									"monitor_path_params." + i + ".value",
									List.of(
											"The monitor_path_params."
													+ i
													+ ".value field is required when monitor_path_params."
													+ i
													+ ".param_name is present."));
							continue;
						}
						Object valObj = itemMap.get("value");
						String valStr = String.valueOf(valObj);
						if (!StringUtils.hasText(valStr.trim())) {
							fieldErrors.put(
									"monitor_path_params." + i + ".value",
									List.of(
											"The monitor_path_params."
													+ i
													+ ".value field is required when monitor_path_params."
													+ i
													+ ".param_name is present."));
							continue;
						}
						urlParams.put(paramName, valStr);
					}
					if (fieldErrors.isEmpty() && !list.isEmpty()) {
						encodedParams = httpBuildQuery(urlParams);
					}
				}
			}
		}

		if (!fieldErrors.isEmpty()) {
			throw new ResourceException("添加监控链接出错.");
		}

		if (!inputHasMonitorIdKey(request, merged, body)) {
			throw new BadRequestException("缺少必填字段: monitor_id");
		}

		Object pageNameObj = merged.get("page_name");
		String pageName = pageNameObj != null ? String.valueOf(pageNameObj) : "";

		Object regionObj = merged.get("regionauth_id");
		String regionauthId = regionObj != null ? String.valueOf(regionObj) : "";

		Map<String, Object> dataRow =
				monitorsAddService.addMonitor(companyId, wxappid, monitorPath, encodedParams, pageName, regionauthId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/monitors");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加监控链接");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(dataRow));
	}

	private static String httpBuildQuery(LinkedHashMap<String, String> ordered) {
		List<String> parts = new ArrayList<>(ordered.size());
		for (Map.Entry<String, String> e : ordered.entrySet()) {
			String k = e.getKey();
			String v = e.getValue() != null ? e.getValue() : "";
			parts.add(
					URLEncoder.encode(k, StandardCharsets.UTF_8)
							+ "="
							+ URLEncoder.encode(v, StandardCharsets.UTF_8));
		}
		return String.join("&", parts);
	}

	@Operation(
			summary = "监控页面关联来源",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.relsources.detail）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "monitor_id 必填（Number ≥1 或 String）；sourceIds 必填数组（全量替换）。"
							+ "缺失 → 422 保存监控页面关联来源出错.: 缺少必填字段；monitor_id Number <1 → 422 monitor_id 须大于 0；"
							+ "sourceIds 空数组 → 422 sourceIds 不能为空；sourceIds 非数组 → **真实 400** 参数格式错误: source_ids 须为数组。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 直接为关联行数组（行恒 3 键 monitor_id/source_id/company_id，source_id 升序）。"
							+ "副作用（@Transactional）：先 DELETE 公司+监控全部关联，再逐条 INSERT，最后回读；"
							+ "DataAccessException → 422（驱动文案截断 2000）；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "@Activated(monitors.relsources.detail) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.relsources.detail",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DatacubeMonitorsRelSourcesBodyDoc.class),
											examples =
													@ExampleObject(
															name = "replace",
															summary = "全量替换关联来源（monitor_id/sourceIds 必填）",
															value = "{\"monitor_id\":1,\"sourceIds\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 直接为关联行数组（行恒 3 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（保存监控页面关联来源出错.: 缺少必填字段 /"
								+ " monitor_id 须大于 0 / sourceIds 不能为空 / 驱动错误文案）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsRelSourcesSuccessEnvelopeDoc.class,
													DatacubeMonitorsRelSourcesActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "替换成功（标准 ApiResult，data 数组行 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"monitor_id\":1,\"source_id\":1,\"company_id\":1},"
															+ "{\"monitor_id\":1,\"source_id\":2,\"company_id\":1}]}"),
									@ExampleObject(
											name = "fail-required",
											summary = "缺少 monitor_id/sourceIds（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"保存监控页面关联来源出错.: 缺少必填字段 monitor_id, sourceIds\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "sourceIds 空数组（嵌入 422）",
											value = "{\"data\":{\"message\":\"保存监控页面关联来源出错.: sourceIds 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.relsources.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（平铺 ApiResult，NON_NULL data 省略，badRequest 缺省 NONE）："
								+ "sourceIds 非数组 → BadRequestException → {code:400,msg:参数格式错误: source_ids 须为数组}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														DatacubeMonitorsRelSourcesBadRequestEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "source-ids-not-array",
												value = "{\"code\":400,\"msg\":\"参数格式错误: source_ids 须为数组\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.relsources.detail")
	@PostMapping(value = "/monitorsRelSources", name = "监控页面关联来源")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> relSources(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsRelSourcesDetail(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.merge(request, body);

		String relSourcesMsg = "保存监控页面关联来源出错.";

		Object monitorObj = merged.get("monitor_id");
		boolean monitorIdRequired = false;
		if (monitorObj == null) {
			monitorIdRequired = true;
		} else if (!(monitorObj instanceof Number)) {
			String monitorTrimmed = String.valueOf(monitorObj).trim();
			if (!StringUtils.hasText(monitorTrimmed)) {
				monitorIdRequired = true;
			}
		}

		boolean sourceIdsMissing = !merged.containsKey("sourceIds") || merged.get("sourceIds") == null;
		Object sourceIdsRaw = merged.get("sourceIds");
		if (!sourceIdsMissing && !(sourceIdsRaw instanceof List<?>)) {
			throw new BadRequestException("参数格式错误: source_ids 须为数组");
		}

		Map<String, List<String>> relRequiredErrors = new LinkedHashMap<>();
		if (monitorIdRequired) {
			relRequiredErrors.put("monitor_id", List.of("The monitor id field is required."));
		}
		if (sourceIdsMissing) {
			relRequiredErrors.put("sourceIds", List.of("The source ids field is required."));
		}
		if (!relRequiredErrors.isEmpty()) {
			throw new ResourceException(
					relSourcesMsg + ": 缺少必填字段 " + String.join(", ", relRequiredErrors.keySet()));
		}

		Object rawMonitorId;
		if (monitorObj instanceof Number n) {
			if (n.longValue() < 1L) {
				throw new ResourceException(relSourcesMsg + ": monitor_id 须大于 0");
			}
			rawMonitorId = monitorObj;
		} else {
			String monitorTrimmed = String.valueOf(monitorObj).trim();
			rawMonitorId = monitorObj instanceof String ? monitorTrimmed : monitorObj;
		}

		List<?> sourceList = (List<?>) sourceIdsRaw;
		if (sourceList.isEmpty()) {
			throw new ResourceException(relSourcesMsg + ": sourceIds 不能为空");
		}

		List<Map<String, Object>> rows =
				monitorsRelSourcesService.replaceRelSources(companyId, rawMonitorId, sourceList);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/monitorsRelSources");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "监控页面关联来源");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(rows));
	}

	@Operation(
			summary = "获取监控页面关联来源信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.relsources.list）失败 → 403 嵌入。"
							+ "路径 monitor_id：trim 空白 → 422 获取监控页面关联来源出错.: monitor_id 不能为空；"
							+ "非整数不报错（原样作为字符串参与查询）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 直接为关联行数组"
							+ "（行恒 4 键 monitor_id/source_id/company_id/source_name，source_id 升序；无关联 → []）。"
							+ "source_name 按 source_id 关联 Sources 回填；来源不存在 → 422 source_id={id}的来源不存在；"
							+ "DataAccessException → 422 驱动文案截断 2000。只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(monitors.relsources.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.relsources.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 直接为关联行数组（行恒 4 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（获取监控页面关联来源出错.: monitor_id 不能为空 /"
								+ " source_id={id}的来源不存在 / 驱动错误文案）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsRelSourcesListSuccessEnvelopeDoc.class,
													DatacubeMonitorsRelSourcesListActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联来源（标准 ApiResult，data 数组行 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"monitor_id\":1,\"source_id\":1,"
															+ "\"company_id\":1,\"source_name\":\"扫码\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关联（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-source-not-found",
											summary = "来源不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"source_id=1的来源不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.relsources.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.relsources.list")
	@GetMapping(value = "/monitorsRelSources/{monitor_id}", name = "获取监控页面关联来源信息")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getRelSources(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "监控 id（String；trim 空白 → 422 monitor_id 不能为空；非整数原样作为字符串查询，不报错）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("monitor_id") String monitorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsRelSourcesList(user);

		String msg = "获取监控页面关联来源出错.";
		if (monitorId == null || !StringUtils.hasText(monitorId.trim())) {
			throw new ResourceException(msg + ": monitor_id 不能为空");
		}
		String trimmed = monitorId.trim();
		Object rawMonitorId;
		try {
			rawMonitorId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			rawMonitorId = trimmed;
		}

		List<Map<String, Object>> rows =
				monitorsRelSourcesService.listRelSourcesWithSourceNames(companyId, rawMonitorId);
		return ResponseEntity.ok(ApiResult.ok(rows));
	}

	@Operation(
			summary = "删除监控页面的某个来源",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（monitors.relsources.delete）失败 → 403 嵌入。"
							+ "路径 monitor_id/source_id：trim 空白 → 422 删除监控页面关联来源出错: 缺少必填字段；"
							+ "非整数原样作为字符串参与删除；falsy（0/\"0\"/空白）→ 422 删除来源监控缺少参数.。"
							+ "**成功为 HTTP 200 空响应体**（ResponseEntity.ok().build()）。"
							+ "副作用：按 company_id+monitor_id+source_id 物理删除单条关联；"
							+ "DataAccessException → 422 驱动文案截断 2000；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支。@Activated(monitors.relsources.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.relsources.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体**（ResponseEntity.ok().build()）。"
								+ "失败走 Dingo 信封：data.status_code=422（删除监控页面关联来源出错: 缺少必填字段 /"
								+ " 删除跟踪链接信息有误. / 删除来源监控缺少参数. / 驱动错误文案）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsRelSourcesDeleteActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-missing",
											summary = "缺少 monitor_id/source_id（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"删除监控页面关联来源出错: 缺少必填字段 monitor_id, source_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-falsy",
											summary = "monitor_id/source_id 为 0/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除来源监控缺少参数.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.relsources.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.relsources.delete")
	@DeleteMapping(value = "/monitorsRelSources/{monitor_id}/{source_id}", name = "删除监控页面的某个来源")
	public ResponseEntity<Void> deleteRelSources(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "监控 id（String；trim 空白 → 422 缺少必填字段；0/\"0\" → 422 删除来源监控缺少参数.；非整数原样字符串删除）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("monitor_id") String monitorId,
			@Parameter(
					description = "来源 id（String；trim 空白 → 422 缺少必填字段；0/\"0\" → 422 删除来源监控缺少参数.；非整数原样字符串删除）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("source_id") String sourceId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsRelSourcesDelete(user);

		Map<String, List<String>> pathErrors = new LinkedHashMap<>();
		if (monitorId == null || !StringUtils.hasText(monitorId.trim())) {
			pathErrors.put("monitor_id", List.of("The monitor id field is required."));
		}
		if (sourceId == null || !StringUtils.hasText(sourceId.trim())) {
			pathErrors.put("source_id", List.of("The source id field is required."));
		}
		if (!pathErrors.isEmpty()) {
			throw new ResourceException(
					"删除监控页面关联来源出错: 缺少必填字段 " + String.join(", ", pathErrors.keySet()));
		}

		String trimmedMonitor = monitorId.trim();
		Object rawMonitorId;
		try {
			rawMonitorId = Long.parseLong(trimmedMonitor);
		} catch (NumberFormatException e) {
			rawMonitorId = trimmedMonitor;
		}

		String trimmedSource = sourceId.trim();
		Object rawSourceId;
		try {
			rawSourceId = Long.parseLong(trimmedSource);
		} catch (NumberFormatException e) {
			rawSourceId = trimmedSource;
		}

		monitorsRelSourcesService.deleteOneRelSource(companyId, rawMonitorId, rawSourceId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/monitorsRelSources");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put(
					"params",
					objectMapper.writeValueAsString(Map.of("monitor_id", monitorId, "source_id", sourceId)));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(Map.of("monitor_id", monitorId, "source_id", sourceId)));
		}
		logCtx.put("operator_name", "删除监控页面的某个来源");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok().build();
	}

	private static final Set<String> STATS_DATE_TYPES =
			Set.of("today", "yesterday", "before7days", "before30days", "beforemonth", "custom");

	@Operation(
			summary = "获取监控页面的来源统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（assertMonitorsList）失败 → 403 嵌入。"
							+ "monitor_id/date_type **业务必填**；date_type 枚举 today/yesterday/before7days/before30days/beforemonth/custom；"
							+ "custom 时 begin_date/end_date 必填（支持 ISO/yyyy/MM/dd/yyyy-M-d/yyyyMMdd/yyyy-MM-dd HH:mm:ss）。"
							+ "校验失败 → 200 嵌入 422「获取监控页面的来源统计出错.」（custom 日期空/格式无效 → 同前缀明细文案）。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 2 键 stats_total（汇总 9 键）+ stats_list（来源行 13 键，source_id 升序）。"
							+ "PV/UV/会员访客/注册/进店来自 Redis，支付笔数/金额来自订单聚合；转化率 payNum*100/uv（2 位 + 全角％）。"
							+ "来源不存在 → 422 source_id={id}的来源不存在；DataAccessException → 422 驱动文案截断 2000。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(monitors.stats) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "monitors.stats")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 2 键 stats_total（9 键）+ stats_list（行 13 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（获取监控页面的来源统计出错. /"
								+ " begin date/end date 不能为空・日期格式无效 / source_id={id}的来源不存在 / 驱动错误文案）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsStatsSuccessEnvelopeDoc.class,
													DatacubeMonitorsStatsActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "来源统计（stats_total 9 键 + stats_list 行 13 键）",
											value =
													"{\"data\":{\"stats_total\":{\"total_pv\":100,\"total_uv\":50,\"total_visitor\":30,"
															+ "\"total_member_visitor\":20,\"total_pay_num\":5,\"total_pay_amount\":100.00,"
															+ "\"total_register_num\":3,\"total_entries_num\":8,\"total_conversion_rate\":\"10.00％\"},"
															+ "\"stats_list\":[{\"monitor_id\":1,\"source_id\":1,\"company_id\":1,\"source_name\":\"扫码\","
															+ "\"register_num\":1,\"entries_num\":2,\"total_pv\":20,\"total_uv\":10,"
															+ "\"total_member_visitor\":4,\"total_visitor\":6,\"total_pay_num\":1,"
															+ "\"total_pay_amount\":20.00,\"conversion_rate\":\"10.00％\"}]}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "monitor_id/date_type 校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取监控页面的来源统计出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【monitors.stats】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/Redis・DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@Activated(routeAlias = "monitors.stats")
	@GetMapping(value = "/monitorsstats", name = "获取监控页面的来源统计")
	public ResponseEntity<Map<String, Object>> getStats(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "监控 id（String，**业务必填**；空白 → 422 获取监控页面的来源统计出错.）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@RequestParam(name = "monitor_id", required = false) String monitorIdRaw,
			@Parameter(
					description = "日期类型（**业务必填**；枚举；非法 → 422 获取监控页面的来源统计出错.）",
					required = true,
					example = "before7days",
					schema =
							@Schema(
									type = "string",
									allowableValues = {
										"today", "yesterday", "before7days", "before30days", "beforemonth", "custom"
									}))
			@RequestParam(name = "date_type", required = false) String dateTypeRaw,
			@Parameter(
					description = "开始日期（date_type=custom 时必填；多格式；空/无效 → 422 begin date 不能为空/日期格式无效）",
					example = "2026-11-01",
					schema = @Schema(type = "string"))
			@RequestParam(name = "begin_date", required = false) String beginDateRaw,
			@Parameter(
					description = "结束日期（date_type=custom 时必填；多格式；空/无效 → 422 end date 不能为空/日期格式无效）",
					example = "2026-11-29",
					schema = @Schema(type = "string"))
			@RequestParam(name = "end_date", required = false) String endDateRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMonitorsList(user);

		String statsMsg = "获取监控页面的来源统计出错.";
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();

		if (monitorIdRaw == null || !StringUtils.hasText(monitorIdRaw.trim())) {
			fieldErrors.put("monitor_id", List.of("The monitor id field is required."));
		}

		if (dateTypeRaw == null || !StringUtils.hasText(dateTypeRaw.trim())) {
			fieldErrors.put("date_type", List.of("The date type field is required."));
		} else if (!STATS_DATE_TYPES.contains(dateTypeRaw.trim())) {
			fieldErrors.put("date_type", List.of("The selected date type is invalid."));
		}

		String dateType = dateTypeRaw != null ? dateTypeRaw.trim() : "";
		if ("custom".equals(dateType)) {
			if (beginDateRaw == null || !StringUtils.hasText(beginDateRaw.trim())) {
				fieldErrors.put(
						"begin_date", List.of("The begin date field is required when date type is custom."));
			}
			if (endDateRaw == null || !StringUtils.hasText(endDateRaw.trim())) {
				fieldErrors.put("end_date", List.of("The end date field is required when date type is custom."));
			}
		}

		if (!fieldErrors.isEmpty()) {
			throw new ResourceException(statsMsg);
		}

		String monitorTrimmed = monitorIdRaw.trim();
		String beginTrimmed = beginDateRaw != null ? beginDateRaw.trim() : "";
		String endTrimmed = endDateRaw != null ? endDateRaw.trim() : "";

		Map<String, Object> result =
				monitorsStatsService.buildStats(companyId, monitorTrimmed, dateType, beginTrimmed, endTrimmed);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "获取监控的小程序码参数",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封；"
							+ "checkUserAuth 失败 → 真实 403 平铺）。**本端点无 @Activated、无控制器 JWT/company_id 校验**，"
							+ "故无原文 401、无嵌入 403、无 @Activated 500+code 形态。"
							+ "**GET 双通道**（TrackFlexibleInputMerge）：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 CT → body 存在则用 body，否则回退 servlet 参数表；OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达。"
							+ "monitor_id/source_id 必填（标量 trim 非空，否则 422 获取小程序码参数出错，请检查.）；monitor_id 须整数（否则 422 monitor_id 须为整数）。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 1 键 base64Image（data:image/jpg;base64, 前缀 + JPEG Base64）。"
							+ "跟踪链接不存在 → 422 monitor_id={id}的跟踪链接不存在。"
							+ "副作用：调用微信 unlimited 小程序码接口生成 JPEG（第三方调用）。"
							+ "scene = monitor_path_params + \"&s=\" + source_id + \"&m=\" + monitor_id（去首尾 &）。",
			operationId = "monitors.wxacode64",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "monitor_id",
						required = true,
						description = "监控 id（必填；标量 trim 非空且须整数；缺失 → 422 获取小程序码参数出错，请检查.；非整数 → 422 monitor_id 须为整数）",
						schema = @Schema(type = "string", example = "1")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "source_id",
						required = true,
						description = "来源 id（必填；标量 trim 非空，作为 scene 的 s 参数；缺失 → 422 获取小程序码参数出错，请检查.）",
						schema = @Schema(type = "string", example = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 1 键 base64Image。"
								+ "失败也走 HTTP 200：data.status_code=422（获取小程序码参数出错，请检查. /"
								+ " monitor_id 须为整数 / monitor_id={id}的跟踪链接不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMonitorsWxaCode64SuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "小程序码（data 恒 base64Image）",
											value = "{\"data\":{\"base64Image\":\"data:image/jpg;base64,/9j/4AAQSkZJRgABAQ==\"}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "缺少 monitor_id/source_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取小程序码参数出错，请检查.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "跟踪链接不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"monitor_id=1的跟踪链接不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（过滤器 Dingo 信封，无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。本端点无控制器原文 401 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "缺失/非法 Authorization（过滤器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "微信小程序码接口调用失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
	@GetMapping(value = "/monitorsWxaCode64", name = "获取监控的小程序码参数")
	public ResponseEntity<Map<String, Object>> getMonitorWxaCode64(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = TrackFlexibleInputMerge.merge(request, body);
		ParsedMonitorWxaCodeInput in = parseMonitorWxaCodeMerged(merged);
		Map<String, Object> data = monitorsWxaCode64Service.buildBase64Image(in.mid(), in.mScene(), in.sScene());
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "获取监控的小程序码流信息",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封；"
							+ "checkUserAuth 失败 → 真实 403 平铺）。**本端点无 @Activated、无控制器 JWT/company_id 校验**，"
							+ "故无原文 401、无嵌入 403、无 @Activated 500+code 形态。"
							+ "**GET 双通道**（TrackFlexibleInputMerge）：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 CT → body 存在则用 body，否则回退 servlet 参数表；OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达。"
							+ "monitor_id/source_id 必填（标量 trim 非空，否则 422 获取小程序码参数出错，请检查.）；monitor_id 须整数（否则 422 monitor_id 须为整数）。"
							+ "**成功为 HTTP 200 image/jpeg 二进制流**（width 1280，ResponseEntity.contentType(IMAGE_JPEG).body(bytes)）；"
							+ "失败走 application/json Dingo 信封 422。跟踪链接不存在 → 422 monitor_id={id}的跟踪链接不存在。"
							+ "副作用：调用微信 unlimited 小程序码接口生成 JPEG（第三方调用）。"
							+ "scene = monitor_path_params + \"&s=\" + source_id + \"&m=\" + monitor_id（去首尾 &）。",
			operationId = "monitors.wxacodestream",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "monitor_id",
						required = true,
						description = "监控 id（必填；标量 trim 非空且须整数；缺失 → 422 获取小程序码参数出错，请检查.；非整数 → 422 monitor_id 须为整数）",
						schema = @Schema(type = "string", example = "1")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "source_id",
						required = true,
						description = "来源 id（必填；标量 trim 非空，作为 scene 的 s 参数；缺失 → 422 获取小程序码参数出错，请检查.）",
						schema = @Schema(type = "string", example = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：image/jpeg 二进制流**（width 1280）。"
								+ "失败走 application/json Dingo 信封：data.status_code=422（获取小程序码参数出错，请检查. /"
								+ " monitor_id 须为整数 / monitor_id={id}的跟踪链接不存在）。",
				content = {
					@Content(
							mediaType = "image/jpeg",
							schema = @Schema(type = "string", format = "binary")),
					@Content(
							mediaType = "application/json",
							schema = @Schema(oneOf = {CompanysBizFailEnvelopeDoc.class}),
							examples = {
								@ExampleObject(
										name = "fail-required",
										summary = "缺少 monitor_id/source_id（嵌入 422）",
										value = "{\"data\":{\"message\":\"获取小程序码参数出错，请检查.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-not-found",
										summary = "跟踪链接不存在（嵌入 422）",
										value = "{\"data\":{\"message\":\"monitor_id=1的跟踪链接不存在\",\"status_code\":422}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（过滤器 Dingo 信封，无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。本端点无控制器原文 401 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "缺失/非法 Authorization（过滤器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "微信小程序码接口调用失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
	@GetMapping(value = "/monitorsWxaCodeStream", name = "获取监控的小程序码流信息")
	public ResponseEntity<byte[]> getMonitorWxaCodeStream(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = TrackFlexibleInputMerge.merge(request, body);
		ParsedMonitorWxaCodeInput in = parseMonitorWxaCodeMerged(merged);
		byte[] bytes = monitorsWxaCode64Service.buildJpegBytesWithWidth1280(in.mid(), in.mScene(), in.sScene());
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(bytes);
	}

	private record ParsedMonitorWxaCodeInput(long mid, String mScene, String sScene) {}

	private static ParsedMonitorWxaCodeInput parseMonitorWxaCodeMerged(Map<String, Object> merged) {
		String validationMsg = "获取小程序码参数出错，请检查.";
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();

		String monitorPresent = null;
		if (!merged.containsKey("monitor_id") || merged.get("monitor_id") == null) {
			fieldErrors.put("monitor_id", List.of("The monitor_id field is required."));
		} else {
			monitorPresent = scalarInputToValidationString(merged.get("monitor_id"));
			if (monitorPresent == null || monitorPresent.isEmpty()) {
				fieldErrors.put("monitor_id", List.of("The monitor_id field is required."));
			}
		}

		String sourcePresent = null;
		if (!merged.containsKey("source_id") || merged.get("source_id") == null) {
			fieldErrors.put("source_id", List.of("The source_id field is required."));
		} else {
			sourcePresent = scalarInputToValidationString(merged.get("source_id"));
			if (sourcePresent == null || sourcePresent.isEmpty()) {
				fieldErrors.put("source_id", List.of("The source_id field is required."));
			}
		}

		if (!fieldErrors.isEmpty()) {
			throw new ResourceException(validationMsg);
		}

		long mid;
		try {
			mid = Long.parseLong(monitorPresent.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException(validationMsg + ": monitor_id 须为整数");
		}

		String mScene = monitorPresent.trim();
		String sScene = sourcePresent.trim();
		return new ParsedMonitorWxaCodeInput(mid, mScene, sScene);
	}

	private static String scalarInputToValidationString(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof String s) {
			return s.trim();
		}
		if (v instanceof Number || v instanceof Boolean) {
			return String.valueOf(v);
		}
		return String.valueOf(v).trim();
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

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	/** Whether {@code monitor_id} appears on the merged map, the parsed body, or servlet parameters. */
	private static boolean inputHasMonitorIdKey(
			HttpServletRequest request, Map<String, Object> merged, Map<String, Object> body) {
		if (merged.containsKey("monitor_id")) {
			return true;
		}
		if (body != null && body.containsKey("monitor_id")) {
			return true;
		}
		return request.getParameterMap().containsKey("monitor_id");
	}
}
