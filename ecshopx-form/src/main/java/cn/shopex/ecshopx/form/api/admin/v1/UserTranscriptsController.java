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

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormUserTranscriptCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormUserTranscriptCreateBodyDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormUserTranscriptCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormUserTranscriptListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.form.api.admin.v1.doc.FormUserTranscriptListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.form.service.FormRoutePermissionService;
import cn.shopex.ecshopx.form.service.UserTranscriptCreateService;
import cn.shopex.ecshopx.form.service.UserTranscriptListCompanyScope;
import cn.shopex.ecshopx.form.service.UserTranscriptListService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-用户成绩单", description = "用户成绩单创建/列表（form user transcripts）")
@RestController("formUserTranscriptsAdminV1")
@RequestMapping("/api/v1")
public class UserTranscriptsController {

	private final CompanysActivationService companysActivationService;
	private final FormRoutePermissionService formRoutePermissionService;
	private final UserTranscriptCreateService userTranscriptCreateService;
	private final UserTranscriptListService userTranscriptListService;
	private final ObjectMapper objectMapper;

	public UserTranscriptsController(
			CompanysActivationService companysActivationService,
			FormRoutePermissionService formRoutePermissionService,
			UserTranscriptCreateService userTranscriptCreateService,
			UserTranscriptListService userTranscriptListService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.formRoutePermissionService = formRoutePermissionService;
		this.userTranscriptCreateService = userTranscriptCreateService;
		this.userTranscriptListService = userTranscriptListService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "创建用户成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true、unauthorizedHttpOk=false → "
							+ "**真实 HTTP 401 包装信封** {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertUserTranscriptCreate → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → HTTP 仍 200 + data.status_code=403）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：JSON 时 query/form + body 合并（body 覆盖），非 JSON 取 form 映射；"
							+ "company_id 由 JWT 注入覆盖。user_id/transcript_id/transcript_name 必填非空白，否则 BadRequestException"
							+ "「参数缺失：user_id」/「参数缺失：transcript_id」/「参数缺失：transcript_name」（类级 DINGO_422 → HTTP 仍 200 + 嵌入 422）；"
							+ "user_id/transcript_id/shop_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "shop_id 可选（缺失/null/空白 → null）；indicator_details 可选（客户端自定义 JSON 透传；序列化失败 → 422「指标详情格式错误」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 7 键 record_id/user_id/company_id/shop_id/transcript_id/"
							+ "transcript_name/indicator_details（**无 created/updated**，与列表行不同）。"
							+ "副作用（事务）：INSERT user_transcripts（created/updated=Unix 秒入库但不在响应中）。"
							+ "@Activated(usertranscript.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "usertranscript.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建用户成绩单入参（@FlexibleBody；user_id/transcript_id/transcript_name 必填；shop_id/indicator_details 可选；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = FormUserTranscriptCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"user_id\":\"1001\",\"transcript_id\":\"1\",\"transcript_name\":\"期末成绩单\","
																			+ "\"shop_id\":\"0\",\"indicator_details\":[]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 7 键（无 created/updated）。"
								+ "部分失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（参数缺失：user_id / 参数缺失：transcript_id /"
								+ " 参数缺失：transcript_name / 指标详情格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormUserTranscriptCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormUserTranscriptCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 恒 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_id\":1,\"user_id\":1001,\"company_id\":1,"
															+ "\"shop_id\":0,\"transcript_id\":1,\"transcript_name\":\"期末成绩单\","
															+ "\"indicator_details\":[]}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "必填参数缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"参数缺失：user_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【usertranscript.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经类级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；user_id/transcript_id/shop_id 非数字（NumberFormatException）等未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "usertranscript.create")
	@PostMapping(value = "/usertranscript", name = "创建用户成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> createUserTranscript(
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
		formRoutePermissionService.assertUserTranscriptCreate(user);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("company_id", companyId);

		if (!isNonBlankParam(merged.get("user_id"))) {
			throw new BadRequestException("参数缺失：user_id");
		}
		if (!isNonBlankParam(merged.get("transcript_id"))) {
			throw new BadRequestException("参数缺失：transcript_id");
		}
		if (!isNonBlankParam(merged.get("transcript_name"))) {
			throw new BadRequestException("参数缺失：transcript_name");
		}

		Map<String, Object> result = userTranscriptCreateService.create(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取用户成绩单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true、unauthorizedHttpOk=false → "
							+ "**真实 HTTP 401 包装信封** {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}，原文案不透出）；"
							+ "company_id 缺失/≤0 → ForbiddenException「未激活」；公司不存在/禁用 → 「未激活或者被禁止登入」；"
							+ "路由权限 assertUserTranscriptList → 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」"
							+ "（ForbiddenException 经类级 resource=DINGO → HTTP 仍 200 + data.status_code=403）。"
							+ "**过滤 DSL（query 键）**：键为「列」或「列|操作符」。允许列（9）：record_id/user_id/company_id/shop_id/transcript_id/"
							+ "transcript_name/indicator_details/created/updated；允许操作符（13）：eq/neq/gt/lt/gte/lte/in/notIn/contains/memberOf/startsWith/endsWith/isNull。"
							+ "无操作符时：数组值 → IN（空数组 → 422「IN 条件不能为空」），标量 → eq。in/notIn 空 → 「IN/NOT IN 条件不能为空」，非数组 → 「IN/NOT IN 需要数组或集合」；"
							+ "memberOf 仅 indicator_details（JSON_CONTAINS；它列 → 「该列不支持 memberOf」）；非法列 → 「非法查询字段」；非法操作符 → 「不支持的操作符」。"
							+ "数值列（record_id/user_id/company_id/shop_id/transcript_id → long；created/updated → int）非数字值 → NumberFormatException 未捕获 → 真实 500。"
							+ "**company_id 强制 JWT 租户**（客户端 company_id/company_id|* 键被剥离）。"
							+ "GET 双通道：query/form 参数 + 可选 JSON body（body 覆盖同名键；OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达）；"
							+ "JSON 解析失败 → 422「请求体 JSON 解析失败」。以上 BadRequest 经类级 DINGO_422 → HTTP 仍 200 + data.status_code=422。"
							+ "**无分页参数**：created 倒序 **LIMIT 1000 硬上限**；total_count 为全量 COUNT（可大于 list 长度）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 9 键；indicator_details 为 JSON 解码值，内部结构客户端自定义）。"
							+ "副作用：无（只读）。@Activated(usertranscript.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "usertranscript.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 9 键，最多 1000 行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）、422（非法查询字段 / 不支持的操作符 / IN 条件不能为空 / NOT IN 条件不能为空 /"
								+ " IN/NOT IN 需要数组或集合 / 该列不支持 memberOf / memberOf 参数无法序列化为 JSON / 请求体 JSON 解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													FormUserTranscriptListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													FormUserTranscriptListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（total_count + list，行恒 9 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"record_id\":1,"
															+ "\"user_id\":1001,\"company_id\":1,\"shop_id\":0,\"transcript_id\":1,"
															+ "\"transcript_name\":\"期末成绩单\",\"indicator_details\":[],"
															+ "\"created\":1764500000,\"updated\":1764500000}]}}"),
									@ExampleObject(
											name = "fail-column",
											summary = "非法查询字段（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"非法查询字段\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-op",
											summary = "不支持的操作符（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持的操作符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【usertranscript.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经类级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；数值列过滤值非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(name = "user_id", in = ParameterIn.QUERY,
			description = "过滤键示例：用户 ID 等值过滤（DSL 任意允许列均可；数组值 → IN；「列|操作符」形式支持 13 种操作符，见操作描述）",
			required = false, example = "1001", schema = @Schema(type = "string"))
	@Parameter(name = "transcript_id", in = ParameterIn.QUERY,
			description = "过滤键示例：成绩单 ID 等值过滤（数值列，非数字值 → 真实 500）",
			required = false, example = "1", schema = @Schema(type = "string"))
	@Parameter(name = "created|gte", in = ParameterIn.QUERY,
			description = "过滤键示例：创建时间 ≥ 指定 Unix 秒（「列|操作符」DSL；created/updated 为 int 列）",
			required = false, example = "1764500000", schema = @Schema(type = "string"))
	@Parameter(name = "indicator_details|memberOf", in = ParameterIn.QUERY,
			description = "过滤键示例：指标详情 JSON_CONTAINS 匹配（memberOf 仅 indicator_details 列支持；值为 JSON 对象/数组）",
			required = false, schema = @Schema(type = "string"))
	@Activated(routeAlias = "usertranscript.list")
	@GetMapping(value = "/usertranscript", name = "获取用户成绩单")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserTranscript(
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
		formRoutePermissionService.assertUserTranscriptList(user);

		Map<String, Object> merged = mergeGetInput(request);
		Map<String, Object> scoped = UserTranscriptListCompanyScope.apply(merged, companyId);
		Map<String, Object> result = userTranscriptListService.list(scoped);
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

	private Map<String, Object> mergeGetInput(HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(parameterMapToMap(request));
		String ct = request.getContentType();
		if (ct != null && ct.toLowerCase().contains("application/json")) {
			try {
				String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
				if (StringUtils.hasText(body.trim())) {
					Map<String, Object> jsonMap =
							objectMapper.readValue(body, new TypeReference<LinkedHashMap<String, Object>>() {});
					merged.putAll(jsonMap);
				}
			} catch (IOException e) {
				throw new BadRequestException("请求体 JSON 解析失败");
			}
		}
		return merged;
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
}
