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
import cn.shopex.ecshopx.selfservice.dto.admin.v1.FormSettingCreateRequest;
import cn.shopex.ecshopx.selfservice.service.FormSettingCreateInputMerger;
import cn.shopex.ecshopx.selfservice.service.FormSettingCreateService;
import cn.shopex.ecshopx.selfservice.service.FormSettingDataInfoService;
import cn.shopex.ecshopx.selfservice.service.FormSettingDatalistService;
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
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingCreateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingUpdateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingRestoreActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingRestoreBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingRestoreSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingDiscardActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingDiscardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingDiscardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceFormSettingListActivatedFailEnvelopeDoc;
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
@Tag(name = "管理端-自助表单配置", description = "表单元素配置项增删改查（selfservice form setting）")
@RestController("selfserviceFormSettingAdminV1")
@RequestMapping("/api/v1")
public class FormSettingController {

	private final FormSettingCreateService formSettingCreateService;
	private final FormSettingCreateInputMerger formSettingCreateInputMerger;
	private final FormSettingDatalistService formSettingDatalistService;
	private final FormSettingDataInfoService formSettingDataInfoService;
	private final LangueProperties langueProperties;

	public FormSettingController(
			FormSettingCreateService formSettingCreateService,
			FormSettingCreateInputMerger formSettingCreateInputMerger,
			FormSettingDatalistService formSettingDatalistService,
			FormSettingDataInfoService formSettingDataInfoService,
			LangueProperties langueProperties) {
		this.formSettingCreateService = formSettingCreateService;
		this.formSettingCreateInputMerger = formSettingCreateInputMerger;
		this.formSettingDatalistService = formSettingDatalistService;
		this.formSettingDataInfoService = formSettingDataInfoService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "新增表单元素配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "**类型化 DTO body（FormSettingCreateRequest，未知键忽略；body null → 422「请求体不能为空」）**；"
							+ "JSON 请求下空白标量由同名 query 回填。field_title/field_name/form_element 必填（各 422 文案；**字段名重复不校验**）；"
							+ "**radio/checkbox/select 时 options 必填**（value 空白元素剔除，剔空 → null）；其他类型 options 忽略。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=新增行恒 14 键（status=1/sort=1/is_required=false/distributor_id=0）。"
							+ "副作用（@Transactional）：INSERT form_setting + 多语言写表。POST 触发 @ShopLog。"
							+ "@Activated(selfhelp.form.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFormSettingCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新增下拉字段（2 选项）",
													value =
													"{\"field_title\":\"就餐人数\",\"field_name\":\"diners\",\"form_element\":\"select\",\"option"
															+ "s\":[{\"value\":\"1-2人\"},{\"value\":\"3-5人\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键新增行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceFormSettingCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormSettingCreateSuccessEnvelopeDoc.class,
													SelfserviceFormSettingCreateBizFailEnvelopeDoc.class,
													SelfserviceFormSettingCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（options 2 项）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"field_title\":\"就餐人数\",\"field_name\":\"diners\",\"pic_name\":null,\"form_element\""
															+ ":\"select\",\"status\":1,\"sort\":1,\"is_required\":false,\"image_url\":\"\",\"options\""
															+ ":[{\"value\":\"1-2人\",\"image_url\":null},{\"value\":\"3-5人\",\"image_url\":null}],\"cre"
															+ "ated\":1764892800,\"updated\":1764892800}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "field_title 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"field_title必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-options",
											summary = "选择类 options 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"options 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.add】\","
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
	@Activated(routeAlias = "selfhelp.form.add")
	@PostMapping(value = "/selfhelp/formdata", name = "新增表单元素配置项")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody FormSettingCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		formSettingCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = formSettingCreateService.createData(body, companyId, langTag);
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
			summary = "更新表单元素配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "类型化 DTO body（未知键忽略；body null → 422「请求体不能为空」；JSON 下空白标量 query 回填）："
							+ "id 必填正整数（**本地化文案「tagId不能为空」**）；field_title/field_name/form_element 必填（**文案「标签名称不能为空」**）；"
							+ "**options 选择类剔空白 value 后非空才覆盖，空/非选择类保留旧值（与创建不同）**；pic_name/image_url 非空白才更新；重名不拦截。"
							+ "查无/UPDATE 0 行 → 422「未查询到更新数据」。**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新行恒 14 键（updated=now）。"
							+ "副作用（@Transactional）：UPDATE form_setting + 多语言 field_title 更新。PUT 触发 @ShopLog。"
							+ "@Activated(selfhelp.form.edit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFormSettingUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改标题与选项",
													value =
													"{\"id\":\"2\",\"field_title\":\"就餐人数（改）\",\"field_name\":\"diners\",\"form_element\":\"s"
															+ "elect\",\"options\":[{\"value\":\"1-2人\"},{\"value\":\"6人以上\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键更新行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceFormSettingUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormSettingUpdateSuccessEnvelopeDoc.class,
													SelfserviceFormSettingUpdateBizFailEnvelopeDoc.class,
													SelfserviceFormSettingUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（options 覆盖）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"field_title\":\"就餐人数（改）\",\"field_name\":\"diners\",\"pic_name\":null,\"form_elemen"
															+ "t\":\"select\",\"status\":1,\"sort\":1,\"is_required\":false,\"image_url\":\"\",\"option"
															+ "s\":[{\"value\":\"1-2人\",\"image_url\":null},{\"value\":\"6人以上\",\"image_url\":null}],\""
															+ "created\":1764892800,\"updated\":1764896400}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失（嵌入 422，本地化 tag 文案）",
											value = "{\"data\":{\"message\":\"tagId不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.edit】\","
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
	@Activated(routeAlias = "selfhelp.form.edit")
	@PutMapping(value = "/selfhelp/formdata", name = "更新表单元素配置项")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody FormSettingCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		formSettingCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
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
		Map<String, Object> data = formSettingCreateService.updateData(body, companyId, langTag, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取表单元素配置项列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；**company_id 缺失/非数字 → 422「company_id 无效」**）。"
							+ "入参 6 query 全可选：page（空白/0 → 0；宽松前导数字；offset=(page-1)*pageSize 负值钳 0）、"
							+ "pageSize（缺省/非正/非数字 → 20）、form_element（精确 eq）、field_title（like 模糊）、"
							+ "is_valid（**空白/0 → 忽略筛选**；非数字 → 0 精确；其他整数 eq status）、country_code（缺省 zh-CN，field_title 多语言覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**，行恒 14 键（id DESC；options JSON 解析，空数组/非法 → null）。只读。"
							+ "@Activated(selfhelp.form.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.list")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（空白/0 → 0（offset 钳 0 即第 1 页）；宽松前导数字解析）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（缺省/非正/非数字 → 20）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(name = "form_element", in = ParameterIn.QUERY, required = false,
			description = "表单元素类型（非空白精确 eq，如 text/select）",
			schema = @Schema(type = "string"), example = "text")
	@Parameter(name = "field_title", in = ParameterIn.QUERY, required = false,
			description = "字段标题（非空白 like 模糊）",
			schema = @Schema(type = "string"), example = "姓名")
	@Parameter(name = "is_valid", in = ParameterIn.QUERY, required = false,
			description = "状态筛选（**空白/0 → 忽略**；非数字 → 0 精确 eq status；其他整数精确）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
			description = "多语言语言标签（缺省 zh-CN；field_title 非空覆盖）",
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
													SelfserviceFormSettingListSuccessEnvelopeDoc.class,
													SelfserviceFormSettingListBizFailEnvelopeDoc.class,
													SelfserviceFormSettingListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行 text 字段（options=null）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
															+ "any_id\":1,\"distributor_id\":0,\"field_title\":\"姓名\",\"field_name\":\"name\",\"pic_nam"
															+ "e\":null,\"form_element\":\"text\",\"status\":1,\"sort\":1,\"is_required\":false,\"image"
															+ "_url\":\"\",\"options\":null,\"created\":1764806400,\"updated\":null}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.list】\","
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
	@Activated(routeAlias = "selfhelp.form.list")
	@GetMapping(value = "/selfhelp/formdata", name = "获取表单元素配置项列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDatalist(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "form_element", required = false) String formElement,
			@Parameter(hidden = true) @RequestParam(value = "field_title", required = false) String fieldTitle,
			@Parameter(hidden = true) @RequestParam(value = "is_valid", required = false) String isValid,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String lang = countryCode;
		Map<String, Object> data =
				formSettingDatalistService.getDatalist(companyId, page, pageSize, formElement, fieldTitle, isValid, lang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取表单元素配置项详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参：id path（**空白/0/非数字/查无/他公司 → 空数组 [] 不报错，不读多语言**）；country_code query（缺省 zh-CN，field_title 覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 12 键（**较列表少 created/updated**；options JSON 解析）；否则 []。只读。"
							+ "@Activated(selfhelp.form.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.info")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "配置 ID（空白/0/非数字/查无/跨公司 → 不报错 data=[]）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
			description = "多语言语言标签（缺省 zh-CN；field_title 非空覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 12 键 / 无效/查无 → []。"
								+ "参数失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceFormSettingInfoSuccessEnvelopeDoc.class,
													SelfserviceFormSettingInfoBizFailEnvelopeDoc.class,
													SelfserviceFormSettingInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（12 键含 options）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\""
															+ ":0,\"field_title\":\"就餐人数\",\"field_name\":\"diners\",\"pic_name\":null,\"form_element\""
															+ ":\"select\",\"status\":1,\"sort\":1,\"is_required\":false,\"image_url\":\"\",\"options\""
															+ ":[{\"value\":\"1-2人\",\"image_url\":null},{\"value\":\"3-5人\",\"image_url\":null}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 无效/查无/跨公司（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.info】\","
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
	@Activated(routeAlias = "selfhelp.form.info")
	@GetMapping(value = "/selfhelp/formdata/{id}", name = "获取表单元素配置项详情")
	public ApiResult<Object> getDataInfo(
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
		Object data = formSettingDataInfoService.getDataInfo(id, companyId, countryCode);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "废弃表单元素配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 1 path：id（**空串/字符串 0 → data=[] 不报错**；非数字/≤0 → 422「数据不存在」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：UPDATE form_setting SET **status=2 废弃**（id+company；不写 updated；无 @Transactional；0 行 → 422「数据不存在」）。POST 触发 @ShopLog。"
							+ "本端点与 restore 共用 @Activated(selfhelp.form.delete) 别名，operationId 以路径区分（discard）。"
							+ "@Activated 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.delete.discard")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "配置 ID（空串/0 → data=[]；非数字/≤0/查无 → 422「数据不存在」）",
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
													SelfserviceFormSettingDiscardSuccessEnvelopeDoc.class,
													SelfserviceFormSettingDiscardBizFailEnvelopeDoc.class,
													SelfserviceFormSettingDiscardActivatedFailEnvelopeDoc.class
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
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.delete】\","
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
	@Activated(routeAlias = "selfhelp.form.delete")
	@PostMapping(value = "/selfhelp/formdata/discard/{id}", name = "废弃表单元素配置项")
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
		Object data = formSettingCreateService.deleteData(id, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "恢复表单元素配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 1 path：id（**空串/字符串 0 → data=[] 不报错**；非数字/≤0 → 422「数据不存在」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（@Transactional）：UPDATE form_setting SET **status=1 恢复**（id+company；不写 updated；0 行 → 422「数据不存在」）。POST 触发 @ShopLog。"
							+ "本端点与 discard 共用 @Activated(selfhelp.form.delete) 别名，operationId 以路径区分（restore）。"
							+ "@Activated 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.form.delete.restore")
	@Parameter(name = "id", in = ParameterIn.PATH, required = true,
			description = "配置 ID（空串/0 → data=[]；非数字/≤0/查无 → 422「数据不存在」）",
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
													SelfserviceFormSettingRestoreSuccessEnvelopeDoc.class,
													SelfserviceFormSettingRestoreBizFailEnvelopeDoc.class,
													SelfserviceFormSettingRestoreActivatedFailEnvelopeDoc.class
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
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.form.delete】\","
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
	@Activated(routeAlias = "selfhelp.form.delete")
	@PostMapping(value = "/selfhelp/formdata/restore/{id}", name = "恢复表单元素配置项")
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
		Object data = formSettingCreateService.restoreData(id, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
