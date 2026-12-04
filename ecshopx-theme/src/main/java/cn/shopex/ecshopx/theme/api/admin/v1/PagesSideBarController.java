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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarGetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarGetInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarGetInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarUpdateBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeSideBarListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.CreatePagesSideBarRequest;
import cn.shopex.ecshopx.theme.service.PagesSideBarCreateService;
import cn.shopex.ecshopx.theme.service.PagesSideBarDeleteService;
import cn.shopex.ecshopx.theme.service.PagesSideBarGetInfoService;
import cn.shopex.ecshopx.theme.service.PagesSideBarListService;
import cn.shopex.ecshopx.theme.service.PagesSideBarUpdateService;
import cn.shopex.ecshopx.theme.service.dto.PagesSideBarListCriteria;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.LinkedHashMap;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-侧边栏", description = "小程序侧边栏设置增删改查（theme sidebar）")
@RestController("themeAdminV1PagesSideBar")
@RequestMapping("/api/v1/sidebar")
public class PagesSideBarController {

	private final PagesSideBarCreateService pagesSideBarCreateService;

	private final PagesSideBarUpdateService pagesSideBarUpdateService;

	private final PagesSideBarListService pagesSideBarListService;

	private final PagesSideBarGetInfoService pagesSideBarGetInfoService;

	private final PagesSideBarDeleteService pagesSideBarDeleteService;

