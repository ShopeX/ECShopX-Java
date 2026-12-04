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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemUpdateBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemSortBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemSortSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemSortBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeWebMenuItemSortActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.CreateWebMenuItemRequest;
import cn.shopex.ecshopx.theme.service.WebMenuItemBatchSortService;
import cn.shopex.ecshopx.theme.service.WebMenuItemCreateService;
import cn.shopex.ecshopx.theme.service.WebMenuItemDeleteService;
import cn.shopex.ecshopx.theme.service.WebMenuItemUpdateService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-Web菜单项", description = "Web 端商城菜单项增删改与排序（theme web-menus items）")
@RestController("themeAdminV1WebMenuItem")
@RequestMapping("/api/v1/web-menus/{menuId}/items")
public class WebMenuItemController {

	private final WebMenuItemCreateService webMenuItemCreateService;

	private final WebMenuItemUpdateService webMenuItemUpdateService;

	private final WebMenuItemDeleteService webMenuItemDeleteService;

	private final WebMenuItemBatchSortService webMenuItemBatchSortService;

	@Activated(routeAlias = "webmenu.items.create")
	@PostMapping(name = "新增Web菜单项")
	public ApiResult<Map<String, Object>> create(
			HttpServletRequest request,
			@PathVariable("menuId") String menuId,
			@FlexibleBody CreateWebMenuItemRequest body) {
		long companyId = parseCompanyId(request);
		return ApiResult.ok(webMenuItemCreateService.create(parsePathId(menuId), companyId, body));
	}

