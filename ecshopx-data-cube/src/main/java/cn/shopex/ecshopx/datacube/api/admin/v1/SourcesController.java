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
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.SourcesCreateService;
import cn.shopex.ecshopx.datacube.service.SourcesDeleteService;
import cn.shopex.ecshopx.datacube.service.SourcesDetailService;
import cn.shopex.ecshopx.datacube.service.SourcesListService;
import cn.shopex.ecshopx.datacube.service.SourcesPatchSaveTagsService;
import cn.shopex.ecshopx.datacube.service.SourcesUpdateService;
import cn.shopex.ecshopx.datacube.web.DatacubeAdminFlexibleInputMerge;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesSaveTagsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesSaveTagsBodyDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesCreateBodyDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeSourcesUpdateSuccessEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据立方来源", description = "来源（渠道）增删改查与会员标签绑定（datacube sources）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1Sources")
@RequestMapping("/api/v1/datacube")
public class SourcesController {

	private final CompanysActivationService companysActivationService;
	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;
	private final SourcesCreateService sourcesCreateService;
	private final SourcesDeleteService sourcesDeleteService;
	private final SourcesUpdateService sourcesUpdateService;
	private final SourcesPatchSaveTagsService sourcesPatchSaveTagsService;
	private final SourcesListService sourcesListService;
	private final SourcesDetailService sourcesDetailService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public SourcesController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			SourcesCreateService sourcesCreateService,
			SourcesDeleteService sourcesDeleteService,
			SourcesUpdateService sourcesUpdateService,
			SourcesPatchSaveTagsService sourcesPatchSaveTagsService,
			SourcesListService sourcesListService,
			SourcesDetailService sourcesDetailService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.sourcesCreateService = sourcesCreateService;
		this.sourcesDeleteService = sourcesDeleteService;
		this.sourcesUpdateService = sourcesUpdateService;
		this.sourcesPatchSaveTagsService = sourcesPatchSaveTagsService;
		this.sourcesListService = sourcesListService;
		this.sourcesDetailService = sourcesDetailService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "添加来源",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.create）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "source_name 必填（trim 非空，否则 422 添加来源出错: source_name 不能为空）；"
							+ "tags_id 可选（集合/数组 → JSON 字符串，标量 → 原样字符串，null → \"\"；序列化失败 → 422 tags_id 格式无效）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键（下划线）："
							+ "source_id/source_name/company_id/tags_id（解码对象或 null）/created/updated。"
							+ "副作用：插入 Sources（created/updated 当前秒）；无重名检查；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支。@Activated(source.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = DatacubeSourcesCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "添加来源（source_name 必填，tags_id 可选）",
															value = "{\"source_name\":\"扫码\",\"tags_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键（下划线）。"
								+ "失败也走 HTTP 200：data.status_code=422（添加来源出错: source_name 不能为空 /"
								+ " tags_id 格式无效）/ 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesCreateSuccessEnvelopeDoc.class,
													DatacubeSourcesCreateActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（标准 ApiResult，data 恒 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"source_id\":1,\"source_name\":\"扫码\","
															+ "\"company_id\":1,\"tags_id\":[1,2],\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "source_name 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"添加来源出错: source_name 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.create】\","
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
	@Activated(routeAlias = "source.create")
	@PostMapping(value = "/sources", name = "添加来源")
	public ResponseEntity<ApiResult<Map<String, Object>>> createSources(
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
		datacubeShopRoutePermissionService.assertSourceCreate(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.merge(request, body);

		Object snObj = merged.get("source_name");
		String sourceName = snObj != null ? String.valueOf(snObj).trim() : "";
		if (!StringUtils.hasText(sourceName)) {
			throw new ResourceException("添加来源出错: source_name 不能为空");
		}

		Object tagsIdRaw = merged.containsKey("tags_id") ? merged.get("tags_id") : "";

		Map<String, Object> dataRow = sourcesCreateService.addSources(companyId, sourceName, tagsIdRaw);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/sources");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加来源");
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

	@Operation(
			summary = "获取来源列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.list）失败 → 403 嵌入。"
							+ "**GET 双通道**（DatacubeAdminFlexibleInputMerge.merge）：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 CT → 仅 body；OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达。"
							+ "page/pageSize **业务必填**（page ≥1；pageSize 1..1000；空白/非整数/越界 → 422 获取来源列表出错.）；"
							+ "有效后 page<1→1、pageSize>1000→1000、≤0→10。source_name 可选 truthy eq 过滤。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 3 键 total_count（Integer）+ list（行恒 6 键驼峰，sourceId 倒序）"
							+ "+ checkTags（{tagId:tagName} 对象，无标签恒 []）。只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(source.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.list",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "page",
						required = true,
						description = "页码（**业务必填**；整数 ≥1；空白/非整数/越界 → 422 获取来源列表出错.）",
						schema = @Schema(type = "string", example = "1")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "pageSize",
						required = true,
						description = "每页条数（**业务必填**；整数 1..1000；空白/非整数/越界 → 422 获取来源列表出错.）",
						schema = @Schema(type = "string", example = "10")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "source_name",
						description = "来源名称（可选；truthy 时 eq 过滤，trim）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 3 键 total_count + list（行 6 键驼峰）+ checkTags。"
								+ "失败也走 HTTP 200：data.status_code=422（获取来源列表出错.：page/pageSize 校验）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesListSuccessEnvelopeDoc.class,
													DatacubeSourcesListActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 6 键驼峰 + checkTags 字典）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"sourceId\":1,\"companyId\":1,"
															+ "\"sourceName\":\"扫码\",\"created\":1700000000,\"updated\":1700086400,"
															+ "\"tagsId\":[1,2]}],\"checkTags\":{\"1\":\"新客\",\"2\":\"老客\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]，checkTags=[]）",
											value = "{\"data\":{\"total_count\":0,\"list\":[],\"checkTags\":[]}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "page/pageSize 校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取来源列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.list】\","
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
	@Activated(routeAlias = "source.list")
	@GetMapping(value = "/sources", name = "获取来源列表")
	public ResponseEntity<Map<String, Object>> getSourcesList(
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
		datacubeShopRoutePermissionService.assertSourceList(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.merge(request, body);
		String pageRaw = scalarToString(merged.get("page"));
		String pageSizeRaw = scalarToString(merged.get("pageSize"));

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", companyId);
		if (isTruthySourceNameFilter(merged.get("source_name"))) {
			filter.put("source_name", normalizeSourceNameFilterValue(merged.get("source_name")));
		}

		Map<String, Object> result = sourcesListService.getSourcesList(filter, pageRaw, pageSizeRaw);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "获取来源详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.detail）失败 → 403 嵌入。"
							+ "路径 source_id：trim 空白/非整数/≤0 → 200 嵌入 422「获取来源详情出错: ...」。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 基础恒 6 键 source_id/source_name/company_id/tags_id/created/updated；"
							+ "tags_id truthy 时追加 checkTags（会员标签行 14 键，第 1 页/100、created 倒序）。"
							+ "行不存在 → 422 source_id={id}的来源不存在；跨公司 → 422 获取门店信息有误，请确认您的门店的ID.。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(source.detail) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 基础恒 6 键（tags_id truthy 时追加 checkTags 数组，行 14 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（获取来源详情出错: source_id 不能为空/须为整数/须大于 0 /"
								+ " source_id={id}的来源不存在 / 获取门店信息有误，请确认您的门店的ID.）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesDetailSuccessEnvelopeDoc.class,
													DatacubeSourcesDetailActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（基础 6 键 + checkTags 标签行 14 键）",
											value =
													"{\"data\":{\"source_id\":1,\"source_name\":\"扫码\",\"company_id\":1,\"tags_id\":[1],"
															+ "\"created\":1700000000,\"updated\":1700086400,"
															+ "\"checkTags\":[{\"tag_id\":1,\"company_id\":1,\"tag_name\":\"新客\",\"description\":null,"
															+ "\"tag_icon\":null,\"saleman_id\":0,\"tag_status\":\"online\",\"category_id\":0,"
															+ "\"self_tag_count\":0,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
															+ "\"distributor_id\":0,\"created\":1700000000,\"updated\":1700086400}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "来源不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"source_id=1的来源不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取门店信息有误，请确认您的门店的ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.detail】\","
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
	@Activated(routeAlias = "source.detail")
	@GetMapping(value = "/sources/{source_id}", name = "获取来源详情")
	public ResponseEntity<Map<String, Object>> getSourcesDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "来源 id（String；trim + Long.parseLong，须整数 >0；空白/非整数/≤0 → 422 获取来源详情出错.）",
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
		datacubeShopRoutePermissionService.assertSourceDetail(user);

		if (sourceId == null || !StringUtils.hasText(sourceId.trim())) {
			throw new ResourceException("获取来源详情出错: source_id 不能为空");
		}
		String trimmed = sourceId.trim();
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("获取来源详情出错: source_id 须为整数");
		}
		if (id < 1) {
			throw new ResourceException("获取来源详情出错: source_id 须大于 0");
		}

		Map<String, Object> result = sourcesDetailService.buildDetailMap(id);
		long rowCompany = toLong(result.get("company_id"));
		if (rowCompany != companyId) {
			throw new ResourceException("获取门店信息有误，请确认您的门店的ID.");
		}
		sourcesDetailService.appendCheckTagsIfTruthy(companyId, result);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "删除来源",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.delete）失败 → 403 嵌入。"
							+ "路径 source_id：trim 空白/非整数/≤0 → 200 嵌入 422「删除来源出错: ...」。"
							+ "**成功为 HTTP 200 空响应体**（ResponseEntity.ok().build()）。"
							+ "副作用（@Transactional）：按 id 查行，不存在 → 422 source_id={id}的来源不存在；跨公司 → 422 删除来源信息有误.；"
							+ "物理删除（deleteById），0 行 → 422 来源不存在；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支。@Activated(source.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体**（ResponseEntity.ok().build()）。"
								+ "失败走 Dingo 信封：data.status_code=422（删除来源出错: source_id 不能为空/须为整数/须大于 0 /"
								+ " 来源id不能为空. / source_id={id}的来源不存在 / 删除来源信息有误.）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesDeleteActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-found",
											summary = "来源不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"source_id=1的来源不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除来源信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.delete】\","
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
	@Activated(routeAlias = "source.delete")
	@DeleteMapping(value = "/sources/{source_id}", name = "删除来源")
	public ResponseEntity<Void> deleteSources(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "来源 id（String；trim + Long.parseLong，须整数 >0；空白/非整数/≤0 → 422 删除来源出错.）",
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
		datacubeShopRoutePermissionService.assertSourceDelete(user);

		if (sourceId == null || !StringUtils.hasText(sourceId.trim())) {
			throw new ResourceException("删除来源出错: source_id 不能为空");
		}
		String trimmed = sourceId.trim();
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("删除来源出错: source_id 须为整数");
		}
		if (id < 1) {
			throw new ResourceException("删除来源出错: source_id 须大于 0");
		}

		sourcesDeleteService.deleteSources(companyId, id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/sources");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("source_id", sourceId)));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(Map.of("source_id", sourceId)));
		}
		logCtx.put("operator_name", "删除来源");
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

	@Operation(
			summary = "更新来源",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.update）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "路径 source_id：trim 空白/非整数/≤0 → 422 更新来源出错: source_id ...；"
							+ "source_name 必填（trim 非空，否则 422 更新来源出错: source_name 不能为空）；tags_id 可选（同添加）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键（下划线，同添加）。"
							+ "副作用（@Transactional）：行不存在 → 422 source_id={id}的来源不存在；跨公司 → 422 请确认您的门店信息后再提交.；"
							+ "更新 name/tags_id/updated（当前秒），0 行 → 422 来源不存在；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支。@Activated(source.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = DatacubeSourcesCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "更新来源（source_name 必填，tags_id 可选）",
															value = "{\"source_name\":\"扫码\",\"tags_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键（下划线）。"
								+ "失败也走 HTTP 200：data.status_code=422（更新来源出错: source_name/source_id ... /"
								+ " source_id={id}的来源不存在 / 请确认您的门店信息后再提交. / tags_id 格式无效）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesUpdateSuccessEnvelopeDoc.class,
													DatacubeSourcesUpdateActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（标准 ApiResult，data 恒 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"source_id\":1,\"source_name\":\"扫码\","
															+ "\"company_id\":1,\"tags_id\":[1,2],\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "来源不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"source_id=1的来源不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您的门店信息后再提交.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.update】\","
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
	@Activated(routeAlias = "source.update")
	@PutMapping(value = "/sources/{source_id}", name = "更新来源")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSources(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "来源 id（String；trim + Long.parseLong，须整数 >0；空白/非整数/≤0 → 422 更新来源出错.）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("source_id") String sourceId,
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
		datacubeShopRoutePermissionService.assertSourceUpdate(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.merge(request, body);
		String trimmed = sourceId != null ? sourceId.trim() : "";
		merged.put("source_id", trimmed);

		Object snObj = merged.get("source_name");
		String sourceName = snObj != null ? String.valueOf(snObj).trim() : "";
		if (!StringUtils.hasText(sourceName)) {
			throw new ResourceException("更新来源出错: source_name 不能为空");
		}

		if (!StringUtils.hasText(trimmed)) {
			throw new ResourceException("更新来源出错: source_id 不能为空");
		}
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("更新来源出错: source_id 须为整数");
		}
		if (id < 1) {
			throw new ResourceException("更新来源出错: source_id 须大于 0");
		}

		Object tagsIdRaw = merged.containsKey("tags_id") ? merged.get("tags_id") : "";

		Map<String, Object> dataRow = sourcesUpdateService.updateSources(companyId, id, sourceName, tagsIdRaw);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/sources");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "更新来源");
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

	@Operation(
			summary = "来源绑定会员标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（source.savetags）失败 → 403 嵌入。"
							+ "**合并语义 mergeQueryThenBody**：body 先并入、query 覆盖（无 Content-Type 区分）。"
							+ "tags_id/source_ids 均可选、形态宽松（数组/集合/Map values/JSON 字符串/标量）；"
							+ "source_ids 归一为 Long 列表（非数值丢弃），空列表 → no-op 成功；tags_id 与来源已有标签去重合并保序写回。"
							+ "**成功为 HTTP 200 空响应体**（ResponseEntity.ok().build()）。"
							+ "副作用：按 company_id+source_id 批量更新 Sources.tags_id；写回 JSON 序列化失败 → 422 tags_id 格式无效；"
							+ "操作日志写库失败吞掉，merchant_id 非数值 → 500。无真实 400 分支。"
							+ "@Activated(source.savetags) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "source.savetags",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = DatacubeSourcesSaveTagsBodyDoc.class),
											examples =
													@ExampleObject(
															name = "savetags",
															summary = "批量绑定标签（tags_id/source_ids 形态宽松）",
															value = "{\"tags_id\":[1,2],\"source_ids\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体**（ResponseEntity.ok().build()；source_ids 空 → no-op 亦成功）。"
								+ "失败走 Dingo 信封：data.status_code=422（tags_id 格式无效）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeSourcesSaveTagsActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-tags-format",
											summary = "tags_id 写回序列化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"tags_id 格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【source.savetags】\","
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
	@Activated(routeAlias = "source.savetags")
	@PostMapping(value = "/savetags", name = "来源绑定会员标签")
	public ResponseEntity<Void> saveSourceTags(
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
		datacubeShopRoutePermissionService.assertSourceSaveTags(user);

		Map<String, Object> merged = DatacubeAdminFlexibleInputMerge.mergeQueryThenBody(request, body);
		sourcesPatchSaveTagsService.patchSaveTags(
				companyId, merged.get("tags_id"), merged.get("source_ids"));

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/datacube/savetags");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "来源绑定会员标签");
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

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String scalarToString(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof String s) {
			return s;
		}
		if (o instanceof Number || o instanceof Boolean) {
			return String.valueOf(o);
		}
		return String.valueOf(o);
	}

	private static boolean isTruthySourceNameFilter(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b && !b) {
			return false;
		}
		if (v instanceof Number n && n.doubleValue() == 0.0) {
			return false;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return !t.isEmpty() && !"0".equals(t);
		}
		String t = String.valueOf(v).trim();
		return !t.isEmpty() && !"0".equals(t);
	}

	private static String normalizeSourceNameFilterValue(Object v) {
		if (v instanceof String s) {
			return s.trim();
		}
		return String.valueOf(v).trim();
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
