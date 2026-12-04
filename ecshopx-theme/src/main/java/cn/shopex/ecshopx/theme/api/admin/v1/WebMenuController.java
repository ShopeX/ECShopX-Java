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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuUpdateBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.CreateWebMenuRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.UpdateWebMenuRequest;
import cn.shopex.ecshopx.theme.service.WebMenuCreateService;
import cn.shopex.ecshopx.theme.service.WebMenuDeleteService;
import cn.shopex.ecshopx.theme.service.WebMenuDetailService;
import cn.shopex.ecshopx.theme.service.WebMenuListService;
import cn.shopex.ecshopx.theme.service.WebMenuUpdateService;
import jakarta.servlet.http.HttpServletRequest;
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
@Tag(name = "管理端-Web菜单", description = "Web 端商城菜单与菜单项管理（theme web-menus）")
@RestController("themeAdminV1WebMenu")
@RequestMapping("/api/v1/web-menus")
public class WebMenuController {

	private final WebMenuListService webMenuListService;

	private final WebMenuCreateService webMenuCreateService;

	private final WebMenuDetailService webMenuDetailService;

	private final WebMenuUpdateService webMenuUpdateService;

	private final WebMenuDeleteService webMenuDeleteService;

	@Activated(routeAlias = "webmenu.lists")
	@GetMapping(name = "Web菜单列表")
	public ApiResult<Map<String, Object>> list(
			HttpServletRequest request,
			@RequestParam(value = "page", required = false) String pageParam,
			@RequestParam(value = "page_size", required = false) String pageSizeParam,
			@RequestParam(value = "name", required = false) String nameParam) {
		long companyId = parseCompanyId(request);
		int page = parseOptionalInt(pageParam, 1);
		int pageSize = parseOptionalInt(pageSizeParam, 20);
		String name = StringUtils.hasText(nameParam) ? nameParam.trim() : null;
		return ApiResult.ok(webMenuListService.listMenus(companyId, page, pageSize, name));
	}

	@Activated(routeAlias = "webmenu.create")
	@PostMapping(name = "新建Web菜单")
	public ApiResult<Map<String, Object>> create(
			HttpServletRequest request,
			@FlexibleBody CreateWebMenuRequest body) {
		long companyId = parseCompanyId(request);
		return ApiResult.ok(webMenuCreateService.create(companyId, body));
	}

