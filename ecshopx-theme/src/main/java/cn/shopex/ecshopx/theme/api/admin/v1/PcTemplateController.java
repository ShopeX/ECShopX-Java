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

package cn.shopex.ecshopx.theme.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcLoginPageSettingSaveRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcTemplateAddRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcTemplateContentSaveRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcTemplateEditRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcTemplateHeaderFooterSaveRequest;
import cn.shopex.ecshopx.theme.service.PcLoginPageSettingGetService;
import cn.shopex.ecshopx.theme.service.PcLoginPageSettingSaveService;
import cn.shopex.ecshopx.theme.service.PcTemplateAddService;
import cn.shopex.ecshopx.theme.service.PcTemplateContentSaveService;
import cn.shopex.ecshopx.theme.service.PcTemplateDeleteService;
import cn.shopex.ecshopx.theme.service.PcTemplateEditService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetDecorationContentService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetHeaderOrFooterService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetTemplateContentService;
import cn.shopex.ecshopx.theme.service.PcTemplateHeaderFooterSaveService;
import cn.shopex.ecshopx.theme.service.PcTemplateListService;
import cn.shopex.ecshopx.theme.service.dto.PcTemplateListQuery;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateAddBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateEditBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateEditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateEditBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateEditActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateDecorationContentSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateDecorationContentActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingSaveBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcLoginPageSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterSaveBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateHeaderFooterSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentSaveBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePcTemplateContentSaveActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-PC模板", description = "PC 模板增删改查/头尾配置（theme pctemplate）")
@RestController("themeAdminV1PcTemplate")
@RequestMapping("/api/v1/pctemplate")
public class PcTemplateController {

	private final PcTemplateAddService pcTemplateAddService;
	private final PcTemplateEditService pcTemplateEditService;
	private final PcLoginPageSettingSaveService pcLoginPageSettingSaveService;
	private final PcLoginPageSettingGetService pcLoginPageSettingGetService;
	private final PcTemplateHeaderFooterSaveService pcTemplateHeaderFooterSaveService;
	private final PcTemplateGetHeaderOrFooterService pcTemplateGetHeaderOrFooterService;
	private final PcTemplateGetDecorationContentService pcTemplateGetDecorationContentService;
	private final PcTemplateGetTemplateContentService pcTemplateGetTemplateContentService;
	private final PcTemplateContentSaveService pcTemplateContentSaveService;
	private final PcTemplateListService pcTemplateListService;
	private final PcTemplateDeleteService pcTemplateDeleteService;
	private final LangueProperties langueProperties;
	private final ObjectMapper objectMapper;