	@Operation(
			summary = "侧边栏列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "page/pageSize **必填**（空白 → 422 固定英文 The page field is required. / The page size field is "
					+ "required.）；trim parseInt 非整数 → The page/page size must be an integer.；<1 → must be at le"
					+ "ast 1.；pageSize>50 → The page size may not be greater than 50.可选过滤：regionauth_id/id（Long"
					+ ".parseLong 非 0 才过滤，非法/0/空白 → 忽略）；name（trim 非空白 → LIKE %name%，转义 \\%_）；page_type（trim 非空白"
					+ " → pages LIKE %,page_type,%）。查询 WHERE company_id+可选过滤 ORDER BY id DESC；total_count=selec"
					+ "tCount；total=0 → list=[]；分页不重复计数。行恒 8 键 {id,company_id,regionauth_id,name,pages,disabled"
					+ ",created,updated}（**无 setting**；pages 空白 → 空串否则去首尾逗号拆数组保留空元素；disabled 输出 0/1 整数）。只读，无写副作"
					+ "用。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}。@Activated(pages.sideba"
					+ "r.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLo"
					+ "g。",
			operationId = "pages.sidebar.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填；空白 → 422 The page field is required.；非整数/<1 → 对应英文文案）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填；空白/非整数/<1 → 对应英文文案；>50 → The page size may not be greater than 50.）",
						example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY, required = false,
						description = "区域ID过滤（非 0 整数才过滤；0/非法/空白 → 忽略）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "id", in = ParameterIn.QUERY, required = false,
						description = "侧边栏ID过滤（非 0 整数才过滤；0/非法/空白 → 忽略）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(name = "name", in = ParameterIn.QUERY, required = false,
						description = "名称模糊过滤（trim 非空白 → LIKE %name%）",
						example = "首页", schema = @Schema(type = "string")),
				@Parameter(name = "page_type", in = ParameterIn.QUERY, required = false,
						description = "页面类型过滤（trim 非空白 → pages LIKE %,page_type,%）",
						example = "index", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 8 键；total=0 时 l"
						+ "ist=[]）。参数失败：data.status_code=422（分页固定英文文案 / company_id 无效）。@Activated 失败：data.status_co"
						+ "de=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeSideBarListSuccessEnvelopeDoc.class,
													ThemeSideBarListBizFailEnvelopeDoc.class,
													ThemeSideBarListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（pages 已拆数组，disabled=0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":12,\"com"
													+ "pany_id\":1,\"regionauth_id\":0,\"name\":\"首页侧边栏\",\"pages\":[\"index\",\"goods_detail\""
													+ "],\"disabled\":0,\"created\":1764892800,\"updated\":1764979200}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page-required",
											summary = "page 缺失（嵌入 422，固定英文）",
											value = "{\"data\":{\"message\":\"The page field is required.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.sidebar.list】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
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
	@Activated(routeAlias = "pages.sidebar.list")
	@GetMapping(value = "/list", name = "侧边栏列表")
	public ApiResult<Map<String, Object>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(value = "regionauth_id", required = false) String regionauthIdParam,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idParam,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String nameParam,
			@Parameter(hidden = true) @RequestParam(value = "page_type", required = false) String pageTypeParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		if (!StringUtils.hasText(pageParam)) {
			throw new BadRequestException("The page field is required.");
		}
		if (!StringUtils.hasText(pageSizeParam)) {
			throw new BadRequestException("The page size field is required.");
		}
		int page;
		int pageSize;
		try {
			page = Integer.parseInt(pageParam.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The page must be an integer.");
		}
		try {
			pageSize = Integer.parseInt(pageSizeParam.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The page size must be an integer.");
		}
		if (page < 1) {
			throw new BadRequestException("The page must be at least 1.");
		}
		if (pageSize < 1) {
			throw new BadRequestException("The page size must be at least 1.");
		}
		if (pageSize > 50) {
			throw new BadRequestException("The page size may not be greater than 50.");
		}

		Long regionauthIdForFilter = null;
		if (StringUtils.hasText(regionauthIdParam)) {
			try {
				long v = Long.parseLong(regionauthIdParam.trim());
				if (v != 0L) {
					regionauthIdForFilter = v;
				}
			} catch (NumberFormatException ex) {
				// keep null, same as optional id strategy on PagesAdPlace
			}
		}
		Long idForFilter = null;
		if (StringUtils.hasText(idParam)) {
			try {
				long v = Long.parseLong(idParam.trim());
				if (v != 0L) {
					idForFilter = v;
				}
			} catch (NumberFormatException ex) {
				// keep null
			}
		}
		String nameForFilter = null;
		if (StringUtils.hasText(nameParam)) {
			nameForFilter = nameParam.trim();
		}
		String pagesContainsInnerForFilter = null;
		if (StringUtils.hasText(pageTypeParam)) {
			pagesContainsInnerForFilter = "," + pageTypeParam.trim() + ",";
		}

		PagesSideBarListCriteria criteria = PagesSideBarListCriteria.builder()
				.companyId(companyId)
				.regionauthId(regionauthIdForFilter)
				.id(idForFilter)
				.nameContains(nameForFilter)
				.pagesContainsInner(pagesContainsInnerForFilter)
				.build();

		return ApiResult.ok(pagesSideBarListService.getList(criteria, page, pageSize));
	}

	@Operation(
			summary = "侧边栏详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "路径 id：String 接收，trim 后 Long.parseLong 且 >0 才查询；**空白/非整数/≤0 → 200 成功 data=[]**；行不存在/跨公司 →"
					+ " data=[]。命中 → 恒 7 键 {id,company_id,regionauth_id,name,pages,disabled,setting}（**不含 creat"
					+ "ed/updated**；regionauth_id null→0、disabled null→false）；pages 非空白逗号串 → 去首尾逗号后 split(\",\""
					+ ") 字符串数组（保留空元素），空白/null 保持原值。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data}。@Activa"
					+ "ted(pages.sidebar.getInfo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/40000"
					+ "2/42014）。类级 @ShopLog。",
			operationId = "pages.sidebar.getInfo",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "侧边栏ID（trim 后须正整数才查询；空白/非整数/≤0 → 200 data=[]）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=详情行恒 7 键或 []（id 非法/行不存在）。参数失败：data.st"
						+ "atus_code=422（company_id 无效）。@Activated 失败：data.status_code=500 + code（400500/400002/420"
						+ "14）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeSideBarGetInfoSuccessEnvelopeDoc.class,
													ThemeSideBarGetInfoBizFailEnvelopeDoc.class,
													ThemeSideBarGetInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（7 键，pages 已拆数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":1,\"regionauth_id\""
													+ ":0,\"name\":\"首页侧边栏\",\"pages\":[\"index\",\"goods_detail\"],\"disabled\":false,\"settin"
													+ "g\":\"{\\\"items\\\":[{\\\"text\\\":\\\"客服\\\",\\\"type\\\":\\\"contact\\\"}]}\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 非法/行不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.sidebar.getInfo】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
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
	@Activated(routeAlias = "pages.sidebar.getInfo")
	@GetMapping(value = "/{id}", name = "侧边栏详情")
	public ApiResult<Object> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		Long sidebarIdResolved = tryParseStrictPositiveLongPathId(id);
		if (sidebarIdResolved == null) {
			return ApiResult.ok(Collections.emptyList());
		}
		long sidebarId = sidebarIdResolved;
		Object data = pagesSideBarGetInfoService.getInfo(companyId, sidebarId);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "pages.sidebar.create")
	@PostMapping(name = "创建侧边栏")
	public ApiResult<Map<String, Object>> create(
			HttpServletRequest request, @Valid @FlexibleBody CreatePagesSideBarRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pagesSideBarCreateService.create(companyId, body));
	}

	@Operation(
			summary = "更新侧边栏",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "路径 id：trim 空白 → 422「id 不能为空」；整数 → WHERE id=数值；**非整数 → 原样字符串参数绑定 WHERE id={0}**（通常无行 → 42"
					+ "2「未查询到更新数据」）。**@FlexibleBody(required=false) Map**：JSON 与表单/query 双通道合并，body 可缺省（空更新仅刷 u"
					+ "pdated）。白名单列（键存在且非 null 才生效）：regionauth_id/name/pages/disabled/setting；**company_id 恒强制为"
					+ " JWT 值**；未知键忽略。name trim 空白 → 422「名称不能为空」（i18n）。pages：数组（元素仅字符串/整数；全空 → 422「关联页面不能为空」；非法"
					+ "元素 → 422「关联页面数组元素须为字符串或整数」）或逗号串（全空白同「不能为空」）；其他类型 → 422「关联页面须为数组或字符串」；数组归一化存「,a,b,」。非空 pa"
					+ "ges 冲突校验：regionauth_id>0 用之否则回读既有行区域；同公司+区域+启用行（排除自身）pages token 命中 → 422「{token列表}不可以重复"
					+ "配置」。disabled：true/\"true\"/非0数字 → true 其余 parseBoolean；regionauth_id >0 取值否则 0；setting S"
					+ "tring.valueOf 原样。副作用（@Transactional）：UPDATE pages_side_bar（行不存在 → 422「未查询到更新数据」）+ update"
					+ "d=now，selectById 回读。成功为标准 ApiResult {code:200,msg:success,data}（恒 7 键，**pages 存储原样逗号串不拆数"
					+ "组**）。PUT 触发类级 @ShopLog。@Activated(pages.sidebar.update) 失败 → HTTP 200 + data.status_code"
					+ "=500 + data.code（400500/400002/42014）。",
			operationId = "pages.sidebar.update",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "侧边栏ID（trim 空白 → 422「id 不能为空」；非整数原样绑定查询，通常 422「未查询到更新数据」）",
						example = "12", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "可缺省（空更新仅刷 updated）；JSON 与表单/query 双通道合并",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeSideBarUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名+页面数组+设置",
															value =
															"{\"name\":\"首页侧边栏（改）\",\"pages\":[\"index\",\"goods_detail\"],\"disabled\":false,\"setti"
															+ "ng\":\"{\\\"items\\\":[{\\\"text\\\":\\\"客服\\\",\\\"type\\\":\\\"contact\\\"}]}\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后行恒 7 键（pages 原样逗号串）。参数/业务失败：data.s"
						+ "tatus_code=422（文案清单见 ThemeSideBarUpdateBizFailData）。@Activated 失败：data.status_code=500 +"
						+ " code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeSideBarUpdateSuccessEnvelopeDoc.class,
													ThemeSideBarUpdateBizFailEnvelopeDoc.class,
													ThemeSideBarUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（7 键，pages 原样）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":1,\"regionauth_id\""
													+ ":0,\"name\":\"首页侧边栏（改）\",\"pages\":\",index,goods_detail,\",\"disabled\":false,\"setting"
													+ "\":\"{\\\"items\\\":[{\\\"text\\\":\\\"客服\\\",\\\"type\\\":\\\"contact\\\"}]}\"}}"),
									@ExampleObject(
											name = "fail-pages-conflict",
											summary = "页面冲突（嵌入 422）",
											value = "{\"data\":{\"message\":\"index不可以重复配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.sidebar.update】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
	@Activated(routeAlias = "pages.sidebar.update")
	@PutMapping(value = "/{id}", name = "更新侧边栏")
	public ApiResult<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pagesSideBarUpdateService.update(companyId, id, body));
	}

