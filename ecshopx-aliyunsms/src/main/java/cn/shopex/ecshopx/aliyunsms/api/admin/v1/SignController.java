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
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignAddBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignModifyBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsSignWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsShopRoutePermissionService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSignDeleteService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSignInfoService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSignListService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSignListService.SignListQuery;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsSignWriteService;
import cn.shopex.ecshopx.common.dispatch.AliyunsmsSyncSmsSignsJobDispatchPublisher;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminFlexibleInputMerge;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminSignInfoQueryId;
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

@Tag(name = "Aliyunsms 短信签名（管理端）", description = "短信签名的列表/详情/新增/修改/删除与云端同步")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		notFound = true
)
@RestController("aliyunsmsSignAdminV1")
@RequestMapping("/api/v1/aliyunsms")
public class SignController {

	private final CompanysActivationService companysActivationService;
	private final AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService;
	private final AliyunsmsSignWriteService aliyunsmsSignWriteService;
	private final AliyunsmsSignInfoService aliyunsmsSignInfoService;
	private final AliyunsmsSignListService aliyunsmsSignListService;
	private final AliyunsmsSignDeleteService aliyunsmsSignDeleteService;
	private final AliyunsmsSyncSmsSignsJobDispatchPublisher aliyunsmsSyncSmsSignsJobDispatchPublisher;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public SignController(
			CompanysActivationService companysActivationService,
			AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService,
			AliyunsmsSignWriteService aliyunsmsSignWriteService,
			AliyunsmsSignInfoService aliyunsmsSignInfoService,
			AliyunsmsSignListService aliyunsmsSignListService,
			AliyunsmsSignDeleteService aliyunsmsSignDeleteService,
			AliyunsmsSyncSmsSignsJobDispatchPublisher aliyunsmsSyncSmsSignsJobDispatchPublisher,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.aliyunsmsShopRoutePermissionService = aliyunsmsShopRoutePermissionService;
		this.aliyunsmsSignWriteService = aliyunsmsSignWriteService;
		this.aliyunsmsSignInfoService = aliyunsmsSignInfoService;
		this.aliyunsmsSignListService = aliyunsmsSignListService;
		this.aliyunsmsSignDeleteService = aliyunsmsSignDeleteService;
		this.aliyunsmsSyncSmsSignsJobDispatchPublisher = aliyunsmsSyncSmsSignsJobDispatchPublisher;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "aliyunsms.sign.getList",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.sign.getList（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 分页容错：page 缺省/非法/≤0 按 1；pageSize 优先于 page_size，非法/≤0 按 10，无上限。"
							+ " status 键出现即精确过滤（0 审核中/1 审核通过/2 审核失败）；"
							+ "sign_name 键出现且非空非\"0\"才启用模糊过滤——多语言locale（country_code 归一 zh-CN/en-CN/ar-SA）"
							+ "下先按译文库 sign_name LIKE 收敛 id 集合，译文命中为空或库异常时回退主表 LIKE（% _ \\ 转义）。"
							+ " 行 8 固定键（created 倒序；reason 原样含空串）+ 条件多语言覆盖与 {字段}_lang 单键对象"
							+ "（译文库 outside_item_multi_lang_mod_lang_{标签}，空/\"0\" 忽略，异常静默）。只读无副作用。"
							+ " 分页参数 Integer 绑定，非数字触发类型不匹配 → HTTP 400 plain {code:400,msg:参数类型错误: {参数名}}。",
			operationId = "aliyunsms.sign.getList",
			parameters =
					@Parameter(
							name = "country_code",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description = "语言切片（空白按 zh-CN；下划线转连字符；仅 zh-CN/en-CN/ar-SA 生效，其余忽略多语言）",
							example = "zh-CN"))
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
													AliyunsmsSignListSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（含 zh-CN 多语言覆盖键）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"compan"
																+ "y_id\":1,\"sign_name\":\"示例签名\",\"sign_source\":\"0\",\"remark\":\"用于会员注册验证码短信\",\"reason"
																+ "\":\"\",\"status\":\"1\",\"created\":1700000000,\"sign_name_lang\":{\"zh-CN\":\"示例签名\"},\""
																+ "remark_lang\":{\"zh-CN\":\"用于会员注册验证码短信\"}}]}}"),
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
						"分页参数类型不匹配（page/pageSize/page_size 绑定 Integer，非数字由 Spring 抛出）："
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.getList】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.getList")
	@GetMapping(value = "/sign/list", name = "aliyunsms.sign.getList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（容错：缺省/非法/≤0 按 1；非数字触发类型不匹配 HTTP 400）", example = "1")
					@RequestParam(value = "page", required = false) Integer pageIgnored,
			@Parameter(description = "每页条数（优先于 page_size；容错缺省/非法/≤0 按 10，无上限）", example = "10")
					@RequestParam(value = "pageSize", required = false) Integer pageSizeIgnored,
			@Parameter(description = "每页条数（下划线别名；仅 pageSize 键未出现时生效）", example = "10")
					@RequestParam(value = "page_size", required = false) Integer pageSizeUnderscoreIgnored,
			@Parameter(
							description = "签名名模糊过滤（键出现且非空非\"0\"才生效；多语言 locale 下优先译文库收敛，空命中/异常回退主表 LIKE）",
							example = "示例")
					@RequestParam(value = "sign_name", required = false) String signNameIgnored,
			@Parameter(description = "审核状态（键出现即精确过滤）：0 审核中 / 1 审核通过 / 2 审核失败", example = "1")
					@RequestParam(value = "status", required = false) String statusIgnored) {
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
		aliyunsmsShopRoutePermissionService.assertSignGetList(user);

		SignListQuery q = new SignListQuery();
		q.setPage(parsePage(request.getParameter("page")));
		q.setPageSize(resolvePageSize(request));
		applySignNameToQuery(request, q);
		var pm = request.getParameterMap();
		q.setStatusKeyPresent(pm.containsKey("status"));
		q.setStatusValue(request.getParameter("status"));

		Map<String, Object> data = aliyunsmsSignListService.getList(companyId, q, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "aliyunsms.sign.getInfo",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.sign.getInfo（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 query id（取最后非空 trim 值）：缺失/空/非整数 → data=[]（成功空数组，不报错）；"
							+ "查无/跨公司（ECX-10932）同样 data=[]。"
							+ " 命中为 13 键：third_party 转字符串 \"true\"/\"false\"，reason 空串归 null。"
							+ " country_code 多语言：空白按 zh-CN，下划线转连字符，仅 zh-CN/en-CN/ar-SA（忽略大小写）生效——"
							+ "从 outside_item_multi_lang_mod_lang_{标签去连字符} 表取 sign_name/remark/reason 译文覆盖主值，"
							+ "并追加 {字段}_lang 单键对象（译文空/\"0\" 不覆盖不追加；reason 空串译文归 null）；"
							+ "表缺失/查询异常静默忽略。只读无副作用。",
			operationId = "aliyunsms.sign.getInfo",
			parameters = {
				@Parameter(
						name = "id",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "签名 id（取最后一个非空 trim 值；缺失/空/非整数返回 data=[]）",
						required = true,
						example = "1"),
				@Parameter(
						name = "country_code",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语言切片（空白按 zh-CN；下划线转连字符；仅 zh-CN/en-CN/ar-SA 生效，其余忽略）",
						example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=签名详情（13 键 + 条件多语言键）或空数组 []；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsSignInfoSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（含 zh-CN 多语言覆盖键）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"sign_name\":\"示例签名"
																+ "\",\"sign_source\":\"0\",\"remark\":\"用于会员注册验证码短信\",\"sign_file\":null,\"delegate_file\":n"
																+ "ull,\"status\":\"1\",\"reason\":null,\"third_party\":\"false\",\"qualification_id\":\"1\","
																+ "\"created\":1700000000,\"updated\":1700000000,\"sign_name_lang\":{\"zh-CN\":\"示例签名\"},\"re"
																+ "mark_lang\":{\"zh-CN\":\"用于会员注册验证码短信\"}}}"),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.getInfo】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.getInfo")
	@GetMapping(value = "/sign/info", name = "aliyunsms.sign.getInfo")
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
		aliyunsmsShopRoutePermissionService.assertSignGetInfo(user);

		Optional<Long> idOpt = AliyunsmsAdminSignInfoQueryId.resolveSignInfoPrimaryKey(request);
		Long id = idOpt.orElse(null);
			Map<String, Object> data = aliyunsmsSignInfoService.getInfo(companyId, id, request);
		if (data.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "新增签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.sign.add（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 7 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。校验：sign_name 必填且码点 2~12；remark 必填 ≤200；"
							+ "sign_source 整数 0~5（布尔/小数/科学计数法拒绝）；third_party 仅字符串 \"true\"/\"false\"；"
							+ "qualification_id 必填；本公司重名报「签名不能重复」。"
							+ " 副作用：**同步** dispatch ADD_SMS_SIGN_JOB 向阿里云申请签名（第三方调用，失败即整体报错）；"
							+ "插入 sign 行（status=0 审核中、reason 空、third_party 归一 0/1，文件路径可选写入）；"
							+ "写操作员日志（失败静默忽略）。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.sign.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "签名申请字段（JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsSignAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-sign",
															summary = "自用签名申请",
															value =
																	"{\"sign_name\":\"示例签名\",\"sign_source\":0,"
																			+ "\"remark\":\"用于会员注册验证码短信\",\"third_party\":\"false\","
																			+ "\"qualification_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/重名/云端申请失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsSignWriteSuccessEnvelopeDoc.class,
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
											summary = "签名名称缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"签名名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name-length",
											summary = "名称长度非法",
											value = "{\"data\":{\"message\":\"签名有效长度2-12个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-source",
											summary = "签名来源非法",
											value = "{\"data\":{\"message\":\"签名来源有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-third-party",
											summary = "签名用途非字符串 true/false",
											value = "{\"data\":{\"message\":\"签名用途必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "本公司重名",
											value = "{\"data\":{\"message\":\"签名不能重复\",\"status_code\":422}}"),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.add】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.add")
	@PostMapping(value = "/sign/add", name = "新增签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> addSign(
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
		aliyunsmsShopRoutePermissionService.assertSignAdd(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);
		validateAddSignMerged(merged);

		String signName = stringValue(merged.get("sign_name"));
		int signNameCp = signName.codePointCount(0, signName.length());
		if (signNameCp < 2 || signNameCp > 12) {
			throw new ResourceException("签名有效长度2-12个字符");
		}
		String remark = stringValue(merged.get("remark"));
		if (remark.codePointCount(0, remark.length()) > 200) {
			throw new ResourceException("申请说明长度不超过200个字符");
		}
		int signSource = parseSignSource(merged.get("sign_source"));
		boolean thirdParty = parseThirdPartyStrict(merged.get("third_party"));
		String qualificationId = stringValue(merged.get("qualification_id"));
		String signFile = optionalTrimmedPath(merged, "sign_file");
		String delegateFile = optionalTrimmedPath(merged, "delegate_file");

		aliyunsmsSignWriteService.addSign(
				companyId, signName, signSource, remark, thirdParty, qualificationId, signFile, delegateFile);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/sign/add");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "新增签名");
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
			summary = "修改签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.sign.modify（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 8 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。"
							+ " 定位：仅本公司 status=2（审核失败）签名可改，查无报「未审核通过的签名才能修改」"
							+ "（文案与条件相反，按代码原样）；id truthy（非 null/0/\"0\"/空串/false）按 id 定位，"
							+ "falsy 先按 sign_name 重名检查（命中「签名不能重复」）再按 id 数字化定位；"
							+ "sign_name 键必填（「缺少必填字段: sign_name」）但不更新名称。"
							+ " 校验：sign_source 整数 0~5、remark 必填 ≤200、third_party 仅字符串 true/false、qualification_id 必填。"
							+ " 副作用：更新 sign 行（status 重置 0 重新审核，名称不变，文件可选更新；0 行「未查询到更新数据」）；"
							+ "**异步** dispatch MODIFY_SMS_SIGN_JOB（Redis sms 队列）向阿里云重新申请；"
							+ "写操作员日志（失败静默忽略）。成功 data 固定 {status:true}。失败 HTTP 200 + 422。",
			operationId = "aliyunsms.sign.modify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "签名修改字段（JSON 时 query/form 合并 body 优先，否则仅 body；仅审核失败签名可改）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsSignModifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "modify-sign",
															summary = "重新提交审核失败签名",
															value =
																	"{\"id\":1,\"sign_name\":\"示例签名\",\"sign_source\":0,"
																			+ "\"remark\":\"用于会员注册验证码短信\",\"third_party\":\"false\","
																			+ "\"qualification_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/定位/重名）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsSignWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（重置审核中，云端任务已异步投递）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-sign-name",
											summary = "sign_name 键缺失/空（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: sign_name\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "非审核失败签名（文案按代码原样）",
											value = "{\"data\":{\"message\":\"未审核通过的签名才能修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "id falsy 时重名",
											value = "{\"data\":{\"message\":\"签名不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-source",
											summary = "签名来源非法",
											value = "{\"data\":{\"message\":\"签名来源有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "更新 0 行",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.modify】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.modify")
	@PostMapping(value = "/sign/modify", name = "修改签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> modifySign(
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
		aliyunsmsShopRoutePermissionService.assertSignModify(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);
		validateModifySignMerged(merged);

		int signSource = parseSignSource(merged.get("sign_source"));
		String remark = stringValue(merged.get("remark"));
		if (remark.codePointCount(0, remark.length()) > 200) {
			throw new ResourceException("申请说明长度不超过200个字符");
		}
		boolean thirdParty = parseThirdPartyStrict(merged.get("third_party"));
		String qualificationId = stringValue(merged.get("qualification_id"));
		String signFile = optionalTrimmedPath(merged, "sign_file");
		String delegateFile = optionalTrimmedPath(merged, "delegate_file");

		aliyunsmsSignWriteService.modifySign(
				companyId,
				merged.get("id"),
				merged.containsKey("sign_name"),
				merged.get("sign_name"),
				signSource,
				remark,
				thirdParty,
				qualificationId,
				signFile,
				delegateFile);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/sign/modify");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "修改签名");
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
			summary = "删除签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.sign.delete（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 路径 id：空/空白/\"0\" 报「id必填」；非数字按哨兵值查无 → 幂等成功。"
							+ " 门槛：本公司查无直接成功（幂等）；status=0 审核中报「不支持删除正在审核中的签名」；"
							+ "被场景实例引用报「不能删除已关联短信场景的模板」；被等待中（status=1）群发任务引用报"
							+ "「不能删除关联群发任务的模板」。"
							+ " 副作用：删除本地 sign 行；**异步** dispatch DELETE_SMS_SIGN_JOB（Redis sms 队列）"
							+ "向阿里云删除签名；写操作员日志（URI 含 id，失败静默忽略）。"
							+ " 成功 data 固定 {status:true}。业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.sign.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（含查无/非数字 id 的幂等成功）；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（id/删除门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsSignWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（云端删除任务已异步投递）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 空/0（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auditing",
											summary = "审核中不可删",
											value = "{\"data\":{\"message\":\"不支持删除正在审核中的签名\",\"status_code\":422}}"),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.delete】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.delete")
	@DeleteMapping(value = "/sign/delete/{id}", name = "删除签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteSign(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "签名 id（路径参数；空/空白/\"0\" 报「id必填」；非数字按哨兵查无幂等成功）",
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
		aliyunsmsShopRoutePermissionService.assertSignDelete(user);

		long signId = parseRequiredSignDeleteId(id);
		aliyunsmsSignDeleteService.deleteSign(companyId, signId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/sign/delete/" + signId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", signId)));
		} catch (Exception e) {
			logCtx.put("params", Map.of("id", signId).toString());
		}
		logCtx.put("operator_name", "删除签名");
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
			summary = "同步签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "无业务入参。company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」，"
							+ "均 HTTP 200 + data.status_code=403。**本方法不做菜单权限校验**（仅 @Activated 路由权限）。"
							+ " 副作用：异步 dispatch SYNC_SMS_SIGNS_JOB（Redis 默认队列）从阿里云拉取签名审核结果同步本地。"
							+ "无操作员日志。成功 data 固定 {status:true,message:\"同步任务已提交\"}。",
			operationId = "aliyunsms.sign.sync")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true,message:同步任务已提交}；"
								+ "未激活也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsSignSyncSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步任务受理成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"message\":\"同步任务已提交\"}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "company_id 缺失/≤0（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-disabled",
											summary = "公司查无/禁用",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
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
								+ "（NON_NULL，data 省略）。控制器 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.sign.sync】\"}"))),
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
	@Activated(routeAlias = "aliyunsms.sign.sync")
	@PostMapping(value = "/sign/sync", name = "同步签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncSign(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyObj = ud.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsSyncSmsSignsJobDispatchPublisher.publish(companyId);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE, "message", "同步任务已提交")));
	}

	private static long parseRequiredSignDeleteId(String id) {
		if (id == null) {
			throw new ResourceException("id必填");
		}
		String t = id.trim();
		if (t.isEmpty()) {
			throw new ResourceException("id必填");
		}
		if ("0".equals(t)) {
			throw new ResourceException("id必填");
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return Long.MIN_VALUE;
		}
	}

	private static void validateAddSignMerged(Map<String, Object> merged) {
		requireNonEmptyTrimmed(merged, "sign_name", "签名名称必填");
		requireSignSourceKeyPresent(merged);
		requireNonEmptyTrimmed(merged, "remark", "申请说明必填");
		requireThirdPartyStringIn(merged);
		requireNonEmptyTrimmed(merged, "qualification_id", "资质ID必填");
	}

	private static void validateModifySignMerged(Map<String, Object> merged) {
		requireSignSourceKeyPresent(merged);
		requireNonEmptyTrimmed(merged, "remark", "申请说明必填");
		requireThirdPartyStringIn(merged);
		requireNonEmptyTrimmed(merged, "qualification_id", "资质ID必填");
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

	private static void requireSignSourceKeyPresent(Map<String, Object> merged) {
		if (!merged.containsKey("sign_source") || merged.get("sign_source") == null) {
			throw new ResourceException("签名来源有误");
		}
	}

	private static void requireThirdPartyStringIn(Map<String, Object> merged) {
		if (!merged.containsKey("third_party") || merged.get("third_party") == null) {
			throw new ResourceException("签名用途必填");
		}
		Object v = merged.get("third_party");
		if (!(v instanceof String s)) {
			throw new ResourceException("签名用途必填");
		}
		if (!"true".equals(s) && !"false".equals(s)) {
			throw new ResourceException("签名用途必填");
		}
	}

	private static boolean parseThirdPartyStrict(Object v) {
		String s = (String) v;
		return "true".equalsIgnoreCase(s);
	}

	private static int parseSignSource(Object v) {
		if (v instanceof Boolean) {
			throw new ResourceException("签名来源有误");
		}
		if (v instanceof Integer i) {
			return checkSignSourceRange(i);
		}
		if (v instanceof Long l) {
			if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE) {
				throw new ResourceException("签名来源有误");
			}
			return checkSignSourceRange(l.intValue());
		}
		if (v instanceof Byte b) {
			return checkSignSourceRange(b.intValue());
		}
		if (v instanceof Short s) {
			return checkSignSourceRange(s.intValue());
		}
		if (v instanceof Number n) {
			double d = n.doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d) || d != Math.rint(d)) {
				throw new ResourceException("签名来源有误");
			}
			if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE) {
				throw new ResourceException("签名来源有误");
			}
			return checkSignSourceRange((int) d);
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new ResourceException("签名来源有误");
			}
			if (t.indexOf('.') >= 0 || t.indexOf('e') >= 0 || t.indexOf('E') >= 0) {
				throw new ResourceException("签名来源有误");
			}
			int parsed;
			try {
				parsed = Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new ResourceException("签名来源有误");
			}
			return checkSignSourceRange(parsed);
		}
		throw new ResourceException("签名来源有误");
	}

	private static int checkSignSourceRange(int n) {
		if (n < 0 || n > 5) {
			throw new ResourceException("签名来源有误");
		}
		return n;
	}

	private static String optionalTrimmedPath(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key)) {
			return null;
		}
		Object v = merged.get(key);
		if (v == null) {
			return null;
		}
		String s = stringValue(v);
		return s.isEmpty() ? null : s;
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

	private static void applySignNameToQuery(HttpServletRequest request, SignListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("sign_name")) {
			q.setSignNameFilterActive(false);
			return;
		}
		String raw = request.getParameter("sign_name");
		if (raw == null || raw.isEmpty() || "0".equals(raw)) {
			q.setSignNameFilterActive(false);
			return;
		}
		q.setSignNameFilterActive(true);
		q.setSignNameContains(raw);
	}

	private static int resolvePageSize(HttpServletRequest request) {
		var pm = request.getParameterMap();
		if (pm.containsKey("pageSize")) {
			return parsePositiveIntOrDefault(request.getParameter("pageSize"), 10);
		}
		if (pm.containsKey("page_size")) {
			return parsePositiveIntOrDefault(request.getParameter("page_size"), 10);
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

	private static int parsePage(String p) {
		if (p == null) {
			return 1;
		}
		try {
			int v = Integer.parseInt(p.trim());
			return v > 0 ? v : 1;
		} catch (NumberFormatException e) {
			return 1;
		}
	}
}