	@Operation(
			summary = "pc模板列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "page_no/page_size：String 接收，trim 后 parseInt，缺省 1/20；非整数或 <1 → 422「page_no 无效」/「page_size"
					+ " 无效」。page_type/status/distributor_id 不在签名中（PcTemplateListQuery.fromHttpServletRequest 经 "
					+ "request.getParameter 读取）：page_type trim 非空白才过滤；status trim 非空白且非「0」才过滤（**原始字符串经 apply(\""
					+ "status = {0}\") 参数绑定拼入 WHERE status**）；distributor_id parseInt 后 Math.max(0,·)，非法/空白 → 0"
					+ "（恒参与 WHERE）。查询 WHERE company_id+distributor_id+deleted_at IS NULL（可选 page_type/status）OR"
					+ "DER BY created DESC；total_count=selectCount；total=0 时 list=[]；分页 Page(page_no,page_size,"
					+ "false) 不重复计数。行=ThemePcTemplateRowMapper.toRowMap 恒 11 键（deleted_at 恒 null；distributor_id"
					+ " null→0）+ 语言覆盖（CommonLangModReadService.applyThemePcTemplateListLangOverlay，字段仅 template"
					+ "_title/template_description：请求语种译文非空才覆盖主字段并追加条件键 {字段}_lang={语言:译文}，无译文不追加）。只读，无写副作用。成功为标"
					+ "准 ApiResult {code:200,msg:success,data:{total_count,list}}。@Activated(pctemplate.lists) "
					+ "失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pctemplate.lists",
			parameters = {
				@Parameter(name = "page_no", in = ParameterIn.QUERY,
						description = "页码（String 接收 trim parseInt；缺省/空白 → 1；非整数或 <1 → 422「page_no 无效」）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（String 接收 trim parseInt；缺省/空白 → 20；非整数或 <1 → 422「page_size 无效」）",
						example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "page_type", in = ParameterIn.QUERY,
						description = "页面类型过滤（getParameter 读取，非签名参数；trim 非空白才过滤，如 index/custom/product_list；空白/缺省 → 不过滤）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "启用状态过滤（getParameter 读取；trim 非空白且非「0」才过滤，原始字符串绑定进 WHERE status；「0」/空白/缺省 → 不过滤）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID过滤（getParameter 读取；parseInt 后 Math.max(0,·)，非法/空白/缺省 → 0；恒参与 WHERE）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 11 键+条件 {字段}_la"
						+ "ng；total=0 时 list=[]）。业务/参数失败：data.status_code=422（page_no 无效 / page_size 无效 / company_i"
						+ "d 无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateListSuccessEnvelopeDoc.class,
													ThemePcTemplateListBizFailEnvelopeDoc.class,
													ThemePcTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一条模板行（无译文命中，行恒 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"theme_pc_temp"
													+ "late_id\":201,\"company_id\":1,\"distributor_id\":0,\"template_title\":\"PC 首页模板\",\"tem"
													+ "plate_description\":\"默认 PC 首页\",\"page_type\":\"index\",\"status\":1,\"version\":\"v1.0"
													+ ".1\",\"created\":1764892800,\"updated\":1764892800,\"deleted_at\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page-no",
											summary = "page_no 非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"page_no 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.lists】\",\"status_code\":500,\"code\":400500"
													+ "}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.lists")
	@GetMapping(value = "/lists", name = "pc模板列表")
	public ApiResult<Map<String, Object>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page_no", required = false) String pageNoStr,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeStr) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		int pageNo = parsePcTemplateListPageNo(pageNoStr);
		int pageSize = parsePcTemplateListPageSize(pageSizeStr);
		PcTemplateListQuery query = PcTemplateListQuery.fromHttpServletRequest(request, companyId, pageNo, pageSize);
		String requestLang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(pcTemplateListService.lists(query, requestLang));
	}

	@Operation(
			summary = "新增pc模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（6 键）**：page_type 必填仅 index/custom/product_list（「缺少页面类型」）；templat"
					+ "e_title（「缺少页面名称」）/template_description（「缺少页面描述」）trim 必填；version 缺省 v1.0.1；status 缺省 2（**"
					+ "index+1 同店铺已有启用 → 422「已有启用的模版」**）；distributor_id 缺省 0（负数钳位）。**默认语种写主表标题/描述；非默认语种主表 null "
					+ "只写语言分表**。副作用（@Transactional）：INSERT theme_pc_template（失败 → 422「未查询到更新数据」）。成功为标准 ApiResul"
					+ "t {code:200,msg:success,data}（新增行恒 11 键，deleted_at 恒 null）。POST 触发 @ShopLog。@Activated(p"
					+ "ctemplate.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pctemplate.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePcTemplateAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "新增 PC 首页模板（未启用）",
													value =
													"{\"template_title\":\"PC 首页模板\",\"template_description\":\"默认 PC 首页\",\"page_type\":\"in"
													+ "dex\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 11 键新增行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 ThemePcTemplateAddBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateAddSuccessEnvelopeDoc.class,
													ThemePcTemplateAddBizFailEnvelopeDoc.class,
													ThemePcTemplateAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（11 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_pc_template_id\":201,\"company_id\":"
													+ "1,\"distributor_id\":0,\"template_title\":\"PC 首页模板\",\"template_description\":\"默认 PC 首"
													+ "页\",\"page_type\":\"index\",\"status\":2,\"version\":\"v1.0.1\",\"created\":1764892800,"
													+ "\"updated\":1764892800,\"deleted_at\":null}}"),
									@ExampleObject(
											name = "fail-pagetype",
											summary = "page_type 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少页面类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "index 启用互斥（嵌入 422）",
											value = "{\"data\":{\"message\":\"已有启用的模版\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.add】\",\"status_code\":500,\"code\":400500}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.add")
	@PostMapping(value = "/add", name = "新增pc模板")
	public ApiResult<Map<String, Object>> add(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PcTemplateAddRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(pcTemplateAddService.add(companyId, requestLang, body));
	}

	@Operation(
			summary = "编辑pc模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) JsonNode → convertValue DTO（6 键；类型不匹配 → 真实 500）**；body n"
					+ "ull → 422「请求体不能为空」。theme_pc_template_id **字符串必填**（空白 → 422「缺少theme_pc_template_id」；非整数/≤"
					+ "0/不存在 → 422「模板页面不存在」）；status 仅 0/1/2（否则 422「启用状态不合法」；0 不更新；**index+1 同店铺互斥排除自身**）；templa"
					+ "te_title/template_description/page_type **非空且非 \"0\" 才更新**（默认语种主表；非默认语种标题/描述语言分表；编辑不校验 p"
					+ "age_type 枚举）；distributor_id 提供即更新（负数钳位 0）。副作用（@Transactional）：条件 UPDATE（有变更才写+updated=no"
					+ "w）+ 分表 UPSERT；影响非 1/回读失败 → 422「未查询到更新数据」。成功为标准 ApiResult {code:200,msg:success,data}（更新后"
					+ "行恒 11 键）。PUT 触发 @ShopLog。@Activated(pctemplate.edit) 失败 → HTTP 200 + data.status_code=50"
					+ "0 + data.code（400500/400002/42014）。",
			operationId = "pctemplate.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePcTemplateEditBodyDoc.class),
											examples =
													@ExampleObject(
															name = "edit-body",
															summary = "改名并启用（index 互斥校验）",
													value =
													"{\"theme_pc_template_id\":\"201\",\"template_title\":\"PC 首页模板（改）\",\"template_descripti"
													+ "on\":\"改版首页\",\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 11 键更新后行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 ThemePcTemplateEditBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateEditSuccessEnvelopeDoc.class,
													ThemePcTemplateEditBizFailEnvelopeDoc.class,
													ThemePcTemplateEditActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（11 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_pc_template_id\":201,\"company_id\":"
													+ "1,\"distributor_id\":0,\"template_title\":\"PC 首页模板（改）\",\"template_description\":\"改版首页"
													+ "\",\"page_type\":\"index\",\"status\":1,\"version\":\"v1.0.1\",\"created\":1764892800,\""
													+ "updated\":1764979200,\"deleted_at\":null}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"启用状态不合法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少theme_pc_template_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.edit】\",\"status_code\":500,\"code\":400500}"
													+ "}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**body 字段类型不匹配（convertValue IllegalArgumentException）**/DB 异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.edit")
	@PutMapping(value = "/edit", name = "编辑pc模板")
	public ApiResult<Map<String, Object>> edit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		PcTemplateEditRequest req = objectMapper.convertValue(body, PcTemplateEditRequest.class);
		Integer st = req.getStatus();
		if (st != null && st.intValue() != 0 && st.intValue() != 1 && st.intValue() != 2) {
			throw new BadRequestException("启用状态不合法");
		}
		return ApiResult.ok(pcTemplateEditService.edit(companyId, requestLang, req));
	}

	@Operation(
			summary = "删除pc模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "路径 theme_pc_template_id：空白 → 422「缺少theme_pc_template_id」；非整数/≤0/不存在/已删除/跨公司 → 422「模板页面不存"
					+ "在」。副作用（@Transactional）：**物理删除**——主表全部语言译文 → DELETE theme_pc_template（影响非 1 → 422）→关联内容各语"
					+ "言译文 → DELETE theme_pc_template_content（同模板全部行）。成功为标准 ApiResult {code:200,msg:success,dat"
					+ "a:{status:true}}。DELETE 触发 @ShopLog。@Activated(pctemplate.delete) 失败 → HTTP 200 + data.s"
					+ "tatus_code=500 + data.code（400500/400002/42014）。",
			operationId = "pctemplate.delete",
			parameters = {
				@Parameter(name = "theme_pc_template_id", in = ParameterIn.PATH, required = true,
						description = "PC 模板ID（空白 → 422「缺少theme_pc_template_id」；非整数/≤0/不存在 → 422「模板页面不存在」）",
						example = "201", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "业务/参数失败：data.status_code=422（缺少theme_pc_template_id / 模板页面不存在 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateDeleteSuccessEnvelopeDoc.class,
													ThemePcTemplateDeleteBizFailEnvelopeDoc.class,
													ThemePcTemplateDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（物理删除+译文清理）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "模板不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"模板页面不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.delete】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.delete")
	@DeleteMapping(value = "/delete/{theme_pc_template_id}", name = "删除pc模板")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("theme_pc_template_id") String id) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pcTemplateDeleteService.delete(companyId, id));
	}

	@Operation(
			summary = "头部尾部",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "page_name（如 header/footer）定位内容行：**语言分表 name LIKE 命中 ID 集优先**；否则 name 精确匹配（page_name 未提供 "
					+ "→ name IS NULL）；ID 升序 LIMIT 1；无匹配 → **200 成功 data=[]**。命中 → 内容行恒 10 键（8 基础 + name_lang/p"
					+ "arams_lang 恒单键；name/params 请求语言分表覆盖）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data"
					+ "}。@Activated(pctemplate.getHeaderOrFooter) 失败 → HTTP 200 + data.status_code=500 + data.c"
					+ "ode（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pctemplate.getHeaderOrFooter",
			parameters = {
				@Parameter(name = "page_name", in = ParameterIn.QUERY,
						description = "内容名称（header/footer；语言分表 LIKE 优先，主表精确兜底；未提供 → name IS NULL）",
						example = "header", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=内容行（恒 10 键）或 []（无匹配）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateHeaderFooterGetSuccessEnvelopeDoc.class,
													ThemePcTemplateAddBizFailEnvelopeDoc.class,
													ThemePcTemplateHeaderFooterGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "header 内容行（10 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_pc_template_content_id\":3001,\"comp"
													+ "any_id\":1,\"theme_pc_template_id\":0,\"name\":\"header\",\"params\":\"{\\\"marker\\\":"
													+ "\\\"ECX_SP_WEB_DECORATION_DSL_V1\\\",\\\"components\\\":[]}\",\"created\":1764892800,\"u"
													+ "pdated\":1764892800,\"sort_by\":0,\"name_lang\":{\"zh-CN\":\"header\"},\"params_lang\":{"
													+ "\"zh-CN\":\"{\\\"marker\\\":\\\"ECX_SP_WEB_DECORATION_DSL_V1\\\",\\\"components\\\":[]}"
													+ "\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.getHeaderOrFooter】\",\"status_code\":500,\"c"
													+ "ode\":400500}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.getHeaderOrFooter")
	@GetMapping(value = "/getHeaderOrFooter", name = "头部尾部")
	public ApiResult<Object> getHeaderOrFooter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page_name", required = false) String pageName) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		Object data = pcTemplateGetHeaderOrFooterService.getHeaderOrFooter(companyId, requestLang, pageName);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "头尾部保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody 类型化 DTO（PcTemplateHeaderFooterSaveRequest，2 键：page_name/config，未知键忽略）**；"
					+ "JSON 与表单/query 双通道等价。body 整体缺失 → 422「请求体不能为空」。page_name trim 必填（缺失/空白 → 422「未查询到更新数据」）；>"
					+ "20 字符 → 422「page_name 长度不能超过 20」。config 任意 JSON（null/缺失 → params=null；字符串原样；对象/数组序列化；失败 "
					+ "→ 422「config 不是合法 JSON」）。副作用（@Transactional）：theme_pc_template_content UPSERT（WHERE comp"
					+ "any_id+name 精确匹配，ID 升序 LIMIT 1；无则 INSERT theme_pc_template_id=0、sort_by=null）；**默认语种写主表 "
					+ "params 并同步语言分表（非空字段才同步）；非默认语种主表 params 置 null，只写分表 name/params**；INSERT/UPDATE 影响非 1 或回读"
					+ "失败 → 422「未查询到更新数据」。成功为标准 ApiResult {code:200,msg:success,data}（保存后 selectById 原始行恒 8 键，*"
					+ "*无语言覆盖**；非默认语种 params=null）。POST 触发类级 @ShopLog。@Activated(pctemplate.saveHeaderOrFooter)"
					+ " 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pctemplate.saveHeaderOrFooter",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePcTemplateHeaderFooterSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "保存 header 装修配置",
															value =
																	"{\"page_name\":\"header\",\"config\":{\"type\":\"W0001\",\"data\":{}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=保存后原始行恒 8 键。参数/业务失败：data.status_code="
						+ "422（文案清单见 ThemePcTemplateHeaderFooterSaveBizFailData）。@Activated 失败：data.status_code=500"
						+ " + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateHeaderFooterSaveSuccessEnvelopeDoc.class,
													ThemePcTemplateHeaderFooterSaveBizFailEnvelopeDoc.class,
													ThemePcTemplateHeaderFooterSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认语种保存成功（8 键原始行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_pc_template_content_id\":3001,\"comp"
													+ "any_id\":1,\"theme_pc_template_id\":0,\"name\":\"header\",\"params\":\"{\\\"type\\\":\\"
													+ "\"W0001\\\",\\\"data\\\":{}}\",\"created\":1764892800,\"updated\":1764979200,\"sort_by\""
													+ ":null}}"),
									@ExampleObject(
											name = "fail-page-name",
											summary = "page_name 超长（嵌入 422）",
											value =
"{\"data\":{\"message\":\"page_name 长度不能超过 20\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.saveHeaderOrFooter】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON / 字段类型不匹配（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.saveHeaderOrFooter")
	@PostMapping(value = "/saveHeaderOrFooter", name = "头尾部保存")
	public ApiResult<Map<String, Object>> saveHeaderOrFooter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PcTemplateHeaderFooterSaveRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		return ApiResult.ok(pcTemplateHeaderFooterSaveService.saveHeaderOrFooter(companyId, requestLang, body));
	}

	@Operation(
			summary = "pc模板内容",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "theme_pc_template_id：缺失/空白/≤0 → **200 成功 data=[]**；非整数 → 422「theme_pc_template_id 无效」；模板"
					+ "不存在/已删除/无内容行 → data=[]。命中 → 每内容行输出 {id,name,config}（恒 3 键）：params 语言覆盖后解析（非法 JSON/非对象 → "
					+ "422「装修数据不合法」），**商品价格解析回填**（W0002/W0005/W0012/W0015/W0018 组件及 W0006 childWidgets 递归收集 ite"
					+ "m id）+ 分类回填后序列化。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data:[...]}。@Activated(pc"
					+ "template.getTemplateContent) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400"
					+ "002/42014）。类级 @ShopLog。",
			operationId = "pctemplate.getTemplateContent",
			parameters = {
				@Parameter(name = "theme_pc_template_id", in = ParameterIn.QUERY,
						description = "PC 模板ID（缺失/空白/≤0 → 200 data=[]；非整数 → 422「theme_pc_template_id 无效」）",
						example = "201", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=内容元素数组（每元素恒 3 键；无内容 []）。"
								+ "业务/参数失败：data.status_code=422（theme_pc_template_id 无效 / 装修数据不合法 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateContentListSuccessEnvelopeDoc.class,
													ThemePcTemplateContentListBizFailEnvelopeDoc.class,
													ThemePcTemplateContentListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一内容行（价格已回填）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":3001,\"name\":\"\",\"config\":\"{\\"
													+ "\"type\\\":\\\"W0002\\\",\\\"data\\\":[{\\\"item_id\\\":4001,\\\"price\\\":5000}]}\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无内容（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-dsl",
											summary = "装修数据非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"装修数据不合法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.getTemplateContent】\",\"status_code\":500,\""
													+ "code\":400500}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/价格解析异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.getTemplateContent")
	@GetMapping(value = "/getTemplateContent", name = "pc模板内容")
	public ApiResult<List<Map<String, Object>>> getTemplateContent(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "theme_pc_template_id", required = false) String themePcTemplateId) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		List<Map<String, Object>> data =
				pcTemplateGetTemplateContentService.getTemplateContent(
						companyId, requestLang, themePcTemplateId, null, 0L);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "获取pc模板装修内容",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**page_name 声明但不传入服务（忽略）**。模板定位三级：theme_pc_template_id（PHP empty 判定 null/\"\"/\"0\"；非法 →"
					+ " 空内容）→custom+page_id → page_type（缺省 index，home→index）+status=1+distributor_id（宽松解析负数/非法 "
					+ "→ 0）匹配 LIMIT 1。page_type=header/footer 走头尾分支（按 name 精确匹配内容行）。**GET 有写副作用（@Transactional）"
					+ "**：头尾无行/params 空 → INSERT 默认配置；页面无内容行 → INSERT 默认 DSL 并回写 params.id；多内容行优先含 ECX_SP_WEB_D"
					+ "ECORATION_DSL_V1 标记行。成功为标准 ApiResult {code:200,msg:success,data:{id,name,config}}（**id 字"
					+ "符串**（无内容 0 整数）；config DSL JSON 文本（URL 归一化）；无匹配 → {id:0,name:\"\",config:\"\"}）。语言分表覆盖后输出"
					+ "。@Activated(pctemplate.getDecorationContent) 失败 → HTTP 200 + data.status_code=500 + data"
					+ ".code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pctemplate.getDecorationContent",
			parameters = {
				@Parameter(name = "page_name", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不传入服务）", example = "page",
						schema = @Schema(type = "string", defaultValue = "page")),
				@Parameter(name = "theme_pc_template_id", in = ParameterIn.QUERY,
						description = "PC 模板ID（优先定位；null/\"\"/\"0\" 视为未提供；非法 → 空内容）",
						example = "201", schema = @Schema(type = "string")),
				@Parameter(name = "page_type", in = ParameterIn.QUERY,
						description = "页面类型（header/footer 走头尾分支；缺省 index；home→index；custom 配合 page_id）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(name = "page_id", in = ParameterIn.QUERY,
						description = "自定义页面ID（仅 page_type=custom 且模板ID未提供时定位）",
						example = "202", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（page_type 定位分支使用；宽松解析，负数/非法 → 0）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={id,name,config}（恒 3 键；无匹配 id=0/config 空串）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateDecorationContentSuccessEnvelopeDoc.class,
													ThemePcTemplateAddBizFailEnvelopeDoc.class,
													ThemePcTemplateDecorationContentActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "装修内容（DSL 文本）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":\"3001\",\"name\":\"\",\"config\":\"{"
													+ "\\\"marker\\\":\\\"ECX_SP_WEB_DECORATION_DSL_V1\\\",\\\"id\\\":3001,\\\"components\\\":["
													+ "]}\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配模板（id=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":0,\"name\":\"\",\"config\":\"\"}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.getDecorationContent】\",\"status_code\":500,"
													+ "\"code\":400500}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（种子写入事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.getDecorationContent")
	@GetMapping(value = "/getDecorationContent", name = "获取pc模板装修内容")
	public ApiResult<Map<String, Object>> getDecorationContent(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page_name", required = false, defaultValue = "page") String pageName,
			@Parameter(hidden = true) @RequestParam(value = "theme_pc_template_id", required = false) String themePcTemplateId,
			@Parameter(hidden = true) @RequestParam(value = "page_type", required = false) String pageType,
			@Parameter(hidden = true) @RequestParam(value = "page_id", required = false) String pageId,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				pcTemplateGetDecorationContentService.getDecorationContent(
						companyId,
						requestLang,
						themePcTemplateId,
						pageType,
						pageId,
						parseDistributorIdOrZero(distributorId));
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "保存pc模板内容",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody 类型化 DTO（PcTemplateContentSaveRequest，2 键均 String：theme_pc_template_id/co"
					+ "nfig，未知键忽略）**；JSON 与表单/query 双通道等价；body 整体缺失 → 422「请求体不能为空」。config 为 JSON 字符串：trim 后 rea"
					+ "dTree（缺失/空白/非法 JSON → 422「页面装修内容不合法」）；根数组元素仅 null/对象（否则同文案）；根对象（含「{}」）→ 空块列表（不插入，仅差集清理）。"
					+ "theme_pc_template_id：缺失/空白 → 422「缺少 theme_pc_template_id」；非整数 → 422「theme_pc_template_id"
					+ " 无效」；selectById 不存在/company_id 不符 → 422「页面不存在」。副作用（@Transactional）：逐块 sort_by=下标+1、name "
					+ "置空串——块 id>0（整数或正整数字符串）→ UPDATE（WHERE id+company_id+template_id，影响非 1 → 422「未查询到更新数据」）；否则"
					+ " INSERT 后**回填新 id 进 params**（null 槽位 params={\"id\":新ID}）再 UPDATE；旧行差集**物理 DELETE**。requ"
					+ "estLang 传入但本服务未使用（不写语言分表）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 "
					+ "键）。POST 触发类级 @ShopLog。@Activated(pctemplate.saveTemplateContent) 失败 → HTTP 200 + data.st"
					+ "atus_code=500 + data.code（400500/400002/42014）。",
			operationId = "pctemplate.saveTemplateContent",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePcTemplateContentSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "save-body",
														summary = "更新既有块（config 为 JSON 字符串）",
														value =
														"{\"theme_pc_template_id\":\"201\",\"config\":\"[{\\\"id\\\":3001,\\\"type\\\":\\\"W0002"
														+ "\\\",\\\"data\\\":[{\\\"item_id\\\":4001}]}]\"}"),
												@ExampleObject(
														name = "save-body-empty",
														summary = "根对象 {} → 清空块（差集物理删除）",
														value =
"{\"theme_pc_template_id\":\"201\",\"config\":\"{}\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 ThemePcTemplateContentSaveBizFailData）。@Activated 失败：data.status_code=500 + "
						+ "code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcTemplateContentSaveSuccessEnvelopeDoc.class,
													ThemePcTemplateContentSaveBizFailEnvelopeDoc.class,
													ThemePcTemplateContentSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "config 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"页面装修内容不合法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.saveTemplateContent】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON / 字段类型不匹配（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.saveTemplateContent")
	@PostMapping(value = "/saveTemplateContent", name = "保存pc模板内容")
	public ApiResult<Map<String, Object>> saveTemplateContent(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PcTemplateContentSaveRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		pcTemplateContentSaveService.saveTemplateContent(companyId, requestLang, body);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "pc登录页设置查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "无 query/path/body 入参（company_id 取自 JWT claim）。只读 Redis pc_login_page:{company_id}（compan"
					+ "ysRedisTemplate）：键缺失/空串/「0」/非法 JSON/空对象 → data 恒 4 键全空串 {logo,logo_light,logo_dark,backg"
					+ "round}；命中 JSON 归一化（PcLoginPageSettingGetService.normalizeLoginPageSetting）：logo_light/lo"
					+ "go_dark 空白回退旧版 logo，logo 空白回退 logo_light；非字符串值 toString；未知键丢弃。只读，无写副作用。成功为标准 ApiResult {"
					+ "code:200,msg:success,data}（恒 4 键 String）。@Activated(pctemplate.getLoginPageSetting) 失败 →"
					+ " HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pctemplate.getLoginPageSetting")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 String（未配置/「0」/非法 JSON → 全空串）。参"
						+ "数失败：data.status_code=422（company_id 无效）。@Activated 失败：data.status_code=500 + code（400500"
						+ "/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcLoginPageSettingGetSuccessEnvelopeDoc.class,
													ThemePcLoginPageSettingGetBizFailEnvelopeDoc.class,
													ThemePcLoginPageSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"logo\":\"https://example.com/light.jpg\","
													+ "\"logo_light\":\"https://example.com/light.jpg\",\"logo_dark\":\"https://example.com/dar"
													+ "k.png\",\"background\":\"https://example.com/bg.png\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置/「0」/非法 JSON（4 空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"logo\":\"\",\"logo_light\":\"\",\"logo_dar"
													+ "k\":\"\",\"background\":\"\"}}"),
									@ExampleObject(
											name = "success-legacy-logo",
											summary = "旧版仅 logo（light/dark 回退）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"logo\":\"https://example.com/legacy.jpg\","
													+ "\"logo_light\":\"https://example.com/legacy.jpg\",\"logo_dark\":\"https://example.com/le"
													+ "gacy.jpg\",\"background\":\"https://example.com/bg.png\"}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.getLoginPageSetting】\",\"status_code\":500,"
													+ "\"code\":400500}}")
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.getLoginPageSetting")
	@GetMapping(value = "/loginPage/setting", name = "pc登录页设置查询")
	public ApiResult<Map<String, Object>> getLoginPageSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pcLoginPageSettingGetService.getLoginPageSetting(companyId));
	}

	@Operation(
			summary = "pc登录页设置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody 类型化 DTO（PcLoginPageSettingSaveRequest，4 键全可选 String：logo/logo_light/logo"
					+ "_dark/background，未知键忽略）**；JSON 与表单/query 双通道等价（jsonLike → readValue；否则 parameterMap → co"
					+ "nvertValue，失败回退 Servlet 绑定）。body 整体缺失（空 JSON body / 无参数）→ resolver 422「请求体不能为空」；JSON bod"
					+ "y 非法 JSON/字段类型不匹配 → 真实 400「请求体格式错误」。归一化（SaveService.firstNonBlank）：logo_light=首个非空白(logo"
					+ "_light,logo)；logo_dark=首个非空白(logo_dark,logo)；logo=首个非空白(logo,logo_light)；background null"
					+ "→空串。副作用：Redis SET pc_login_page:{company_id}（companysRedisTemplate，4 键 JSON，无 TTL，无 DB 写"
					+ "入）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog。@"
					+ "Activated(pctemplate.saveLoginPageSetting) 失败 → HTTP 200 + data.status_code=500 + data.c"
					+ "ode（400500/400002/42014）。",
			operationId = "pctemplate.saveLoginPageSetting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePcLoginPageSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "save-body",
														summary = "浅色/深色 logo + 背景",
														value =
														"{\"logo_light\":\"https://example.com/light.jpg\",\"logo_dark\":\"https://example.com/da"
														+ "rk.png\",\"background\":\"https://example.com/bg.png\"}"),
												@ExampleObject(
														name = "save-body-legacy",
														summary = "旧版仅 logo（light/dark 回退）",
														value =
														"{\"logo\":\"https://example.com/legacy.jpg\",\"background\":\"https://example.com/bg.png"
														+ "\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数失败：data.status_code=4"
						+ "22（company_id 无效 / 请求体不能为空）。@Activated 失败：data.status_code=500 + code（400500/400002/4201"
						+ "4）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePcLoginPageSettingSaveSuccessEnvelopeDoc.class,
													ThemePcLoginPageSettingSaveBizFailEnvelopeDoc.class,
													ThemePcLoginPageSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty-body",
											summary = "body 整体缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pctemplate.saveLoginPageSetting】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON / 字段类型不匹配（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pctemplate.saveLoginPageSetting")
	@PostMapping(value = "/loginPage/setting", name = "pc登录页设置保存")
	public ApiResult<Map<String, Object>> saveLoginPageSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PcLoginPageSettingSaveRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		pcLoginPageSettingSaveService.saveLoginPageSetting(companyId, body);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}

	private static long parseDistributorIdOrZero(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v < 0L ? 0L : v;
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static int parsePcTemplateListPageNo(String pageNoStr) {
		String raw = (pageNoStr != null && StringUtils.hasText(pageNoStr)) ? pageNoStr.trim() : "1";
		if (!StringUtils.hasText(raw)) {
			raw = "1";
		}
		try {
			int v = Integer.parseInt(raw.trim());
			if (v < 1) {
				throw new BadRequestException("page_no 无效");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("page_no 无效");
		}
	}

	private static int parsePcTemplateListPageSize(String pageSizeStr) {
		String raw = (pageSizeStr != null && StringUtils.hasText(pageSizeStr)) ? pageSizeStr.trim() : "20";
		if (!StringUtils.hasText(raw)) {
			raw = "20";
		}
		try {
			int v = Integer.parseInt(raw.trim());
			if (v < 1) {
				throw new BadRequestException("page_size 无效");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("page_size 无效");
		}
	}
}