	@Operation(
			summary = "删除侧边栏",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "路径 id：String 接收，trim 后 Long.parseLong 且 >0 才执行删除；**空白/非整数/≤0 → 直接 200 {status:true}（幂等成功"
					+ "，无删除）**。副作用（@Transactional）：物理 DELETE pages_side_bar WHERE company_id+id（**不校验影响行数**，行不存"
					+ "在/跨公司也返回成功）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类级"
					+ " @ShopLog。@Activated(pages.sidebar.delete) 失败 → HTTP 200 + data.status_code=500 + data.c"
					+ "ode（400500/400002/42014）。",
			operationId = "pages.sidebar.delete",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "侧边栏ID（trim 后须为正整数才删除；空白/非整数/≤0 → 200 {status:true} 幂等成功，无操作）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（id 非法/行不存在同样此形态）。参数失败：d"
						+ "ata.status_code=422（company_id 无效）。@Activated 失败：data.status_code=500 + code（400500/4000"
						+ "02/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeSideBarDeleteSuccessEnvelopeDoc.class,
													ThemeSideBarDeleteBizFailEnvelopeDoc.class,
													ThemeSideBarDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（含幂等成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.sidebar.delete】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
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
	@Activated(routeAlias = "pages.sidebar.delete")
	@DeleteMapping(value = "/{id}", name = "删除侧边栏")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		Long sidebarIdResolved = tryParseStrictPositiveLongPathId(id);
		if (sidebarIdResolved == null) {
			return ApiResult.ok(Map.of("status", Boolean.TRUE));
		}
		pagesSideBarDeleteService.delete(companyId, sidebarIdResolved.longValue());
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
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

	private static Long tryParseStrictPositiveLongPathId(String idParam) {
		if (idParam == null || !StringUtils.hasText(idParam)) {
			return null;
		}
		try {
			long v = Long.parseLong(idParam.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException ex) {
			return null;
		}
	}
}
