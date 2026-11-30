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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1;

import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTemplateAddBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTemplateInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTemplateModifyBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTemplateWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsShopRoutePermissionService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateAddService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateInfoService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateDeleteService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateListService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateListService.TemplateListQuery;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTemplateModifyService;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminFlexibleInputMerge;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminSignInfoQueryId;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aliyunsms 短信模板（管理端）", description = "短信模板的列表/详情/新增/修改/删除")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		notFound = true
)
@RestController("aliyunsmsTemplateAdminV1")
@RequestMapping("/api/v1/aliyunsms")
public class TemplateController {

	private final CompanysActivationService companysActivationService;
	private final AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService;
	private final AliyunsmsTemplateAddService aliyunsmsTemplateAddService;
	private final AliyunsmsTemplateModifyService aliyunsmsTemplateModifyService;
	private final AliyunsmsTemplateInfoService aliyunsmsTemplateInfoService;
	private final AliyunsmsTemplateListService aliyunsmsTemplateListService;
	private final AliyunsmsTemplateDeleteService aliyunsmsTemplateDeleteService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public TemplateController(
			CompanysActivationService companysActivationService,
			AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService,
			AliyunsmsTemplateAddService aliyunsmsTemplateAddService,
			AliyunsmsTemplateModifyService aliyunsmsTemplateModifyService,
			AliyunsmsTemplateInfoService aliyunsmsTemplateInfoService,
			AliyunsmsTemplateListService aliyunsmsTemplateListService,
			AliyunsmsTemplateDeleteService aliyunsmsTemplateDeleteService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.aliyunsmsShopRoutePermissionService = aliyunsmsShopRoutePermissionService;
		this.aliyunsmsTemplateAddService = aliyunsmsTemplateAddService;
		this.aliyunsmsTemplateModifyService = aliyunsmsTemplateModifyService;
		this.aliyunsmsTemplateInfoService = aliyunsmsTemplateInfoService;
		this.aliyunsmsTemplateListService = aliyunsmsTemplateListService;
		this.aliyunsmsTemplateDeleteService = aliyunsmsTemplateDeleteService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "aliyunsms.tmpl.getList",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.tmpl.getList（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 分页：page 缺省/非法按 1，≤0 时全量不分页；pageSize 键出现即生效（非法/≤0 按 10，无上限；"
							+ "本接口无 page_size 别名）。"
							+ " 过滤：template_name 键出现且非空非\"0\"才模糊（% _ \\ 转义）；status 键出现即精确"
							+ "（0 审核中/1 审核通过/2 审核失败）；template_type 键出现且非空非\"0\"才精确"
							+ "（**\"0\" 被忽略，无法显式筛验证码类**，按代码原样）；scene_id 键出现且为正整数才生效"
							+ "（非法/≤0 忽略）——会员营销场景（member_anniversary/birthday/day/upgrade/vip_upgrade）"
							+ "自动并入本公司首个推广场景 id 一起 IN 查询，其他场景精确匹配。"
							+ " 行 11 键（created 倒序；scene_name 派生：scene_id=0「未分配场景」、查无空串）。只读无副作用。"
							+ " page/pageSize Integer 绑定，非数字触发类型不匹配 → HTTP 400 plain {code:400,msg:参数类型错误: {参数名}}。",
			operationId = "aliyunsms.tmpl.getList")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTemplateListSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条已通过模板）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"compan"
																+ "y_id\":1,\"template_name\":\"注册验证码模板\",\"template_code\":\"SMS_123456\",\"template_content"
																+ "\":\"验证码：${code}，30分钟内有效，如非本人操作请忽略！\",\"scene_id\":1,\"template_type\":\"0\",\"status\":\""
																+ "1\",\"reason\":\"\",\"created\":1700000000,\"scene_name\":\"短信验证码\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型不匹配（page/pageSize 绑定 Integer，非数字由 Spring 抛出）："
								+ "GlobalExceptionHandler.handleTypeMismatch → HTTP 400 plain ApiResult {code:400,msg:参数类型错误: {参数名}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "bad-page-type",
												summary = "page 非数字",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.tmpl.getList】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.tmpl.getList")
	@GetMapping(value = "/template/list", name = "aliyunsms.tmpl.getList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（缺省/非法按 1；≤0 全量不分页；非数字触发类型不匹配 HTTP 400）", example = "1")
					@RequestParam(value = "page", required = false) Integer pageIgnored,
			@Parameter(description = "每页条数（键出现即生效；容错缺省/非法/≤0 按 10，无上限；无 page_size 别名）", example = "10")
					@RequestParam(value = "pageSize", required = false) Integer pageSizeIgnored,
			@Parameter(description = "模板名模糊过滤（键出现且非空非\"0\"才生效；% _ \\ 转义）", example = "验证码")
					@RequestParam(value = "template_name", required = false) String templateNameIgnored,
			@Parameter(description = "审核状态（键出现即精确过滤）：0 审核中 / 1 审核通过 / 2 审核失败", example = "1")
					@RequestParam(value = "status", required = false) String statusIgnored,
			@Parameter(
							description = "模板类型精确过滤（键出现且非空非\"0\"才生效：1 短信通知 / 2 推广短信；\"0\" 被忽略无法显式筛验证码类）",
							example = "2")
					@RequestParam(value = "template_type", required = false) String templateTypeIgnored,
			@Parameter(
							description = "场景 id（正整数才生效；会员营销场景自动并入首个推广场景 IN 查询，其他精确匹配）",
							example = "1")
					@RequestParam(value = "scene_id", required = false) String sceneIdIgnored) {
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
		aliyunsmsShopRoutePermissionService.assertTemplateGetList(user);

		TemplateListQuery q = new TemplateListQuery();
		q.setPage(parsePageRawForTaskList(request.getParameter("page")));
		q.setPageSize(resolveTemplateListPageSize(request));
		applyTemplateNameToTemplateListQuery(request, q);
		var pm = request.getParameterMap();
		q.setStatusKeyPresent(pm.containsKey("status"));
		q.setStatusValue(request.getParameter("status"));
		applyTemplateTypeToTemplateListQuery(request, q);
		applySceneIdToTemplateListQuery(request, q);

		Map<String, Object> data = aliyunsmsTemplateListService.getList(companyId, q);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "aliyunsms.tmpl.getInfo",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.tmpl.getInfo（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 query id（取最后非空 trim 值）：缺失/空/非整数 → data=[]（成功空数组，不报错）；"
							+ "查无/跨公司同样 data=[]。命中为 13 键（reason 空串归 null；template_code 云端申请返回；"
							+ "无多语言覆盖，与签名详情不同）。只读无副作用。",
			operationId = "aliyunsms.tmpl.getInfo",
			parameters =
					@Parameter(
							name = "id",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description = "模板 id（取最后一个非空 trim 值；缺失/空/非整数返回 data=[]）",
							required = true,
							example = "1"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=模板详情 13 键或空数组 []；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTemplateInfoSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中本公司模板",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"template_name\":\""
																+ "注册验证码模板\",\"template_type\":\"0\",\"template_content\":\"验证码：${code}，30分钟内有效，如非本人操作请忽略！\","
																+ "\"template_code\":\"SMS_123456\",\"remark\":\"用于会员注册验证码短信\",\"scene_id\":1,\"status\":\"1"
																+ "\",\"reason\":null,\"related_sign_name\":\"示例签名\",\"created\":1700000000,\"updated\":null}"
																+ "}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 缺失/非法/查无/跨公司（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.tmpl.getInfo】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.tmpl.getInfo")
	@GetMapping(value = "/template/info", name = "aliyunsms.tmpl.getInfo")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		aliyunsmsShopRoutePermissionService.assertTemplateGetInfo(user);

		Optional<Long> idOpt = AliyunsmsAdminSignInfoQueryId.resolveSignInfoPrimaryKey(request);
		Long id = idOpt.orElse(null);
		Map<String, Object> data = aliyunsmsTemplateInfoService.getInfo(companyId, id);
		if (data.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "新增模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.tmpl.add（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 6 键全必填（见 body schema）：Content-Type 含 application/json 时 query/form 与 body"
							+ " 合并（body 优先），否则仅取 body。长度：名称 1~30、内容 1~500、说明 1~100（码点）；"
							+ "template_type 整数 0~2；scene_id ≥1。"
							+ " 变量校验：内容 ${占位} 须匹配场景 variables 定义——推广场景（template_type=2）禁变量、"
							+ "占位重复报「变量不能重复」、未定义报「${xx} 无效变量」；场景查无/无变量定义跳过。"
							+ " 副作用：**同步** dispatch ADD_SMS_TEMPLATE_JOB 向阿里云申请模板并取回 template_code"
							+ "（第三方调用，失败即整体报错）；插入 template 行（status=0 审核中、reason 空、"
							+ "template_code/related_sign_name 写入）；写操作员日志（失败静默忽略）。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.tmpl.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "模板申请字段（JSON 时 query/form 合并 body 优先，否则仅 body；6 键全必填）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsTemplateAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-template",
															summary = "验证码模板申请",
															value =
																	"{\"template_name\":\"注册验证码模板\",\"template_type\":0,"
																			+ "\"template_content\":\"验证码：${code}，30分钟内有效，如非本人操作请忽略！\","
																			+ "\"remark\":\"用于会员注册验证码短信\",\"scene_id\":1,"
																			+ "\"related_sign_name\":\"示例签名\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/变量/云端申请失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTemplateWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（云端申请已同步提交，本地审核中）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "模板名称缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"模板名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content-length",
											summary = "内容长度非法",
											value = "{\"data\":{\"message\":\"模板内容有效长度1-500个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "模板类型非法",
											value = "{\"data\":{\"message\":\"模板类型有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-promotion-var",
											summary = "推广场景含变量",
											value = "{\"data\":{\"message\":\"推广类模板不能包含变量\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-var-dup",
											summary = "变量重复",
											value = "{\"data\":{\"message\":\"变量不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-var-invalid",
											summary = "未定义变量",
											value = "{\"data\":{\"message\":\"${foo} 无效变量\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.tmpl.add】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.tmpl.add")
	@PostMapping(value = "/template/add", name = "新增模板")
	public ResponseEntity<ApiResult<Map<String, Object>>> addTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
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
		aliyunsmsShopRoutePermissionService.assertTemplateAdd(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);
		validateAddTemplateMerged(merged);

		String templateName = stringValue(merged.get("template_name"));
		int templateNameCp = templateName.codePointCount(0, templateName.length());
		if (templateNameCp < 1 || templateNameCp > 30) {
			throw new ResourceException("模板名称有效长度1-30个字符");
		}
		String templateContent = stringValue(merged.get("template_content"));
		int contentCp = templateContent.codePointCount(0, templateContent.length());
		if (contentCp < 1 || contentCp > 500) {
			throw new ResourceException("模板内容有效长度1-500个字符");
		}
		String remark = stringValue(merged.get("remark"));
		int remarkCp = remark.codePointCount(0, remark.length());
		if (remarkCp < 1 || remarkCp > 100) {
			throw new ResourceException("申请说明有效长度1-100个字符");
		}
		int templateTypeInt = parseTemplateType(merged.get("template_type"));
		int sceneId =
				parseRequiredMinInt(
						merged,
						"scene_id",
						1,
						"短信场景必填",
						"场景id必须是大于等于1的整数");
		String relatedSignName = stringValue(merged.get("related_sign_name")).trim();

		aliyunsmsTemplateAddService.addTemplate(
				companyId, templateName, templateTypeInt, remark, templateContent, sceneId, relatedSignName);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/template/add");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "新增模板");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "修改模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.tmpl.modify（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 7 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。校验同新增（长度/类型/场景/变量三规则）。"
							+ " 门槛：本公司查无「未查询到模板」；status=0「审核中的模板不可修改」"
							+ "（通过与失败均可改，与签名仅失败可改不同）；template_code 空「当前模板code未同步」。"
							+ " 副作用：更新名称/类型/说明/内容/场景/关联签名并重置 status=0 重新审核"
							+ "（0 行「未查询到更新数据」）；**异步** dispatch MODIFY_SMS_TEMPLATE_JOB（Redis 默认队列）"
							+ "按原 template_code 向阿里云重新申请；写操作员日志（失败静默忽略）。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.tmpl.modify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "模板修改字段（JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsTemplateModifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "modify-template",
															summary = "重新提交模板审核",
															value =
																	"{\"id\":1,\"template_name\":\"注册验证码模板\",\"template_type\":0,"
																			+ "\"template_content\":\"验证码：${code}，30分钟内有效，如非本人操作请忽略！\","
																			+ "\"remark\":\"用于会员注册验证码短信\",\"scene_id\":1,"
																			+ "\"related_sign_name\":\"示例签名\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTemplateWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（重置审核中，云端任务已异步投递）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无模板",
											value = "{\"data\":{\"message\":\"未查询到模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auditing",
											summary = "审核中不可修改",
											value = "{\"data\":{\"message\":\"审核中的模板不可修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "template_code 未同步",
											value = "{\"data\":{\"message\":\"当前模板code未同步\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-var",
											summary = "未定义变量",
											value = "{\"data\":{\"message\":\"${foo} 无效变量\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.tmpl.modify】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.tmpl.modify")
	@PostMapping(value = "/template/modify", name = "修改模板")
	public ResponseEntity<ApiResult<Map<String, Object>>> modifyTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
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
		aliyunsmsShopRoutePermissionService.assertTemplateModify(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);
		int idInt = parseRequiredIntField(merged, "id", "id必填");
		long templateId = idInt;
		validateModifyTemplateMerged(merged);

		String templateName = stringValue(merged.get("template_name"));
		int templateNameCp = templateName.codePointCount(0, templateName.length());
		if (templateNameCp < 1 || templateNameCp > 30) {
			throw new ResourceException("模板名称有效长度1-30个字符");
		}
		String templateContent = stringValue(merged.get("template_content"));
		int contentCp = templateContent.codePointCount(0, templateContent.length());
		if (contentCp < 1 || contentCp > 500) {
			throw new ResourceException("模板内容有效长度1-500个字符");
		}
		String remark = stringValue(merged.get("remark"));
		int remarkCp = remark.codePointCount(0, remark.length());
		if (remarkCp < 1 || remarkCp > 100) {
			throw new ResourceException("申请说明有效长度1-100个字符");
		}
		int templateTypeInt = parseTemplateType(merged.get("template_type"));
		int sceneId =
				parseRequiredMinInt(
						merged,
						"scene_id",
						1,
						"短信场景必填",
						"场景id必须是大于等于1的整数");
		String relatedSignName = stringValue(merged.get("related_sign_name")).trim();

		aliyunsmsTemplateModifyService.modifyTemplate(
				companyId, templateId, templateName, templateTypeInt, remark, templateContent, sceneId, relatedSignName);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/template/modify");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "修改模板");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "aliyunsms.tmpl.delete",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.tmpl.delete（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 路径 id：空/空白/非数字均按哨兵值查无 → **幂等成功**（不报 id必填，与签名删除不同）。"
							+ " 门槛：本公司查无直接成功；status=0 审核中报「不支持删除正在审核中的模板」；"
							+ "被场景实例引用报「不能删除已关联短信场景的模板」；被等待中（status=1）群发任务引用报"
							+ "「不能删除关联群发任务的模板」。"
							+ " 副作用：删除本地 template 行；**异步** dispatch DELETE_SMS_TEMPLATE_JOB（Redis 默认队列）"
							+ "按 template_code 向阿里云删除；写操作员日志（URI 含 id，失败静默忽略）。"
							+ " 成功 data 固定 {status:true}。业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.tmpl.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（含查无/非法 id 的幂等成功）；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（删除门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTemplateWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（云端删除任务已异步投递）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-auditing",
											summary = "审核中不可删（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"不支持删除正在审核中的模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scene-ref",
											summary = "被场景实例引用",
											value = "{\"data\":{\"message\":\"不能删除已关联短信场景的模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-task-ref",
											summary = "被等待中群发任务引用",
											value = "{\"data\":{\"message\":\"不能删除关联群发任务的模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.tmpl.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.tmpl.delete")
	@DeleteMapping(value = "/template/delete/{id}", name = "aliyunsms.tmpl.delete")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "模板 id（路径参数；空/空白/非数字按哨兵查无幂等成功，不报错）",
							required = true,
							example = "1")
					@PathVariable("id") String id) {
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
		aliyunsmsShopRoutePermissionService.assertTemplateDelete(user);

		long templateId = parseTemplateDeleteId(id);
		aliyunsmsTemplateDeleteService.deleteTemplate(companyId, templateId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/template/delete/" + templateId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", templateId)));
		} catch (Exception e) {
			logCtx.put("params", Map.of("id", templateId).toString());
		}
		logCtx.put("operator_name", "删除模板");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static long parseTemplateDeleteId(String id) {
		if (id == null) {
			return Long.MIN_VALUE;
		}
		String t = id.trim();
		if (t.isEmpty()) {
			return Long.MIN_VALUE;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return Long.MIN_VALUE;
		}
	}

	private static void validateModifyTemplateMerged(Map<String, Object> merged) {
		validateAddTemplateMerged(merged);
	}

	private static void validateAddTemplateMerged(Map<String, Object> merged) {
		requireNonEmptyTrimmed(merged, "template_name", "模板名称必填");
		if (!merged.containsKey("template_type") || merged.get("template_type") == null) {
			throw new ResourceException("模板类型有误");
		}
		requireNonEmptyTrimmed(merged, "remark", "申请说明必填");
		requireNonEmptyTrimmed(merged, "template_content", "模板内容必填");
		if (!merged.containsKey("scene_id") || merged.get("scene_id") == null) {
			throw new ResourceException("短信场景必填");
		}
		if (stringValue(merged.get("scene_id")).isEmpty()) {
			throw new ResourceException("短信场景必填");
		}
		requireNonEmptyTrimmed(merged, "related_sign_name", "关联签名必填");
	}

	private static void requireNonEmptyTrimmed(Map<String, Object> merged, String key, String message) {
		if (!merged.containsKey(key)) {
			throw new ResourceException(message);
		}
		Object v = merged.get(key);
		if (v == null) {
			throw new ResourceException(message);
		}
		if (stringValue(v).isEmpty()) {
			throw new ResourceException(message);
		}
	}

	private static int parseTemplateType(Object v) {
		if (v instanceof Boolean) {
			throw new ResourceException("模板类型有误");
		}
		if (v instanceof Integer i) {
			return checkTemplateTypeRange(i);
		}
		if (v instanceof Long l) {
			if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE) {
				throw new ResourceException("模板类型有误");
			}
			return checkTemplateTypeRange(l.intValue());
		}
		if (v instanceof Byte b) {
			return checkTemplateTypeRange(b.intValue());
		}
		if (v instanceof Short s) {
			return checkTemplateTypeRange(s.intValue());
		}
		if (v instanceof Number n) {
			double d = n.doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d) || d != Math.rint(d)) {
				throw new ResourceException("模板类型有误");
			}
			if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE) {
				throw new ResourceException("模板类型有误");
			}
			return checkTemplateTypeRange((int) d);
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new ResourceException("模板类型有误");
			}
			if (t.indexOf('.') >= 0 || t.indexOf('e') >= 0 || t.indexOf('E') >= 0) {
				throw new ResourceException("模板类型有误");
			}
			int parsed;
			try {
				parsed = Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new ResourceException("模板类型有误");
			}
			return checkTemplateTypeRange(parsed);
		}
		throw new ResourceException("模板类型有误");
	}

	private static int checkTemplateTypeRange(int n) {
		if (n < 0 || n > 2) {
			throw new ResourceException("模板类型有误");
		}
		return n;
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

	private static String stringValue(Object o) {
		if (o == null) {
			return "";
		}
		if (o instanceof String s) {
			return s.trim();
		}
		return String.valueOf(o).trim();
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	/**
	 * Resolves page size for template list: only {@code pageSize} (default 10) is recognized.
	 * {@code pagSize} / {@code page_size} are ignored for backward compatibility.
	 */
	private static int resolveTemplateListPageSize(HttpServletRequest request) {
		var pm = request.getParameterMap();
		if (pm.containsKey("pageSize")) {
			return parsePositiveIntOrDefault(request.getParameter("pageSize"), 10);
		}
		return 10;
	}

	private static int parsePositiveIntOrDefault(String raw, int def) {
		if (raw == null) {
			return def;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			return v > 0 ? v : def;
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int parsePageRawForTaskList(String p) {
		if (p == null) {
			return 1;
		}
		try {
			return Integer.parseInt(p.trim());
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static void applyTemplateNameToTemplateListQuery(HttpServletRequest request, TemplateListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("template_name")) {
			q.setTemplateNameContainsActive(false);
			return;
		}
		String raw = request.getParameter("template_name");
		if (raw == null || !StringUtils.hasText(raw) || "0".equals(raw.trim())) {
			q.setTemplateNameContainsActive(false);
			return;
		}
		q.setTemplateNameContainsActive(true);
		q.setTemplateNameContains(raw);
	}

	private static void applyTemplateTypeToTemplateListQuery(HttpServletRequest request, TemplateListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("template_type")) {
			q.setTemplateTypeFilterActive(false);
			return;
		}
		String raw = request.getParameter("template_type");
		if (raw == null || !StringUtils.hasText(raw) || "0".equals(raw.trim())) {
			q.setTemplateTypeFilterActive(false);
			return;
		}
		q.setTemplateTypeFilterActive(true);
		q.setTemplateTypeRaw(raw.trim());
	}

	private static void applySceneIdToTemplateListQuery(HttpServletRequest request, TemplateListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("scene_id")) {
			q.setSceneIdFilterActive(false);
			return;
		}
		String raw = request.getParameter("scene_id");
		if (raw == null || !StringUtils.hasText(raw) || "0".equals(raw.trim())) {
			q.setSceneIdFilterActive(false);
			return;
		}
		int coerced;
		try {
			coerced = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			q.setSceneIdFilterActive(false);
			return;
		}
		if (coerced <= 0) {
			q.setSceneIdFilterActive(false);
			return;
		}
		q.setSceneIdFilterActive(true);
		q.setSceneIdInt(coerced);
	}

	private static int parseRequiredIntField(Map<String, Object> merged, String key, String message) {
		if (!merged.containsKey(key)) {
			throw new BadRequestException(message);
		}
		Object v = merged.get(key);
		if (v == null) {
			throw new BadRequestException(message);
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			throw new BadRequestException(message);
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(message);
		}
	}

	private static int parseRequiredMinInt(
			Map<String, Object> merged, String key, int min, String emptyMessage, String belowMinMessage) {
		int v = parseRequiredIntField(merged, key, emptyMessage);
		if (v < min) {
			throw new BadRequestException(belowMinMessage);
		}
		return v;
	}
}
