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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.StoreHomePageService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageCreateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageUpdateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.StoreHomePageUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-内购模版", description = "内购模版（门店首页配置）增删改查（employee purchase store home page）")
@RestController("employeepurchaseStoreHomePageAdminV1")
@RequestMapping("/api/v1")
public class StoreHomePageAdminController {

	private static final String[] CREATE_FIELD_KEYS = {
		"template_name",
		"page_name",
		"page_description",
		"page_share_title",
		"page_share_desc",
		"page_share_imageUrl",
		"is_open"
	};

	private static final String[] UPDATE_FIELD_KEYS = {
		"template_name",
		"page_name",
		"page_description",
		"page_share_title",
		"page_share_desc",
		"page_share_imageUrl",
		"is_open"
	};

	private final StoreHomePageService storeHomePageService;

	public StoreHomePageAdminController(StoreHomePageService storeHomePageService) {
		this.storeHomePageService = storeHomePageService;
	}

	@Operation(
			summary = "内购模版列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id ≤0/非数字 → **BadRequestException** → 200 嵌入 **422**「未激活」（本控制器用 BadRequest 而非 Forbidden，故为 422 不是 403）；company_id 缺失 → NPE → 500。"
							+ "3 个 query 参数：page 默认 1（钳 ≥1）；pageSize 默认 20（钳 1～100）；distributor_id 可选过滤（非数字 → 422「distributor_id 无效」；"
							+ "分销商操作员 operator_type=distributor 时按 JWT distributor_id 隔离，忽略此过滤）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list（模版行 13 键，按 id DESC）+ total_count（总数）。"
							+ "副作用：无写库（只读 selectPage）。"
							+ "@Activated(employeepurchase.store_home_page.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.store_home_page.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（模版行 13 键）+ total_count。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未激活，company_id ≤0/非数字 / distributor_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													StoreHomePageListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													StoreHomePageListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.list + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"template_name\":\"默认模板\","
															+ "\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"page_share_title\":\"内购商城\","
															+ "\"page_share_desc\":\"专属内购优惠\",\"page_share_imageUrl\":\"https://cdn.example.com/share.jpg\","
															+ "\"is_open\":1,\"weapp_customize_page_id\":10,\"created\":1700000000,\"updated\":1700000000}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-not-active",
											summary = "公司未激活（嵌入 422，BadRequest）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"distributor_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.store_home_page.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器 company_id 未激活走 HTTP 200 + data.status_code=422（BadRequest），无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 缺失 → readCompanyId NPE 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.store_home_page.list")
	@GetMapping(value = "/employeepurchase/store-home-page", name = "内购模版列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（默认 1；<1 钳为 1）",
					schema = @Schema(type = "integer", format = "int32", defaultValue = "1"), example = "1")
					@RequestParam(value = "page", defaultValue = "1") int page,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（默认 20；钳制 1～100）",
					schema = @Schema(type = "integer", format = "int32", defaultValue = "20"), example = "20")
					@RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "门店 ID 过滤（可选；非数字 → 422「distributor_id 无效」；分销商操作员忽略此过滤，按 JWT distributor_id 隔离）",
					schema = @Schema(type = "string"), example = "0")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyId(operatorJwt);
		int authDistributorId = resolveAuthDistributorId(operatorJwt, request);
		Integer filterDistributorId = resolveFilterDistributorId(operatorJwt, distributorIdParam);
		page = Math.max(1, page);
		pageSize = Math.max(1, Math.min(100, pageSize));

		Map<String, Object> data = storeHomePageService.getList(companyId, authDistributorId, page, pageSize, filterDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建内购模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id ≤0/非数字 → **BadRequestException** → 200 嵌入 **422**「未激活」（非 403）；company_id 缺失 → NPE → 500。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（**query 覆盖 body**）；仅取 7 键（CREATE_FIELD_KEYS），其余忽略："
							+ "template_name 必填（空 → 422「模版名称不能为空」）；page_name/page_description 必填（空 → 422「页面名称与描述不能为空」）；"
							+ "is_open 可选（归一：null→true，false/0→false，其余→true）；page_share_title/page_share_desc/page_share_imageUrl 可选可空。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即新增模版行（13 键）。"
							+ "副作用（@Transactional）：createCustomizePage（小程序装修页，重复/失败 → 422「创建装修页失败」）+ INSERT employee_purchase_store_home_page。"
							+ "@Activated(employeepurchase.store_home_page.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.store_home_page.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "创建内购模版入参（@FlexibleBody；template_name/page_name/page_description 必填，仅 7 键生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = StoreHomePageCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"template_name\":\"默认模板\",\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"is_open\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即新增模版行（13 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未激活，company_id ≤0/非数字 / 模版名称不能为空 / 页面名称与描述不能为空 / 创建装修页失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													StoreHomePageCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													StoreHomePageCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 13 键模版行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"template_name\":\"默认模板\","
															+ "\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"page_share_title\":null,"
															+ "\"page_share_desc\":null,\"page_share_imageUrl\":null,\"is_open\":1,"
															+ "\"weapp_customize_page_id\":10,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-template-name",
											summary = "模版名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"模版名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "页面名称与描述不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"页面名称与描述不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-active",
											summary = "公司未激活（嵌入 422，BadRequest）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.store_home_page.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器 company_id 未激活走 HTTP 200 + data.status_code=422（BadRequest），无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 缺失 → readCompanyId NPE 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.store_home_page.create")
	@PostMapping(value = "/employeepurchase/store-home-page", name = "创建内购模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyId(operatorJwt);
		int authDistributorId = resolveAuthDistributorId(operatorJwt, request);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> params = pickFields(merged, CREATE_FIELD_KEYS);
		Map<String, Object> data = storeHomePageService.createRow(companyId, authDistributorId, params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "内购模版详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id ≤0/非数字 → **BadRequestException** → 200 嵌入 **422**「未激活」（非 403）；company_id 缺失 → NPE → 500。"
							+ "仅路径 id（**无请求体**）：空白 → 422「id 必传」；非数字 → 422「id 无效」；模版不存在或分销商越权 → 422「未查询到数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即模版行（13 键）。"
							+ "副作用：无写库（只读 requireRow）。"
							+ "@Activated(employeepurchase.store_home_page.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.store_home_page.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即模版行（13 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未激活，company_id ≤0/非数字 / id 必传 / id 无效 / 未查询到数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													StoreHomePageInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													StoreHomePageInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 13 键模版行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"template_name\":\"默认模板\","
															+ "\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"page_share_title\":\"内购商城\","
															+ "\"page_share_desc\":\"专属内购优惠\",\"page_share_imageUrl\":\"https://cdn.example.com/share.jpg\","
															+ "\"is_open\":1,\"weapp_customize_page_id\":10,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-active",
											summary = "公司未激活（嵌入 422，BadRequest）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.store_home_page.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器 company_id 未激活走 HTTP 200 + data.status_code=422（BadRequest），无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 缺失 → readCompanyId NPE 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.store_home_page.info")
	@GetMapping(value = "/employeepurchase/store-home-page/{id}", name = "内购模版详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "模版 ID（数字字符串；空白 → 422「id 必传」；非数字 → 422「id 无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyId(operatorJwt);
		int authDistributorId = resolveAuthDistributorId(operatorJwt, request);
		long parsedId = parseRequiredId(id);
		Map<String, Object> data = storeHomePageService.getById(companyId, authDistributorId, parsedId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新内购模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id ≤0/非数字 → **BadRequestException** → 200 嵌入 **422**「未激活」（非 403）；company_id 缺失 → NPE → 500。"
							+ "路径 id：空白 → 422「id 必传」；非数字 → 422「id 无效」；模版不存在或分销商越权 → 422「未查询到数据」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（**query 覆盖 body**）；仅取 7 键（UPDATE_FIELD_KEYS），**部分更新**仅 present 生效："
							+ "page_name/page_description present 且空白 → 422「页面名称不能为空」/「页面描述不能为空」；is_open 归一；template_name/page_share_* present 即更新。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即更新后模版行（13 键）。"
							+ "副作用（@Transactional）：UPDATE employee_purchase_store_home_page + weapp_customize_page_id>0 时 updateCustomizePage（同步装修页）。"
							+ "@Activated(employeepurchase.store_home_page.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.store_home_page.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新内购模版入参（@FlexibleBody；部分更新，7 键均可选、仅 present 生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = StoreHomePageUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"is_open\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即更新后模版行（13 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未激活，company_id ≤0/非数字 / id 必传 / id 无效 / 未查询到数据 / 页面名称不能为空 / 页面描述不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													StoreHomePageUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													StoreHomePageUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 13 键模版行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"template_name\":\"默认模板\","
															+ "\"page_name\":\"内购首页\",\"page_description\":\"企业内购门店首页\",\"page_share_title\":null,"
															+ "\"page_share_desc\":null,\"page_share_imageUrl\":null,\"is_open\":1,"
															+ "\"weapp_customize_page_id\":10,\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "fail-page-name",
											summary = "页面名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"页面名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-active",
											summary = "公司未激活（嵌入 422，BadRequest）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.store_home_page.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器 company_id 未激活走 HTTP 200 + data.status_code=422（BadRequest），无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 缺失 → readCompanyId NPE 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.store_home_page.update")
	@PutMapping(value = "/employeepurchase/store-home-page/{id}", name = "更新内购模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "模版 ID（数字字符串；空白 → 422「id 必传」；非数字 → 422「id 无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyId(operatorJwt);
		int authDistributorId = resolveAuthDistributorId(operatorJwt, request);
		long parsedId = parseRequiredId(id);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> params = pickFields(merged, UPDATE_FIELD_KEYS);
		Map<String, Object> data = storeHomePageService.updateRow(companyId, authDistributorId, parsedId, params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除内购模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id ≤0/非数字 → **BadRequestException** → 200 嵌入 **422**「未激活」（非 403）；company_id 缺失 → NPE → 500。"
							+ "仅路径 id（**无请求体**）：空白 → 422「id 必传」；非数字 → 422「id 无效」；模版不存在或分销商越权 → 422「未查询到数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（@Transactional）：weapp_customize_page_id>0 时 deleteCustomizePage（小程序装修页）+ deleteById employee_purchase_store_home_page。"
							+ "@Activated(employeepurchase.store_home_page.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.store_home_page.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未激活，company_id ≤0/非数字 / id 必传 / id 无效 / 未查询到数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													StoreHomePageDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													StoreHomePageDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-active",
											summary = "公司未激活（嵌入 422，BadRequest）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.store_home_page.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器 company_id 未激活走 HTTP 200 + data.status_code=422（BadRequest），无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 缺失 → readCompanyId NPE 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.store_home_page.delete")
	@DeleteMapping(value = "/employeepurchase/store-home-page/{id}", name = "删除内购模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "模版 ID（数字字符串；空白 → 422「id 必传」；非数字 → 422「id 无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyId(operatorJwt);
		int authDistributorId = resolveAuthDistributorId(operatorJwt, request);
		long parsedId = parseRequiredId(id);
		Map<String, Object> data = storeHomePageService.deleteRow(companyId, authDistributorId, parsedId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> pickFields(Map<String, Object> merged, String[] keys) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (String k : keys) {
			if (merged.containsKey(k)) {
				out.put(k, merged.get(k));
			}
		}
		return out;
	}

	private static int resolveAuthDistributorId(Map<String, Object> operatorJwt, HttpServletRequest request) {
		if ("distributor".equals(stringOrEmpty(operatorJwt.get("operator_type")))) {
			Object fromJwt = operatorJwt.get("distributor_id");
			if (fromJwt != null) {
				return (int) readLong(fromJwt);
			}
			String fromReq = request.getParameter("distributor_id");
			if (StringUtils.hasText(fromReq)) {
				return (int) readLong(fromReq);
			}
		}
		return 0;
	}

	private static Integer resolveFilterDistributorId(Map<String, Object> operatorJwt, String distributorIdParam) {
		if ("distributor".equals(stringOrEmpty(operatorJwt.get("operator_type")))) {
			return null;
		}
		if (!StringUtils.hasText(distributorIdParam)) {
			return null;
		}
		return (int) readLong(distributorIdParam);
	}

	private static long parseRequiredId(String id) {
		if (!StringUtils.hasText(id)) {
			throw new BadRequestException("id 必传");
		}
		try {
			return Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("id 无效");
		}
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0) {
				merged.put(k, v[0]);
			}
		});
		return merged;
	}

	private static Map<String, Object> requireOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		return operatorJwt;
	}

	private static long readCompanyId(Map<String, Object> operatorJwt) {
		Object co = operatorJwt.get("company_id");
		if (co instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("未激活");
			}
			return v;
		}
		try {
			long v = Long.parseLong(co.toString().trim());
			if (v <= 0L) {
				throw new BadRequestException("未激活");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("未激活");
		}
	}

	private static long readLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	private static String stringOrEmpty(Object raw) {
		return raw == null ? "" : raw.toString().trim();
	}
}
