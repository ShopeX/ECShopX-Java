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

package cn.shopex.ecshopx.form.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptCreateBodyDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptCreatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptUpdateBodyDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptUpdatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormTranscriptUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.service.FormRoutePermissionService;
import cn.shopex.ecshopx.form.service.TranscriptCreateService;
import cn.shopex.ecshopx.form.service.TranscriptDeleteService;
import cn.shopex.ecshopx.form.service.TranscriptGetService;
import cn.shopex.ecshopx.form.service.TranscriptUpdateService;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "管理端-成绩单", description = "成绩单配置创建/详情/更新/删除（form transcripts）")
@RestController("formTranscriptsAdminV1")
@RequestMapping("/api/v1")
public class TranscriptsController {

	private final CompanysActivationService companysActivationService;
	private final FormRoutePermissionService formRoutePermissionService;
	private final TranscriptCreateService transcriptCreateService;
	private final TranscriptGetService transcriptGetService;
	private final TranscriptUpdateService transcriptUpdateService;
	private final TranscriptDeleteService transcriptDeleteService;

	public TranscriptsController(
			CompanysActivationService companysActivationService,
			FormRoutePermissionService formRoutePermissionService,
			TranscriptCreateService transcriptCreateService,
			TranscriptGetService transcriptGetService,
			TranscriptUpdateService transcriptUpdateService,
			TranscriptDeleteService transcriptDeleteService) {
		this.companysActivationService = companysActivationService;
		this.formRoutePermissionService = formRoutePermissionService;
		this.transcriptCreateService = transcriptCreateService;
		this.transcriptGetService = transcriptGetService;
		this.transcriptUpdateService = transcriptUpdateService;
		this.transcriptDeleteService = transcriptDeleteService;
	}