	@Operation(
			summary = "Web菜单项排序",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ 真实 401 包装 code=401001**，非"
					+ " 422）。路径 menuId：空白/非整数 → 按 0 查询；菜单行不存在/跨公司 → 422「菜单不存在」。**@FlexibleBody(required=false) "
					+ "JsonNode**：取值优先级 body.sorts 非 null → body.items 非 null → body 本身数组/对象；标量/缺失 → 无操作成功。数组形态"
					+ " [{id,sort}]（非对象/无 id 跳过；sort asInt 缺省 0；同 id 后者覆盖）；对象形态 {\"菜单项ID\":排序值}（仅纯数字键，值 asInt 缺"
					+ "省 0）。副作用（@Transactional）：逐对 UPDATE web_menu_items sort+updated_at=now（**项不存在/跨菜单/跨公司跳过不报"
					+ "错**；空对集直接成功）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。PUT 触发类级 @"
					+ "ShopLog。@Activated(webmenu.items.sort) 失败 → HTTP 200 + data.status_code=500 + data.code（"
					+ "400500/400002/42014）。",
			operationId = "webmenu.items.sort",
			parameters = {
				@Parameter(name = "menuId", in = ParameterIn.PATH, required = true,
						description = "所属 Web 菜单ID（空白/非整数 → 按 0 查询；行不存在/跨公司 → 422「菜单不存在」）",
						example = "5", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "可缺省（无操作成功）；sorts/items 键或直接数组/纯数字键对象",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeWebMenuItemSortBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "sort-body-array",
														summary = "sorts 数组形态",
														value = "{\"sorts\":[{\"id\":101,\"sort\":1},{\"id\":102,\"sort\":2}]}"),
												@ExampleObject(
														name = "sort-body-map",
														summary = "直接对象形态（纯数字键=菜单项ID）",
														value = "{\"101\":1,\"102\":2}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（空对集/全部跳过同形）。参数/业务失败：dat"
						+ "a.status_code=422（菜单不存在）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuItemSortSuccessEnvelopeDoc.class,
													ThemeWebMenuItemSortBizFailEnvelopeDoc.class,
													ThemeWebMenuItemSortActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "排序成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-menu-missing",
											summary = "菜单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【webmenu.items.sort】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readTree 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
	@Activated(routeAlias = "webmenu.items.sort")
	@PutMapping(value = "/sort", name = "Web菜单项排序")
	public ApiResult<Map<String, Object>> batchSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("menuId") String menuId,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		long companyId = parseCompanyId(request);
		webMenuItemBatchSortService.batchSort(parsePathId(menuId), companyId, body);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "编辑Web菜单项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ 真实 401 包装 code=401001**，非"
					+ " 422）。路径 menuId/itemId：空白/非整数 → 按 0 查询；行不存在/跨菜单/跨公司 → 422「菜单项不存在」。**@FlexibleBody(requir"
					+ "ed=false) Map**：JSON 与表单/query 双通道合并，body 可缺省（空更新仅刷 updated_at）；**containsKey 即生效（null 值"
					+ "也归一化）**；未知键忽略。parent_id toLong（null/非法→0）：=自身 → 422「parent_id 不能指向自身」；>0 同菜单无此父 → 422「父级"
					+ "菜单项不存在」（不防深层环）。name trim 空 → 422「菜单项名称不能为空」；image_url trim 空→null；link_type trim 空→url（无"
					+ "枚举）；link_value 空串→null（不 trim）；link_extra 字符串原样/Map/List 序列化（null/标量/空白串→null）；sort/stat"
					+ "us toInt（null/非法→0，无枚举校验）。副作用（@Transactional）：UPDATE web_menu_items + updated_at=now。成功为"
					+ "标准 ApiResult {code:200,msg:success,data}（toFlatResponse 恒 12 键平铺，link_extra 解码，时间 yyyy-M"
					+ "M-dd HH:mm:ss）。PUT 触发类级 @ShopLog。@Activated(webmenu.items.update) 失败 → HTTP 200 + data.s"
					+ "tatus_code=500 + data.code（400500/400002/42014）。",
			operationId = "webmenu.items.update",
			parameters = {
				@Parameter(name = "menuId", in = ParameterIn.PATH, required = true,
						description = "所属 Web 菜单ID（空白/非整数 → 按 0 查询 → 422「菜单项不存在」）",
						example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "itemId", in = ParameterIn.PATH, required = true,
						description = "菜单项ID（空白/非整数 → 按 0 查询；行不存在/跨菜单/跨公司 → 422「菜单项不存在」）",
						example = "101", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "可缺省（空更新仅刷 updated_at）；JSON 与表单/query 双通道合并；containsKey 即生效",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeWebMenuItemUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名+链接+排序",
															value = "{\"name\":\"首页（改）\",\"link_value\":\"/index\",\"sort\":1,\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后菜单项恒 12 键。参数/业务失败：data.status_code"
						+ "=422（文案清单见 ThemeWebMenuItemUpdateBizFailData）。@Activated 失败：data.status_code=500 + code（"
						+ "400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuItemUpdateSuccessEnvelopeDoc.class,
													ThemeWebMenuItemUpdateBizFailEnvelopeDoc.class,
													ThemeWebMenuItemUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（12 键平铺）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":101,\"menu_id\":5,\"parent_id\":0,\"n"
													+ "ame\":\"首页（改）\",\"image_url\":\"https://example.com/menu/home.png\",\"link_type\":\"url"
													+ "\",\"link_value\":\"/index\",\"link_extra\":{},\"sort\":1,\"status\":1,\"created_at\":\""
													+ "2026-12-04 10:00:00\",\"updated_at\":\"2026-12-04 12:00:00\"}}"),
									@ExampleObject(
											name = "fail-parent-self",
											summary = "parent_id 指向自身（嵌入 422）",
											value = "{\"data\":{\"message\":\"parent_id 不能指向自身\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【webmenu.items.update】\",\"status_code\":500,\"code\":40"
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
	@Activated(routeAlias = "webmenu.items.update")
	@PutMapping(value = "/{itemId}", name = "编辑Web菜单项")
	public ApiResult<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("menuId") String menuId,
			@Parameter(hidden = true) @PathVariable("itemId") String itemId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyId(request);
		return ApiResult.ok(webMenuItemUpdateService.update(
				parsePathId(itemId), parsePathId(menuId), companyId, body == null ? Map.of() : body));
	}

	@Operation(
			summary = "删除Web菜单项",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map、compan"
					+ "y_id 缺失/空白字符串/非数字/≤0 → **UnauthorizedException「company_id 无效」→ 真实 401 包装 code=401001**，非"
					+ " 422）。路径 menuId/itemId：String 接收，空白/非整数 → **按 0 处理**（查询无行 → 422「菜单项不存在」）；项不存在/跨菜单/跨公司 → "
					+ "同文案。副作用（@Transactional）：物理 DELETE web_menu_items **本项+全部后代**（同菜单同公司全量行按 parent_id 建索引，栈式"
					+ "收集去重防环；WHERE id IN）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DEL"
					+ "ETE 触发类级 @ShopLog。@Activated(webmenu.items.delete) 失败 → HTTP 200 + data.status_code=500 "
					+ "+ data.code（400500/400002/42014）。",
			operationId = "webmenu.items.delete",
			parameters = {
				@Parameter(name = "menuId", in = ParameterIn.PATH, required = true,
						description = "所属 Web 菜单ID（空白/非整数 → 按 0 查询 → 422「菜单项不存在」）",
						example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "itemId", in = ParameterIn.PATH, required = true,
						description = "菜单项ID（空白/非整数 → 按 0 查询；行不存在/跨菜单/跨公司 → 422「菜单项不存在」）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（菜单项不存在）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeWebMenuItemDeleteSuccessEnvelopeDoc.class,
													ThemeWebMenuItemDeleteBizFailEnvelopeDoc.class,
													ThemeWebMenuItemDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（含后代，status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-item-missing",
											summary = "菜单项不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单项不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【webmenu.items.delete】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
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
	@Activated(routeAlias = "webmenu.items.delete")
	@DeleteMapping(value = "/{itemId}", name = "删除Web菜单项")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("menuId") String menuId,
			@Parameter(hidden = true) @PathVariable("itemId") String itemId) {
		long companyId = parseCompanyId(request);
		webMenuItemDeleteService.delete(parsePathId(itemId), parsePathId(menuId), companyId);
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

	private static long parsePathId(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 0L;
		}
		try {
			return Long.parseLong(raw.trim());
		} catch (NumberFormatException ex) {
			return 0L;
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
