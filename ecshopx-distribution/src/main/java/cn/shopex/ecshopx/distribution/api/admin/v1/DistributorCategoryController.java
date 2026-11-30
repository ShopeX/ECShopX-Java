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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryCreateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryResourceFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCategoryUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.service.DistributorCategoryService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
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

@Tag(name = "管理端-店铺分类", description = "店铺分类列表、详情、新增、更新与删除（distribution distributor category）")
@AdminAuth
@ShopLog
@RestController("distributionAdminV1DistributorCategory")
@RequestMapping("/api/v1/distributor")
public class DistributorCategoryController {

	private static final String NO_UPDATE_DATA_FOUND_MSG = "未查询到更新数据";

	private final CompanysActivationService companysActivationService;
	private final DistributorCategoryService distributorCategoryService;

	public DistributorCategoryController(
			CompanysActivationService companysActivationService,
			DistributorCategoryService distributorCategoryService) {
		this.companysActivationService = companysActivationService;
		this.distributorCategoryService = distributorCategoryService;
	}

	@Operation(
			summary = "获取店铺分类列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级无 @DingoResponse** → 控制器 readCompanyId JWT 属性非 Map → UnauthorizedException →"
							+ " 真实 401 平铺 {code:401,msg:未登录}（区别于过滤器 Dingo 401）。"
							+ "company_id 非数值 → NumberFormatException → 500；公司不存在/禁用 → ForbiddenException →"
							+ " 真实 403 平铺 {code:403,msg:未激活或者被禁止登入}。"
							+ "page/pageSize **业务必填**（query，手动从 parameterMap 读取，非 @RequestParam）：缺键 → HTTP 200"
							+ " {data:{message:请填写页码/请填写每页长度,status_code:422}}；值空/「0」/非数值 → 缺省 page=1、pageSize=20；"
							+ "(page-1)*pageSize<0 → 200 嵌入 422「Offset must be a positive integer or zero, X given」。"
							+ "category_name 可选 String，非空时按名称 LIKE 模糊（转义 %/_）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Integer）+ list（行恒 6 键，created 倒序）。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）；本方法无 @Activated。",
			operationId = "distribution.category.list",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "page",
						required = true,
						description = "页码（业务必填，缺键报「请填写页码」；空/「0」/非数值缺省 1；(page-1)*pageSize<0 报 Offset 错误）",
						example = "1",
						schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "pageSize",
						required = true,
						description = "每页长度（业务必填，缺键报「请填写每页长度」；空/「0」/非数值缺省 20；无上限校验）",
						example = "20",
						schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count（Integer）+ list（行 6 键见"
								+ " DistributionCategoryListRow）。分页校验失败也走 HTTP 200：data.status_code=422"
								+ "（请填写页码 / 请填写每页长度 / Offset must be a positive integer or zero, X given）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCategoryListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 6 键 + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"category_id\":1,\"company_id\":1,\"category_name\":\"服装\","
															+ "\"category_code\":\"DC123456\",\"created\":1700000000,"
															+ "\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "缺 page 键（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请填写页码\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "缺 pageSize 键（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写每页长度\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-offset",
											summary = "(page-1)*pageSize<0（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"Offset must be a positive integer or zero, -20 given\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级无 @DingoResponse）→ 平铺 ApiResult {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCategoryUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器/拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（平铺 code=401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403 平铺 ApiResult（NON_NULL，data 省略）：AdminAuth 拦截器 checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」；或公司不存在/禁用（assertShopOperatorCompanyActive"
								+ " ForbiddenException，类级无 @DingoResponse）→「未激活或者被禁止登入」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-interceptor",
											summary = "AdminAuth 拦截器 checkUserAuth 失败",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"),
									@ExampleObject(
											name = "forbidden-company",
											summary = "公司不存在/禁用（业务 ForbiddenException）",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/category", name = "获取店铺分类列表")
	public ResponseEntity<?> getCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "category_name",
							description = "店铺分类名称（可选，非空时 LIKE 模糊匹配，转义 %/_）",
							example = "服装",
							schema = @Schema(type = "string"))
					@RequestParam(value = "category_name", required = false) String categoryName) {
		long companyId = readCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Pagination pagination = parseRequiredPagination(request);
		if (pagination.validationMessage() != null) {
			return ResponseEntity.ok(dingoValidation422(pagination.validationMessage()));
		}
		Map<String, Object> data =
				distributorCategoryService.list(companyId, pagination.page(), pagination.pageSize(), categoryName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取店铺分类详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级无 @DingoResponse** → readCompanyId JWT 属性非 Map → 真实 401 平铺 {code:401,msg:未登录}。"
							+ "company_id 非数值 → 500；公司不存在/禁用 → 真实 403 平铺 {code:403,msg:未激活或者被禁止登入}。"
							+ "路径 categoryId（String，tryParseCategoryId 宽松解析 Long）：空白/非数值 → data=[]（空数组，仍 HTTP 200 成功）；"
							+ "分类不存在（getInfo selectOne 命中 null → Map.of()）→ data=[]；命中 → data=分类行（恒 6 键）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：6 键行对象 或 []（空数组）。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）；本方法无 @Activated。",
			operationId = "distribution.category.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。标准 ApiResult code=200、msg=success；data 两形态：命中为分类行（6 键见 DistributionCategoryListRow），"
								+ "categoryId 空白/非数值或分类不存在为 []（空数组）。无嵌入 422（区别于删除/更新）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "命中分类（data 为 6 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":1,\"company_id\":1,"
															+ "\"category_name\":\"服装\",\"category_code\":\"DC123456\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "categoryId 非数值/分类不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器 Dingo 信封（无 code 键）；"
								+ "控制器 JWT 属性非 Map（类级无 @DingoResponse）→ 平铺 ApiResult {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCategoryUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器/拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（平铺 code=401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403 平铺 ApiResult（NON_NULL，data 省略）：AdminAuth 拦截器 checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」；或公司不存在/禁用 →「未激活或者被禁止登入」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-interceptor",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"),
									@ExampleObject(
											name = "forbidden-company",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/category/{categoryId}", name = "获取店铺分类详情")
	public ResponseEntity<?> getCategoryInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "categoryId",
							required = true,
							description = "分类 ID（字符串，宽松解析 Long；空白/非数值或分类不存在 → data=[]）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("categoryId") String categoryId) {
		long companyId = readCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Optional<Long> idOpt = tryParseCategoryId(categoryId);
		if (idOpt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		Map<String, Object> row = distributorCategoryService.getInfo(companyId, idOpt.get());
		if (row.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "新增店铺分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级无 @DingoResponse** → readCompanyId JWT 属性非 Map → 真实 401 平铺 {code:401,msg:未登录}。"
							+ "company_id 非数值 → 500；公司不存在/禁用 → 真实 403 平铺 {code:403,msg:未激活或者被禁止登入}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：仅读取 category_name（必填，trim 后非空；"
							+ "空/空白 → HTTP 200 {data:{message:请填写店铺分类名称,status_code:422}}）。"
							+ "双通道：JSON content-type 时 mergeInput 先取请求参数（query/form）再 putAll(body)（body 优先），category_name 同名 query 与 body 等价。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 直接为分类行（恒 6 键）**，非列表包装。"
							+ "副作用：@Transactional 插入 distribution_distributor_category；category_code=4 随机字节→8 位大写十六进制；"
							+ "created/updated=当前 Unix 秒；DataIntegrityViolationException → ResourceException「数据保存失败」→ 真实 422 平铺 {code:422,msg}。"
							+ "本方法无 @Activated。",
			operationId = "distribution.category.create",
			requestBody =
					@RequestBody(
							required = false,
							description = "新增分类入参（@FlexibleBody；category_name 必填，亦可经同名 query 传入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionCategoryCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"category_name\":\"服装\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 直接为分类行（6 键见 DistributionCategoryListRow）。"
								+ "category_name 空/空白也走 HTTP 200：data.status_code=422（请填写店铺分类名称）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCategoryCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新建分类行（6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":1,\"company_id\":1,"
															+ "\"category_name\":\"服装\",\"category_code\":\"DC123456\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "category_name 空/空白（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请填写店铺分类名称\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器 Dingo 信封（无 code 键）；"
								+ "控制器 JWT 属性非 Map（类级无 @DingoResponse）→ 平铺 ApiResult {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCategoryUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器/拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（平铺 code=401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403 平铺 ApiResult（NON_NULL，data 省略）：AdminAuth 拦截器 checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」；或公司不存在/禁用 →「未激活或者被禁止登入」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-interceptor",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"),
									@ExampleObject(
											name = "forbidden-company",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422 平铺 ApiResult（类级无 @DingoResponse，ResourceException ann==null）："
								+ "插入违反数据完整性（DataIntegrityViolationException）→「数据保存失败」。NON_NULL data 省略。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryResourceFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "resource-fail",
												value = "{\"code\":422,\"msg\":\"数据保存失败\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/category", name = "新增店铺分类")
	public ResponseEntity<?> createCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> merged = mergeInput(request, body);
		String categoryName = stringParam(merged, "category_name");
		if (!StringUtils.hasText(categoryName)) {
			return ResponseEntity.ok(dingoValidation422("请填写店铺分类名称"));
		}
		Map<String, Object> data = distributorCategoryService.create(companyId, categoryName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新店铺分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级无 @DingoResponse** → readCompanyId JWT 属性非 Map → 真实 401 平铺 {code:401,msg:未登录}。"
							+ "company_id 非数值 → 500；公司不存在/禁用 → 真实 403 平铺 {code:403,msg:未激活或者被禁止登入}。"
							+ "路径 categoryId（String，tryParseCategoryId 宽松解析 Long）：空白/非数值 → HTTP 200 嵌入 422「未查询到更新数据」；"
							+ "分类不存在（service.update selectOne 命中 null）→ 同样 200 嵌入 422「未查询到更新数据」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：category_name、category_code 均必填 trim 非空；"
							+ "空/空白 → HTTP 200 嵌入 422「请填写店铺分类名称」/「请填写分类编号」。双通道：JSON 时 query/form 与 body 同名等价（body 优先）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 直接为分类行（恒 6 键）**。"
							+ "副作用：@Transactional 更新 category_name/category_code（trim）、updated=当前 Unix 秒；"
							+ "DataIntegrityViolationException → ResourceException「数据保存失败」（控制器仅捕获「未查询到更新数据」，此文案再抛）→ 真实 422 平铺 {code:422,msg}。"
							+ "本方法无 @Activated。",
			operationId = "distribution.category.update",
			requestBody =
					@RequestBody(
							required = false,
							description = "更新分类入参（@FlexibleBody；category_name、category_code 必填，亦可经同名 query 传入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionCategoryUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"category_name\":\"服装\",\"category_code\":\"DC123456\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 直接为分类行（6 键见 DistributionCategoryListRow）。"
								+ "校验/不存在也走 HTTP 200：data.status_code=422（未查询到更新数据 / 请填写店铺分类名称 / 请填写分类编号）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCategoryUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后分类行（6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":1,\"company_id\":1,"
															+ "\"category_name\":\"服装\",\"category_code\":\"DC123456\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "categoryId 非数值/分类不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "category_name 空/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写店铺分类名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "category_code 空/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写分类编号\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器 Dingo 信封（无 code 键）；"
								+ "控制器 JWT 属性非 Map（类级无 @DingoResponse）→ 平铺 ApiResult {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCategoryUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器/拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（平铺 code=401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403 平铺 ApiResult（NON_NULL，data 省略）：AdminAuth 拦截器 checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」；或公司不存在/禁用 →「未激活或者被禁止登入」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-interceptor",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"),
									@ExampleObject(
											name = "forbidden-company",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422 平铺 ApiResult（类级无 @DingoResponse，ResourceException ann==null）："
								+ "更新违反数据完整性（DataIntegrityViolationException）→「数据保存失败」（控制器再抛）。NON_NULL data 省略。"
								+ "注意「未查询到更新数据」「请填写店铺分类名称」「请填写分类编号」走 HTTP 200 嵌入 422，不在此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryResourceFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "resource-fail",
												value = "{\"code\":422,\"msg\":\"数据保存失败\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/category/{categoryId}", name = "更新店铺分类")
	public ResponseEntity<?> updateCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "categoryId",
							required = true,
							description = "分类 ID（字符串，宽松解析 Long；空白/非数值或分类不存在 → 200 嵌入 422「未查询到更新数据」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("categoryId") String categoryId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Optional<Long> idOpt = tryParseCategoryId(categoryId);
		if (idOpt.isEmpty()) {
			return ResponseEntity.ok(dingoValidation422(NO_UPDATE_DATA_FOUND_MSG));
		}
		Map<String, Object> merged = mergeInput(request, body);
		String categoryName = stringParam(merged, "category_name");
		if (!StringUtils.hasText(categoryName)) {
			return ResponseEntity.ok(dingoValidation422("请填写店铺分类名称"));
		}
		String categoryCode = stringParam(merged, "category_code");
		if (!StringUtils.hasText(categoryCode)) {
			return ResponseEntity.ok(dingoValidation422("请填写分类编号"));
		}
		try {
			Map<String, Object> data =
					distributorCategoryService.update(companyId, idOpt.get(), categoryName, categoryCode);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			if (NO_UPDATE_DATA_FOUND_MSG.equals(ex.getMessage())) {
				return ResponseEntity.ok(dingoValidation422(NO_UPDATE_DATA_FOUND_MSG));
			}
			throw ex;
		}
	}

	@Operation(
			summary = "删除店铺分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级无 @DingoResponse** → readCompanyId JWT 属性非 Map → 真实 401 平铺 {code:401,msg:未登录}。"
							+ "company_id 非数值 → 500；公司不存在/禁用 → 真实 403 平铺 {code:403,msg:未激活或者被禁止登入}。"
							+ "路径 categoryId（String，tryParseCategoryId 宽松解析 Long）：null/空白/非数值 → HTTP 200"
							+ " {data:{message:分类不存在,status_code:422}}；分类不存在（service.delete selectOne 命中 null）→ 同样 200 嵌入 422「分类不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：@Transactional 按 company_id + category_id 删除 distribution_distributor_category 行；"
							+ "DataIntegrityViolationException → ResourceException「数据保存失败」（控制器仅捕获「分类不存在」，此文案再抛）→ 真实 422 平铺 {code:422,msg}。"
							+ "本方法无 @Activated。",
			operationId = "distribution.category.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "categoryId 空白/非数值或分类不存在也走 HTTP 200：data.status_code=422（分类不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCategoryDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "categoryId 非数值/分类不存在（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"分类不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器 Dingo 信封（无 code 键）；"
								+ "控制器 JWT 属性非 Map（类级无 @DingoResponse）→ 平铺 ApiResult {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCategoryUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器/拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（平铺 code=401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403 平铺 ApiResult（NON_NULL，data 省略）：AdminAuth 拦截器 checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」；或公司不存在/禁用 →「未激活或者被禁止登入」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-interceptor",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"),
									@ExampleObject(
											name = "forbidden-company",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422 平铺 ApiResult（类级无 @DingoResponse，ResourceException ann==null）："
								+ "删除违反数据完整性（DataIntegrityViolationException）→「数据保存失败」（控制器再抛）。NON_NULL data 省略。"
								+ "注意「分类不存在」走 HTTP 200 嵌入 422，不在此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryResourceFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "resource-fail",
												value = "{\"code\":422,\"msg\":\"数据保存失败\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/category/{categoryId}", name = "删除店铺分类")
	public ResponseEntity<?> deleteCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "categoryId",
							required = true,
							description = "分类 ID（字符串，宽松解析 Long；空白/非数值或分类不存在 → 200 嵌入 422「分类不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("categoryId") String categoryId) {
		long companyId = readCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Optional<Long> idOpt = tryParseCategoryId(categoryId);
		if (idOpt.isEmpty()) {
			return ResponseEntity.ok(dingoValidation422("分类不存在"));
		}
		try {
			distributorCategoryService.delete(companyId, idOpt.get());
		} catch (ResourceException ex) {
			if ("分类不存在".equals(ex.getMessage())) {
				return ResponseEntity.ok(dingoValidation422("分类不存在"));
			}
			throw ex;
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		return toLong(ud.get("company_id"));
	}

	private static Pagination parseRequiredPagination(HttpServletRequest request) {
		Map<String, String[]> pm = request.getParameterMap();
		if (!pm.containsKey("page")) {
			return Pagination.invalid("请填写页码");
		}
		if (!pm.containsKey("pageSize")) {
			return Pagination.invalid("请填写每页长度");
		}
		String pageTrim = trimOrEmpty(request.getParameter("page"));
		String pageSizeTrim = trimOrEmpty(request.getParameter("pageSize"));
		int page = isFalsyForPagination(pageTrim) ? 1 : parseIntOrDefault(pageTrim, 1);
		int pageSize = isFalsyForPagination(pageSizeTrim) ? 20 : parseIntOrDefault(pageSizeTrim, 20);
		long offsetBase = (page - 1L) * (long) pageSize;
		if (offsetBase < 0) {
			return Pagination.invalid("Offset must be a positive integer or zero, " + offsetBase + " given");
		}
		return Pagination.valid(page, pageSize);
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static String stringParam(Map<String, Object> merged, String key) {
		Object v = merged.get(key);
		return v == null ? null : v.toString();
	}

	private static Optional<Long> tryParseCategoryId(String categoryId) {
		if (categoryId == null) {
			return Optional.empty();
		}
		String trimmed = categoryId.trim();
		if (!StringUtils.hasText(trimmed)) {
			return Optional.empty();
		}
		try {
			return Optional.of(Long.parseLong(trimmed));
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	private static Map<String, Object> dingoValidation422(String message) {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("message", message);
		inner.put("status_code", 422);
		Map<String, Object> dingoStyle = new LinkedHashMap<>();
		dingoStyle.put("data", inner);
		return dingoStyle;
	}

	private static String trimOrEmpty(String s) {
		return s == null ? "" : s.trim();
	}

	private static boolean isFalsyForPagination(String trimmed) {
		return trimmed.isEmpty() || "0".equals(trimmed);
	}

	private static int parseIntOrDefault(String s, int defaultVal) {
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return defaultVal;
		}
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

	private record Pagination(int page, int pageSize, String validationMessage) {

		static Pagination valid(int page, int pageSize) {
			return new Pagination(page, pageSize, null);
		}

		static Pagination invalid(String message) {
			return new Pagination(1, 20, message);
		}
	}
}