	@Operation(
			summary = "创建成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内再校验 JWT 属性：缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → **真实 HTTP 401** 标准 ApiResult {code:401,msg}）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertTranscriptCreate → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → **HTTP 仍 200** + data.status_code=403；salesperson_workwechat 来源与 admin 豁免）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query/form + body 合并（body 覆盖），非 JSON 时取 form 映射。"
							+ "transcript_name/template_name 必填非空白，否则 BadRequestException「成绩单名称必填！」/「模板必填」"
							+ "（类级 badRequest=NONE → **真实 HTTP 400** 标准 ApiResult {code:400,msg}；代码嵌入码 411 被忽略）。"
							+ "transcript_status 可选（未设/null → \"\"；Boolean/Number 归一 on/\"\"；其余原样）；evaluateItems 可选非空数组"
							+ "（行须含 prop_name，否则跳过；prop_unit 缺省 \"\"；同成绩单 prop_name 重复 → 200+422「考评项目名称不能重复！」）。"
							+ "company_id 由 JWT 注入并覆盖请求值。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键 transcript_id/transcript_name/company_id/template_name/"
							+ "transcript_status（归一 false/true/原样字符串）/created/updated（Unix 秒）/evaluate_items（入库行数组，未传 → []）。"
							+ "副作用（事务）：INSERT transcripts + 逐行 INSERT transcript_properties。"
							+ "@Activated(transcript.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "transcript.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建成绩单入参（@FlexibleBody；transcript_name/template_name 必填；transcript_status/evaluateItems 可选；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = FormTranscriptCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"transcript_name\":\"期末成绩单\",\"template_name\":\"default\","
																			+ "\"transcript_status\":\"on\","
																			+ "\"evaluateItems\":[{\"prop_name\":\"语文\",\"prop_unit\":\"分\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（含 evaluate_items）。"
								+ "部分失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（考评项目名称不能重复！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormTranscriptCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormTranscriptCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 恒 8 键，含考评项目行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"transcript_id\":1,\"transcript_name\":\"期末成绩单\","
															+ "\"company_id\":1,\"template_name\":\"default\",\"transcript_status\":true,"
															+ "\"created\":1764500000,\"updated\":1764500000,"
															+ "\"evaluate_items\":[{\"prop_id\":1,\"transcript_id\":1,\"company_id\":1,"
															+ "\"prop_name\":\"语文\",\"prop_unit\":\"分\"}]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活/禁用（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "考评项目名称重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"考评项目名称不能重复！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【transcript.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（类级 badRequest=NONE）：transcript_name/template_name 缺失/空白 → 标准 ApiResult（无 data），"
								+ "msg=「成绩单名称必填！」/「模板必填」（代码嵌入码 411 被忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-name",
											value = "{\"code\":400,\"msg\":\"成绩单名称必填！\"}"),
									@ExampleObject(
											name = "fail-template",
											value = "{\"code\":400,\"msg\":\"模板必填\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → 标准 ApiResult {code:401,msg}，无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptCreatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "transcript.create")
	@PostMapping(value = "/transcript", name = "创建成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTranscript(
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
		formRoutePermissionService.assertTranscriptCreate(user);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("company_id", companyId);

		if (!isNonBlankParam(merged.get("transcript_name"))) {
			throw new BadRequestException("成绩单名称必填！", 411);
		}
		if (!isNonBlankParam(merged.get("template_name"))) {
			throw new BadRequestException("模板必填", 411);
		}

		Map<String, Object> result = transcriptCreateService.create(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static boolean isNonBlankParam(Object v) {
		if (v == null) {
			return false;
		}
		String s = String.valueOf(v);
		return StringUtils.hasText(s);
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

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	@Operation(
			summary = "获取成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内再校验 JWT 属性：缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → **真实 HTTP 401** 标准 ApiResult {code:401,msg}）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertTranscriptDetail → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → **HTTP 仍 200** + data.status_code=403）。"
							+ "path 参数 transcript_id：空白/非数字 → BadRequestException「transcript_id 无效」（类级 badRequest=NONE → **真实 HTTP 400** {code:400,msg}）。"
							+ "按 company_id + transcript_id 查主行，不存在 → ResourceException「transcriptId为{X}的成绩单不存在」（200+422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键 transcript_id/transcript_name/company_id/template_name/"
							+ "transcript_status（**库内原始字符串** \"\"/\"on\"/其它，不做布尔归一）/created/updated（Unix 秒）/"
							+ "**indicators**（考评项目行数组：prop_id/transcript_id/company_id/prop_name/prop_unit，null 单位 → \"\"；无项目 → []）。"
							+ "副作用：无（只读查询 transcripts 与 transcript_properties）。"
							+ "@Activated(transcript.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "transcript.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（含 indicators 数组）。"
								+ "部分失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（transcriptId为{X}的成绩单不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormTranscriptGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormTranscriptGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（data 恒 8 键，indicators 为考评项目行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"transcript_id\":1,\"transcript_name\":\"期末成绩单\","
															+ "\"company_id\":1,\"template_name\":\"default\",\"transcript_status\":\"on\","
															+ "\"created\":1764500000,\"updated\":1764500000,"
															+ "\"indicators\":[{\"prop_id\":1,\"transcript_id\":1,\"company_id\":1,"
															+ "\"prop_name\":\"语文\",\"prop_unit\":\"分\"}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "成绩单不存在/跨租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"transcriptId为1的成绩单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活/禁用（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【transcript.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（类级 badRequest=NONE）：transcript_id 空白/非数字 → 标准 ApiResult（无 data），msg=「transcript_id 无效」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-id",
												value = "{\"code\":400,\"msg\":\"transcript_id 无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → 标准 ApiResult {code:401,msg}，无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "transcript.detail")
	@GetMapping(value = "/transcript/{transcript_id}", name = "获取成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTranscript(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "成绩单主键 ID（必填；trim 后须可解析为 long，否则真实 HTTP 400「transcript_id 无效」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("transcript_id") String transcriptIdPath) {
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
		formRoutePermissionService.assertTranscriptDetail(user);

		long transcriptId = parseTranscriptId(transcriptIdPath);
		Map<String, Object> result = transcriptGetService.getInfo(companyId, transcriptId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "更新成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内再校验 JWT 属性：缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → **真实 HTTP 401** 标准 ApiResult {code:401,msg}）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertTranscriptUpdate → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → **HTTP 仍 200** + data.status_code=403）。"
							+ "path 参数 transcript_id：空白/非数字 → 真实 HTTP 400「transcript_id 无效」（类级 badRequest=NONE）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：JSON 时 query/form + body 合并（body 覆盖），非 JSON 取 form 映射；"
							+ "company_id/transcript_id 由 JWT/path 注入覆盖。"
							+ "主行不存在 → 422「transcriptId为{X}的成绩单不存在」；跨租户 → 422「无权访问该成绩单」（ECX-10912）。"
							+ "PATCH 差量：transcript_name/template_name 键存在且非 null 才更新；**transcript_status 未设/null → 存 \"off\"**（与 create 的 \"\" 不同）。"
							+ "**evaluateItems 实际必填**（缺失/null → 真实 400「缺少 evaluateItems，无法更新考评项」；非数组 → 「evaluateItems 须为数组」）；"
							+ "行差量同步：truthy prop_id → 按 company+transcript+prop_id 定位更新（不存在 → 422「propid为{X}的属性不存在」，ECX-10875 防跨租户抢绑；"
							+ "非数字 → 真实 400「prop_id 格式无效」）；无 prop_id → prop_name 必需（缺失整行跳过）新增；旧属性不在新列表 → 删除；"
							+ "prop_name 重复 → 422「考评项目名称不能重复！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（transcript_status 原始字符串；updated 刷新；"
							+ "evaluate_items 为同步后保留/新增/更新的行，全删 → []）。"
							+ "副作用（事务）：UPDATE transcripts + DELETE/UPDATE/INSERT transcript_properties 差量同步。"
							+ "@Activated(transcript.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "transcript.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新成绩单入参（@FlexibleBody；evaluateItems 实际必填；transcript_name/template_name/transcript_status 可选差量；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = FormTranscriptUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"transcript_name\":\"期末成绩单\",\"transcript_status\":\"on\","
																			+ "\"evaluateItems\":[{\"prop_id\":1,\"prop_name\":\"语文\",\"prop_unit\":\"分\"},"
																			+ "{\"prop_name\":\"数学\",\"prop_unit\":\"分\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（含差量同步后的 evaluate_items）。"
								+ "部分失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（transcriptId为{X}的成绩单不存在 / 无权访问该成绩单 /"
								+ " propid为{X}的属性不存在 / 考评项目名称不能重复！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormTranscriptUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormTranscriptUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 恒 8 键，evaluate_items 为同步后行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"transcript_id\":1,\"transcript_name\":\"期末成绩单\","
															+ "\"company_id\":1,\"template_name\":\"default\",\"transcript_status\":\"on\","
															+ "\"created\":1764500000,\"updated\":1764500100,"
															+ "\"evaluate_items\":[{\"prop_id\":1,\"transcript_id\":1,\"company_id\":1,"
															+ "\"prop_name\":\"语文\",\"prop_unit\":\"分\"},{\"prop_id\":2,\"transcript_id\":1,"
															+ "\"company_id\":1,\"prop_name\":\"数学\",\"prop_unit\":\"分\"}]}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨租户访问（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该成绩单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-prop-not-found",
											summary = "prop_id 不属本成绩单（嵌入 422）",
											value = "{\"data\":{\"message\":\"propid为99的属性不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "考评项目名称重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"考评项目名称不能重复！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【transcript.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（类级 badRequest=NONE）：标准 ApiResult（无 data）——transcript_id 无效 /"
								+ " 缺少 evaluateItems，无法更新考评项 / evaluateItems 须为数组 / prop_id 格式无效。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptUpdatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-missing-items",
											value = "{\"code\":400,\"msg\":\"缺少 evaluateItems，无法更新考评项\"}"),
									@ExampleObject(
											name = "fail-prop-id",
											value = "{\"code\":400,\"msg\":\"prop_id 格式无效\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → 标准 ApiResult {code:401,msg}，无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptUpdatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "transcript.update")
	@PatchMapping(value = "/transcript/{transcript_id}", name = "更新成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTranscript(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "成绩单主键 ID（必填；trim 后须可解析为 long，否则真实 HTTP 400「transcript_id 无效」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("transcript_id") String transcriptIdPath,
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
		formRoutePermissionService.assertTranscriptUpdate(user);

		long transcriptId = parseTranscriptId(transcriptIdPath);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("company_id", companyId);
		merged.put("transcript_id", transcriptId);

		Map<String, Object> result = transcriptUpdateService.update(companyId, transcriptId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static long parseTranscriptId(String transcriptIdPath) {
		if (!StringUtils.hasText(transcriptIdPath)) {
			throw new BadRequestException("transcript_id 无效");
		}
		try {
			return Long.parseLong(transcriptIdPath.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("transcript_id 无效");
		}
	}

	@Operation(
			summary = "删除成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内再校验 JWT 属性：缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → **真实 HTTP 401** 标准 ApiResult {code:401,msg}）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertTranscriptDelete → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → **HTTP 仍 200** + data.status_code=403）。"
							+ "path 参数 transcript_id：空白/非数字 → BadRequestException「transcript_id 无效」（类级 badRequest=NONE → **真实 HTTP 400** {code:400,msg}）。"
							+ "按 company_id + transcript_id 查主行，不存在 → ResourceException「transcriptId为{X}的成绩单不存在」（200+422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（boolean）= **考评项目子行删除数 >0**"
							+ "（无子行的成绩单删除成功亦返回 false，仍 code=200）。"
							+ "副作用（事务）：先 DELETE transcript_properties 子行，再 DELETE transcripts 主行。"
							+ "@Activated(transcript.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "transcript.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（子行删除数 >0 → true；无子行亦成功但 false）。"
								+ "部分失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（transcriptId为{X}的成绩单不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormTranscriptDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormTranscriptDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（含考评项目子行，status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-no-children",
											summary = "无子行的成绩单删除成功（status=false，仍 code=200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "成绩单不存在/跨租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"transcriptId为1的成绩单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活/禁用（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【transcript.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（类级 badRequest=NONE）：transcript_id 空白/非数字 → 标准 ApiResult（无 data），msg=「transcript_id 无效」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-id",
												value = "{\"code\":400,\"msg\":\"transcript_id 无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=false → 标准 ApiResult {code:401,msg}，无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = FormTranscriptDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "transcript.delete")
	@DeleteMapping(value = "/transcript/{transcript_id}", name = "删除成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTranscript(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "成绩单主键 ID（必填；trim 后须可解析为 long，否则真实 HTTP 400「transcript_id 无效」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("transcript_id") String transcriptIdPath) {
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
		formRoutePermissionService.assertTranscriptDelete(user);

		long transcriptId = parseTranscriptId(transcriptIdPath);
		Map<String, Object> result = transcriptDeleteService.delete(companyId, transcriptId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}
}