	@Operation(
			summary = "Web菜单详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ 真实 401 包装 code=401001**，非"
					+ " 422）。路径 id：空白/非整数/≤0 → 422「菜单不存在」；菜单行不存在/跨公司 → 同文案。命中 → data 恒 7 键 {id,name,key,status,"
					+ "created_at,updated_at,items}（时间格式化 yyyy-MM-dd HH:mm:ss，null→null）。items：web_menu_items W"
					+ "HERE menu_id+company_id ORDER BY parent_id,sort,id 升序建树（parent_id null/0 → 根；**父缺失的孤儿节点丢"
					+ "弃**）；节点恒 10 键 {id,parent_id,name,image_url,link_type,link_value,link_extra,sort,status,c"
					+ "hildren}；link_extra DB JSON 解码为对象/数组（空白/非法/标量 → []）；children 递归同构，叶子 []。只读，无写副作用。成功为标准 A"
					+ "piResult {code:200,msg:success,data}。@Activated(webmenu.detail) 失败 → HTTP 200 + data.sta"
					+ "tus_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "webmenu.detail",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "Web 菜单ID（trim 后须正整数；空白/非整数/≤0/行不存在/跨公司 → 422「菜单不存在」）",
						example = "5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 7 键（items 树节点恒 10 键）。参数/业务失败：data.s"
						+ "tatus_code=422（菜单不存在）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuDetailSuccessEnvelopeDoc.class,
													ThemeWebMenuDetailBizFailEnvelopeDoc.class,
													ThemeWebMenuDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两级树（根+子节点）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"name\":\"主导航\",\"key\":\"main\","
													+ "\"status\":1,\"created_at\":\"2026-12-04 10:00:00\",\"updated_at\":\"2026-12-04 12:00:00"
													+ "\",\"items\":[{\"id\":101,\"parent_id\":0,\"name\":\"首页\",\"image_url\":\"https://exampl"
													+ "e.com/menu/home.png\",\"link_type\":\"url\",\"link_value\":\"/index\",\"link_extra\":{},"
													+ "\"sort\":0,\"status\":1,\"children\":[{\"id\":102,\"parent_id\":101,\"name\":\"新品\",\"im"
													+ "age_url\":null,\"link_type\":\"url\",\"link_value\":\"/new\",\"link_extra\":[],\"sort\":"
													+ "1,\"status\":1,\"children\":[]}]}]}}"),
									@ExampleObject(
											name = "success-empty-items",
											summary = "无菜单项（items=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"name\":\"主导航\",\"key\":\"main\","
													+ "\"status\":1,\"created_at\":\"2026-12-04 10:00:00\",\"updated_at\":\"2026-12-04 12:00:00"
													+ "\",\"items\":[]}}"),
									@ExampleObject(
											name = "fail-menu-missing",
											summary = "菜单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
"{\"data\":{\"message\":\"您没有操作权限【webmenu.detail】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 三来源（均 unauthorized=true 包装）：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}；"
								+ "**company_id claim 缺失/空白/非数字/≤0 → message 为「company_id 无效」**（同 401001 包装，非 422）。",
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
											+ "401}}"),
									@ExampleObject(
											name = "unauthorized-company-id",
											summary = "company_id claim 无效（真实 401，非 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"code\":401001,\"status_code\":401}}")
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
	@Activated(routeAlias = "webmenu.detail")
	@GetMapping(value = "/{id}", name = "Web菜单详情")
	public ApiResult<Map<String, Object>> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long companyId = parseCompanyId(request);
		long menuId = parseMenuId(id);
		return ApiResult.ok(webMenuDetailService.detail(menuId, companyId));
	}

	@Operation(
			summary = "编辑Web菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ 真实 401 包装 code=401001**，非"
					+ " 422）。路径 id：空白/非整数/≤0 → 422「菜单不存在」；行不存在/跨公司 → 同文案。**@FlexibleBody 类型化 DTO（UpdateWebMenuR"
					+ "equest，3 键全可选：name/key/status，未知键忽略）**；JSON 与表单/query 双通道等价；body 整体缺失 → 422「请求体不能为空」；非法 "
					+ "JSON/字段类型不匹配 → 真实 400「请求体格式错误」。非 null 才更新：name/key trim 空 → 422「name 不能为空」/「key 不能为空」；ke"
					+ "y 同公司重复（排除自身）→ 422「同一店铺下 key 已存在」；status **无枚举校验**原样存。副作用（@Transactional）：UPDATE web_men"
					+ "us + updated_at=now。成功为标准 ApiResult {code:200,msg:success,data}（toMenuResponse 恒 6 键，时间 "
					+ "yyyy-MM-dd HH:mm:ss）。PUT 触发类级 @ShopLog。@Activated(webmenu.update) 失败 → HTTP 200 + data.s"
					+ "tatus_code=500 + data.code（400500/400002/42014）。",
			operationId = "webmenu.update",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "Web 菜单ID（trim 后须正整数；空白/非整数/≤0/行不存在/跨公司 → 422「菜单不存在」）",
						example = "5", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeWebMenuUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名并启用",
															value = "{\"name\":\"主导航（改）\",\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后菜单恒 6 键。参数/业务失败：data.status_code=4"
						+ "22（文案清单见 ThemeWebMenuUpdateBizFailData）。@Activated 失败：data.status_code=500 + code（400500"
						+ "/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuUpdateSuccessEnvelopeDoc.class,
													ThemeWebMenuUpdateBizFailEnvelopeDoc.class,
													ThemeWebMenuUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"name\":\"主导航（改）\",\"key\":\"main"
													+ "\",\"status\":1,\"created_at\":\"2026-12-04 10:00:00\",\"updated_at\":\"2026-12-04 12:00"
													+ ":00\"}}"),
									@ExampleObject(
											name = "fail-key-dup",
											summary = "key 重复（嵌入 422）",
											value =
"{\"data\":{\"message\":\"同一店铺下 key 已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
"{\"data\":{\"message\":\"您没有操作权限【webmenu.update】\",\"status_code\":500,\"code\":400500}}")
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
						"真实 HTTP 401 三来源（均 unauthorized=true 包装）：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}；"
								+ "**company_id claim 缺失/空白/非数字/≤0 → message 为「company_id 无效」**（同 401001 包装，非 422）。",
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
											+ "401}}"),
									@ExampleObject(
											name = "unauthorized-company-id",
											summary = "company_id claim 无效（真实 401，非 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 唯一键冲突等未捕获异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "webmenu.update")
	@PutMapping(value = "/{id}", name = "编辑Web菜单")
	public ApiResult<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody UpdateWebMenuRequest body) {
		long companyId = parseCompanyId(request);
		long menuId = parseMenuId(id);
		return ApiResult.ok(webMenuUpdateService.update(menuId, companyId, body));
	}

	@Operation(
			summary = "删除Web菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ unauthorized=true → 真实 40"
					+ "1 包装 code=401001**，非 422）。路径 id：空白/非整数/≤0 → 422「菜单不存在」（ResourceException）；菜单行不存在/跨公司 → 同"
					+ "文案。副作用（@Transactional）：物理 DELETE web_menu_items（menu_id+company_id，不校验影响行数）+ web_menus d"
					+ "eleteById。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类级 @"
					+ "ShopLog。@Activated(webmenu.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（4005"
					+ "00/400002/42014）。",
			operationId = "webmenu.delete",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "Web 菜单ID（trim 后须正整数；空白/非整数/≤0/行不存在/跨公司 → 422「菜单不存在」）",
						example = "5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（菜单不存在）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuDeleteSuccessEnvelopeDoc.class,
													ThemeWebMenuDeleteBizFailEnvelopeDoc.class,
													ThemeWebMenuDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-menu-missing",
											summary = "菜单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
"{\"data\":{\"message\":\"您没有操作权限【webmenu.delete】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 三来源（均 unauthorized=true 包装）：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}；"
								+ "**company_id claim 缺失/空白/非数字/≤0 → message 为「company_id 无效」**（同 401001 包装，非 422）。",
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
											+ "401}}"),
									@ExampleObject(
											name = "unauthorized-company-id",
											summary = "company_id claim 无效（真实 401，非 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"code\":401001,\"status_code\":401}}")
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
	@Activated(routeAlias = "webmenu.delete")
	@DeleteMapping(value = "/{id}", name = "删除Web菜单")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long companyId = parseCompanyId(request);
		long menuId = parseMenuId(id);
		webMenuDeleteService.delete(menuId, companyId);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	private static long parseCompanyId(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		Object companyIdClaim = jwt.get("company_id");
		if (companyIdClaim == null) {
			throw new UnauthorizedException("company_id 无效");
		}
		long companyId;
		if (companyIdClaim instanceof Number n) {
			companyId = n.longValue();
		} else if (companyIdClaim instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new UnauthorizedException("company_id 无效");
			}
		} else {
			throw new UnauthorizedException("company_id 无效");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("company_id 无效");
		}
		return companyId;
	}

	private static long parseMenuId(String id) {
		if (!StringUtils.hasText(id)) {
			throw new ResourceException("菜单不存在");
		}
		try {
			long menuId = Long.parseLong(id.trim());
			if (menuId <= 0L) {
				throw new ResourceException("菜单不存在");
			}
			return menuId;
		} catch (NumberFormatException ex) {
			throw new ResourceException("菜单不存在");
		}
	}

	private static int parseOptionalInt(String raw, int defaultValue) {
		if (!StringUtils.hasText(raw)) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> map) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> entry : map.entrySet()) {
			out.put(String.valueOf(entry.getKey()), entry.getValue());
		}
		return out;
	}
}
