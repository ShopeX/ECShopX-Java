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

package cn.shopex.ecshopx.selfservice.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.selfservice.dto.admin.v1.FormTemplateCreateRequest;
import cn.shopex.ecshopx.selfservice.service.FormTemplateCreateInputMerger;
import cn.shopex.ecshopx.selfservice.service.FormTemplateCreateService;
import cn.shopex.ecshopx.selfservice.service.FormTemplateDataInfoService;
import cn.shopex.ecshopx.selfservice.service.FormTemplateDatalistService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateCreateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateUpdateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateRestoreActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateRestoreBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateRestoreSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateDiscardActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateDiscardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateDiscardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormTemplateListActivatedFailEnvelopeDoc;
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
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-自助表单模板", description = "表单模板增删改查（selfservice form template）")
@RestController("selfserviceFormTemplateAdminV1")
@RequestMapping("/api/v1")
public class FormTemplateController {

	private final FormTemplateCreateService formTemplateCreateService;
	private final FormTemplateCreateInputMerger formTemplateCreateInputMerger;
	private final FormTemplateDatalistService formTemplateDatalistService;
	private final FormTemplateDataInfoService formTemplateDataInfoService;
	private final LangueProperties langueProperties;

	public FormTemplateController(
			FormTemplateCreateService formTemplateCreateService,
			FormTemplateCreateInputMerger formTemplateCreateInputMerger,
			FormTemplateDatalistService formTemplateDatalistService,
			FormTemplateDataInfoService formTemplateDataInfoService,
			LangueProperties langueProperties) {
		this.formTemplateCreateService = formTemplateCreateService;
		this.formTemplateCreateInputMerger = formTemplateCreateInputMerger;
		this.formTemplateDatalistService = formTemplateDatalistService;
		this.formTemplateDataInfoService = formTemplateDataInfoService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "新增表单模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "类型化 DTO body（body null → 422「请求体不能为空」；JSON 下空白标量 query 回填）："
							+ "tem_name/tem_type/content 必填（content 字符串形式须合法 JSON；各 422 文案）；key_index 可选 JSON（**空数组/空对象不落库**）；"
							+ "status 可选整数（**0 → 用缺省 1**；非数字 422）；form_style/header_* /bottom_title 可选。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=新增行恒 14 键（created=updated=now）。"
							+ "副作用（@Transactional）：INSERT form_template + 多语言写表（5 字段）。POST 触发 @ShopLog。"
							+ "@Activated(selfhelp.template.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFormTemplateCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新增报名模板（1 字段）",
													value =
													"{\"tem_name\":\"报名模板\",\"tem_type\":\"registration\",\"content\":[{\"field_name\":\"name"
															+ "\",\"form_element\":\"text\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键新增行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceFormTemplateCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateCreateSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateCreateBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（content 1 字段）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"header_bg_pic\":\"\",\"header_height\":\"\",\"tem_name\":\"报名模板\",\"content\":[{\"f"
															+ "ield_name\":\"name\",\"form_element\":\"text\"}],\"status\":1,\"form_style\":null,\"head"
															+ "er_link_title\":\"\",\"header_title\":\"\",\"bottom_title\":\"\",\"key_index\":[],\"tem_"
															+ "type\":\"registration\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tem_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"tem_name必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "content 非法 JSON 字符串（嵌入 422）",
											value = "{\"data\":{\"message\":\"content JSON 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.template.add")
	@PostMapping(value = "/selfhelp/formtem", name = "新增表单模板")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody FormTemplateCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		formTemplateCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = formTemplateCreateService.createData(body, companyId, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyId(Map<String, Object> jwt) {
		Object cid = jwt.get("company_id");
		if (cid == null) {
			throw new BadRequestException("company_id 无效");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("company_id 无效");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		}
		if (result <= 0L) {
			throw new BadRequestException("company_id 无效");
		}
		return result;
	}

	@Operation(
			summary = "更新表单模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "类型化 DTO body（body null → 422「请求体不能为空」；JSON 下空白标量 query 回填）："
							+ "id 必填正整数（**本地化「id 不能为空」**）；tem_name 必填（「标题不能为空」）；content 必填 JSON（「内容不能为空」/「content JSON 无效」；"
							+ "**空数组/空对象不覆盖库内旧值**）；key_index 可选（空不覆盖）；status 可选整数（0 忽略）；其他字段传值才更新。"
							+ "查无/UPDATE 0 行 → 422「未查询到更新数据」。**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新行恒 14 键（updated=now）。"
							+ "副作用（@Transactional）：UPDATE form_template + 多语言更新。PUT 触发 @ShopLog。"
							+ "@Activated(selfhelp.template.edit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFormTemplateUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名并加字段",
													value =
													"{\"id\":\"2\",\"tem_name\":\"报名模板（改）\",\"content\":[{\"field_name\":\"name\"},{\"field_n"
															+ "ame\":\"mobile\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键更新行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceFormTemplateUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateUpdateSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateUpdateBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（content 2 字段）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"header_bg_pic\":\"\",\"header_height\":\"\",\"tem_name\":\"报名模板（改）\",\"content\":[{"
															+ "\"field_name\":\"name\"},{\"field_name\":\"mobile\"}],\"status\":1,\"form_style\":null,"
															+ "\"header_link_title\":\"\",\"header_title\":\"\",\"bottom_title\":\"\",\"key_index\":[],"
															+ "\"tem_type\":\"registration\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失（嵌入 422，本地化）",
											value = "{\"data\":{\"message\":\"id 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.edit】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.template.edit")
	@PutMapping(value = "/selfhelp/formtem", name = "更新表单模板")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody FormTemplateCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		formTemplateCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Locale locale = httpRequest.getLocale();
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = formTemplateCreateService.updateData(body, companyId, langTag, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取表单模板列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 6 query 全可选：page（空白/0 → 0 offset 钳 0；宽松前导数字）、pageSize（**缺省/非正/非数字 → 10**）、"
							+ "tem_type/tem_name（**空/0 忽略；否则原样精确 eq（非 like）**）、is_valid（空白/0 忽略；宽松前导数字 eq status）、"
							+ "country_code（缺省 zh-CN；tem_name/content/header_link_title/header_bg_pic/header_title 多语言覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**，行恒 14 键（id DESC；**无 created/updated**；"
							+ "content/key_index JSON 解析，空白/非法 → []）。只读。"
							+ "@Activated(selfhelp.template.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.list")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（空白/0 → 0（offset 钳 0 即第 1 页）；宽松前导数字解析）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（缺省/非正/非数字 → 10）",
			schema = @Schema(type = "string"), example = "10")
	@Parameter(name = "tem_type", in = ParameterIn.QUERY, required = false,
			description = "模板类型（空/0 忽略；否则原样精确 eq）",
			schema = @Schema(type = "string"), example = "registration")
	@Parameter(name = "is_valid", in = ParameterIn.QUERY, required = false,
			description = "状态筛选（空白/0 忽略；宽松前导数字 eq status）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "tem_name", in = ParameterIn.QUERY, required = false,
			description = "模板名（空/0 忽略；否则原样精确 eq，非模糊）",
			schema = @Schema(type = "string"), example = "报名模板")
	@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
			description = "多语言语言标签（缺省 zh-CN；5 字段非空覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（14 键行）。"
								+ "参数失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateListSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateListBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（content/key_index 空数组）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
															+ "any_id\":1,\"distributor_id\":0,\"header_bg_pic\":null,\"header_height\":null,\"tem_name"
															+ "\":\"报名模板\",\"content\":[],\"status\":1,\"form_style\":null,\"header_link_title\":null,"
															+ "\"header_title\":null,\"bottom_title\":null,\"key_index\":[],\"tem_type\":\"registration"
															+ "\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无模板",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
	@Activated(routeAlias = "selfhelp.template.list")
	@GetMapping(value = "/selfhelp/formtem", name = "获取表单模板列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDatalist(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "tem_type", required = false) String temType,
			@Parameter(hidden = true) @RequestParam(value = "is_valid", required = false) String isValid,
			@Parameter(hidden = true) @RequestParam(value = "tem_name", required = false) String temName,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Map<String, Object> data = formTemplateDatalistService.getDatalist(
				companyId, page, pageSize, temType, isValid, temName, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取表单模板详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参：id path（**空白/0/非数字/≤0/查无/他公司 → 空数组 [] 不报错，不读多语言**）；country_code query（缺省 zh-CN）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 14 键（**多语言覆盖后 content JSON 字符串再解析回结构化**）；否则 []。只读。"
							+ "@Activated(selfhelp.template.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.info")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "模板 ID（空白/0/非数字/≤0/查无/跨公司 → 不报错 data=[]）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
			description = "多语言语言标签（缺省 zh-CN；5 字段非空覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 14 键 / 无效/查无 → []。"
								+ "参数失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateInfoSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateInfoBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（14 键，content 结构化）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"header_bg_pic\":\"\",\"header_height\":\"\",\"tem_name\":\"报名模板\",\"content\":[{\"f"
															+ "ield_name\":\"name\",\"form_element\":\"text\"}],\"status\":1,\"form_style\":null,\"head"
															+ "er_link_title\":\"\",\"header_title\":\"\",\"bottom_title\":\"\",\"key_index\":[],\"tem_"
															+ "type\":\"registration\"}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 无效/查无/跨公司（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
	@Activated(routeAlias = "selfhelp.template.info")
	@GetMapping(value = "/selfhelp/formtem/{id}", name = "获取表单模板详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Object data = formTemplateDataInfoService.getDataInfo(id, companyId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "废弃表单模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 1 path：id（**空串/字符串 0 → data=[] 不报错**；非数字/≤0 → 422「数据不存在」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（@Transactional）：UPDATE form_template SET **status=2 废弃、updated=now**（id+company 限定；0 行 → 422「数据不存在」）。POST 触发 @ShopLog。"
							+ "本端点与 restore 共用 @Activated(selfhelp.template.delete) 别名，operationId 以路径区分（discard）。"
							+ "@Activated 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.delete.discard")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "模板 ID（空串/0 → data=[]；非数字/≤0/查无 → 422「数据不存在」）",
			schema = @Schema(type = "string"), example = "2")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（id 空/0 → []）。"
								+ "业务/参数失败：data.status_code=422（数据不存在 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateDiscardSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateDiscardBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateDiscardActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "废弃成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "early-exit",
											summary = "id 空/0（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.template.delete")
	@PostMapping(value = "/selfhelp/formtem/discard/{id}", name = "废弃表单模板")
	public ResponseEntity<ApiResult<Object>> deleteData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Object data = formTemplateCreateService.deleteData(id, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "恢复表单模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 1 path：id（**空串/字符串 0 → data=[] 不报错**；非数字/≤0 → 422「数据不存在」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（@Transactional）：UPDATE form_template SET **status=1 恢复、updated=now**（id+company 限定；0 行 → 422「数据不存在」）。POST 触发 @ShopLog。"
							+ "本端点与 discard 共用 @Activated(selfhelp.template.delete) 别名，operationId 以路径区分（restore）。"
							+ "@Activated 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.template.delete.restore")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "模板 ID（空串/0 → data=[]；非数字/≤0/查无 → 422「数据不存在」）",
			schema = @Schema(type = "string"), example = "2")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（id 空/0 → []）。"
								+ "业务/参数失败：data.status_code=422（数据不存在 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormTemplateRestoreSuccessEnvelopeDoc.class,
													SelfserviceFormTemplateRestoreBizFailEnvelopeDoc.class,
													SelfserviceFormTemplateRestoreActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "恢复成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "early-exit",
											summary = "id 空/0（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.template.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.template.delete")
	@PostMapping(value = "/selfhelp/formtem/restore/{id}", name = "恢复表单模板")
	public ResponseEntity<ApiResult<Object>> restoreData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Object data = formTemplateCreateService.restoreData(id, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
