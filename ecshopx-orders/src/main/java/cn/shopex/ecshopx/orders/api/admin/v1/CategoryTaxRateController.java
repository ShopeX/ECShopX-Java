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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCategoryTaxRateUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminCreateService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminDeleteService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminDetailService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminListService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminUpdateService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-分类税率", description = "分类税率列表/详情/新增/修改/删除（orders admin category-taxrate）")
@RestController("ordersAdminV1CategoryTaxRate")
@RequestMapping("/api/v1/order/category-taxrate")
public class CategoryTaxRateController {

	private final CategoryTaxRateAdminCreateService categoryTaxRateAdminCreateService;
	private final CategoryTaxRateAdminUpdateService categoryTaxRateAdminUpdateService;
	private final CategoryTaxRateAdminDetailService categoryTaxRateAdminDetailService;
	private final CategoryTaxRateAdminListService categoryTaxRateAdminListService;
	private final CategoryTaxRateAdminDeleteService categoryTaxRateAdminDeleteService;

	public CategoryTaxRateController(CategoryTaxRateAdminCreateService categoryTaxRateAdminCreateService,
			CategoryTaxRateAdminUpdateService categoryTaxRateAdminUpdateService,
			CategoryTaxRateAdminDetailService categoryTaxRateAdminDetailService,
			CategoryTaxRateAdminListService categoryTaxRateAdminListService,
			CategoryTaxRateAdminDeleteService categoryTaxRateAdminDeleteService) {
		this.categoryTaxRateAdminCreateService = categoryTaxRateAdminCreateService;
		this.categoryTaxRateAdminUpdateService = categoryTaxRateAdminUpdateService;
		this.categoryTaxRateAdminDetailService = categoryTaxRateAdminDetailService;
		this.categoryTaxRateAdminListService = categoryTaxRateAdminListService;
		this.categoryTaxRateAdminDeleteService = categoryTaxRateAdminDeleteService;
	}

	@Operation(
			summary = "分类税率列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参 query 4 键：page（可选，缺省 1；非数字/空白 → 1；<1 → 1）、page_size（可选，缺省 20；非数字/空白 → 20；<1 → 20）、"
							+ "sales_party_id（可选，trim 非空白 → LIKE %v% 模糊匹配）、tax_rate_type（可选，trim 非空白 → 精确匹配）。无 body。"
							+ "查询 category_tax_rate（company_id + 过滤，ORDER BY id DESC，LIMIT page_size OFFSET (page-1)*page_size）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 {list,total_count}："
							+ "total_count=当前页行数 list.size()（**非全局总数**，现实现无 COUNT 查询）；"
							+ "list 元素恒 9 键（8 键行视图 + sales_party_info）；sales_party_info：sales_party_id 解析数字且 invoice_seller 命中"
							+ "（IN ids ORDER BY id DESC LIMIT 20，现实现未附加 company_id 条件）→ 13 键销售方对象；查无/非数字 → [] 空数组；"
							+ "空页 {list:[],total_count:0}。"
							+ "副作用：无（只读 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。"
							+ "本端点无业务 422 文案（page/page_size 非法静默回退缺省）。"
							+ "@Activated(get.category.taxrate.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "get.category.taxrate.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 {list,total_count}（total_count 为当前页行数）。"
								+ "本端点无业务 422 文案；@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCategoryTaxRateListSuccessEnvelopeDoc.class,
													OrdersCategoryTaxRateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中列表（行 9 键，sales_party_info 13 键对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"sales_party_id\":\"1\",\"tax_rate_type\":\"SPECIFIED\",\"category_ids\":\"[1,2]\","
															+ "\"invoice_tax_rate\":\"13%\",\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"sales_party_info\":{\"id\":1,\"company_id\":1,\"seller_name\":\"张三\",\"payee\":\"李四\","
															+ "\"reviewer\":\"王五\",\"seller_company_name\":\"示例科技有限公司\","
															+ "\"seller_tax_no\":\"91310000MA1FL0000X\",\"seller_bank_name\":\"示例银行上海分行\","
															+ "\"seller_bank_account\":\"6222000000000000\",\"seller_phone\":\"021-00000000\","
															+ "\"seller_address\":\"上海市示例路 1 号\",\"created_at\":1700000000,\"updated_at\":1700000000}}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-noinfo",
											summary = "销售方查无/非数字（sales_party_info 空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":2,\"company_id\":1,"
															+ "\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"ALL\",\"category_ids\":null,"
															+ "\"invoice_tax_rate\":\"6%\",\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"sales_party_info\":[]}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空页（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【get.category.taxrate.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "get.category.taxrate.list")
	@GetMapping(value = "/list", name = "分类税率列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getTaxRateList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（可选，缺省 1；非数字/空白 → 1；<1 → 1）",
					schema = @Schema(type = "string", defaultValue = "1"), example = "1")
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageStr,
			@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
					description = "每页行数（可选，缺省 20；非数字/空白 → 20；<1 → 20；无上限校验）",
					schema = @Schema(type = "string", defaultValue = "20"), example = "20")
			@RequestParam(name = "page_size", required = false, defaultValue = "20") String pageSizeStr,
			@Parameter(in = ParameterIn.QUERY, name = "sales_party_id", required = false,
					description = "销售方 ID 过滤（可选；trim 非空白 → LIKE %v% 模糊匹配；空白不过滤）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "sales_party_id", required = false) String salesPartyId,
			@Parameter(in = ParameterIn.QUERY, name = "tax_rate_type", required = false,
					description = "税率分类过滤（可选；trim 非空白 → 精确匹配，如 ALL/SPECIFIED；空白不过滤）",
					schema = @Schema(type = "string"), example = "SPECIFIED")
			@RequestParam(name = "tax_rate_type", required = false) String taxRateType) {
		long companyId = readCompanyIdFromJwt(request);
		int page = parseIntDefault(pageStr, 1);
		if (page < 1) {
			page = 1;
		}
		int pageSize = parseIntDefault(pageSizeStr, 20);
		if (pageSize < 1) {
			pageSize = 20;
		}
		Optional<String> salesPartyIdLike = StringUtils.hasText(salesPartyId)
				? Optional.of(salesPartyId.trim())
				: Optional.empty();
		Optional<String> taxRateTypeEq = StringUtils.hasText(taxRateType)
				? Optional.of(taxRateType.trim())
				: Optional.empty();
		return ApiResult.ok(categoryTaxRateAdminListService.getTaxRateList(companyId, salesPartyIdLike,
				taxRateTypeEq, page, pageSize));
	}

	@Operation(
			summary = "分类税率详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "方法内不读取 JWT company_id（无方法级 401 包装形态）；按 id 全局查找税率行（repository 现实现未附加 company_id 条件）。"
							+ "入参仅 path id：trim 后 Long.parseLong，非数字/空白 → 嵌入 422「未找到分类税率信息」；行查无 → 同文案。无 query/body。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键行视图（id/company_id 数字；"
							+ "category_ids JSON 文本或 null；invoice_tax_rate 原值含 %；created_at/updated_at Unix 秒）。"
							+ "副作用：无（只读 1 次 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。本方法无 @Activated。",
			operationId = "order.category.taxrate.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键行视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：未找到分类税率信息（id 非数字/空白/行查无）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCategoryTaxRateDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情命中（data 8 键，category_ids JSON 文本）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"SPECIFIED\",\"category_ids\":\"[1,2]\","
															+ "\"invoice_tax_rate\":\"13%\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "success-all",
											summary = "全部商品税率行（category_ids null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,"
															+ "\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"ALL\",\"category_ids\":null,"
															+ "\"invoice_tax_rate\":\"6%\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非数字/行查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未找到分类税率信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/info/{id}", name = "分类税率详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getTaxRateDetail(
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "分类税率行 ID（path 必填；trim 后 Long.parseLong，非数字/空白/行查无 → 嵌入 422「未找到分类税率信息」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id) {
		Map<String, Object> data = categoryTaxRateAdminDetailService.getTaxRateDetail(id);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "新增分类税率",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "company_id 由 JWT 覆写。请求 4 用户键均必填：sales_party_id（销售方 ID，缺失/null/空串 → 嵌入 422「销售方不能为空」；不 trim 原值存储）、"
							+ "tax_rate_type（税率分类，域枚举 ALL/SPECIFIED，代码不强制白名单；缺失/null/空串 → 422「税率分类不能为空」）、"
							+ "invoice_tax_rate（发票税率，去 % 后须 1-2 位整数 + 可选 1-2 位小数且 0..100，否则 422「税率格式错误」/「税率超出范围」；原值含 % 存储；"
							+ "缺失/null/空串 → 422「发票税率不能为空」）、category_ids（**键必须存在**：缺失 → 非 SPECIFIED 422「请求体缺少 category_ids」/"
							+ "SPECIFIED 422「指定分类税率时，分类不能为空」；值须数组（元素数字或数字字符串，否则 422「category_ids 格式错误」）；"
							+ "SPECIFIED 须非空数组；非 SPECIFIED 可 null；空数组存 \"[]\" 且分类回写空集合 → 422「未查询到更新数据」回滚；"
							+ "query/form 通道用 category_ids[]=1&category_ids[]=2 括号数组形式）。"
							+ "重复校验（company+sales_party_id+tax_rate_type，SPECIFIED 加 category_ids JSON 精确匹配）→ 422「分类税率已存在」；"
							+ "占用校验（items_category.invoice_tax_rate_id>0 且 category_id 等于 JSON 字符串，现实现按字符串等值比较）命中 → "
							+ "422「以下分类已绑定发票税率：{分类名、…}」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键新建行视图（id/company_id 数字；"
							+ "category_ids JSON 文本或 null；invoice_tax_rate 原值；created_at/updated_at 本次写入 Unix 秒）。"
							+ "副作用（@Transactional）：INSERT category_tax_rate（id null/≤0 → 422「创建失败」）；"
							+ "category_ids 键存在且 JSON 非 null 非空时逐分类 UPDATE items_category SET invoice_tax_rate_id/invoice_tax_rate/updated；"
							+ "无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.category.taxrate.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "新增分类税率请求体（4 键均必填，可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 4 键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCategoryTaxRateCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-specified",
														summary = "指定分类税率",
														value = "{\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"SPECIFIED\","
																+ "\"invoice_tax_rate\":\"13%\",\"category_ids\":[1,2]}"),
												@ExampleObject(
														name = "body-all",
														summary = "全部商品税率（category_ids 键须在，值可 null）",
														value = "{\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"ALL\","
																+ "\"invoice_tax_rate\":\"6%\",\"category_ids\":null}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键新建行视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：销售方不能为空 / 税率分类不能为空 /"
								+ " 发票税率不能为空 / 请求体缺少 category_ids / 指定分类税率时，分类不能为空 / category_ids 格式错误 /"
								+ " 税率格式错误 / 税率超出范围 / 分类税率已存在 / 以下分类已绑定发票税率：{分类名列表} / 创建失败 / 未查询到更新数据。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCategoryTaxRateCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-specified",
											summary = "指定分类税率创建成功（data 8 键，category_ids JSON 文本）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"SPECIFIED\",\"category_ids\":\"[1,2]\","
															+ "\"invoice_tax_rate\":\"13%\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "success-all",
											summary = "全部商品税率创建成功（category_ids null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,"
															+ "\"sales_party_id\":\"SP001\",\"tax_rate_type\":\"ALL\",\"category_ids\":null,"
															+ "\"invoice_tax_rate\":\"6%\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "fail-salesparty",
											summary = "销售方缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"销售方不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rate-format",
											summary = "税率格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"税率格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同销售方同类型已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"分类税率已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "分类已绑定其他发票税率（嵌入 422，文案含分类名）",
											value = "{\"data\":{\"message\":\"以下分类已绑定发票税率：示例分类\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "sales_party_id", required = false,
				description = "销售方 ID（query/form 通道；业务必填非空，JSON body 同名键优先覆盖；缺失/null/空串 → 嵌入 422「销售方不能为空」）",
				schema = @Schema(type = "string"), example = "SP001"),
		@Parameter(in = ParameterIn.QUERY, name = "tax_rate_type", required = false,
				description = "税率分类（query/form 通道；业务必填，ALL/SPECIFIED；缺失/null/空串 → 嵌入 422「税率分类不能为空」）",
				schema = @Schema(type = "string"), example = "SPECIFIED"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_tax_rate", required = false,
				description = "发票税率（query/form 通道；业务必填，去 % 后 1-2 位整数 + 可选 1-2 位小数且 0..100；缺失/null/空串 → 嵌入 422「发票税率不能为空」）",
				schema = @Schema(type = "string"), example = "13%"),
		@Parameter(in = ParameterIn.QUERY, name = "category_ids", required = false,
				description = "分类 ID 数组（query/form 通道用 category_ids[]=1&category_ids[]=2 括号数组形式；键必须存在，SPECIFIED 须非空数组）",
				schema = @Schema(type = "string"), example = "1")
	})
	@PostMapping(value = "/create", name = "新增分类税率", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createTaxRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = categoryTaxRateAdminCreateService.createTaxRate(companyId, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "修改分类税率",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参：path id 必填（trim 后 Long.parseLong，非数字/空白 → 嵌入 422「id 格式错误」）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "company_id 由 JWT 覆写。**部分更新**，4 用户键均可选，仅更新出现的键：sales_party_id（String.valueOf 原样存储，null → 置 null）、"
							+ "tax_rate_type（ALL/SPECIFIED；改为 ALL 时全局唯一校验，findFirstByTaxRateTypeAll 现实现无 company 过滤，"
							+ "他行已存在 ALL → 422「全部分类税率配置已存在」）、invoice_tax_rate（**更新无格式/范围校验**，原样存储含 %，区别于新增）、"
							+ "category_ids（数组形态：元素数字/数字字符串，否则 422「category_ids 格式错误」；绑定其他税率的分类 → "
							+ "422「以下分类已绑定发票税率：{分类名列表}」；先清本税率旧绑定再回写新分类，空数组 → 422「未查询到更新数据」；存 JSON 文本；"
							+ "非数组形态（字符串/null）原样存储，不清税不回写；query/form 用 category_ids[] 括号数组）。"
							+ "行查无/更新后重读查无 → 422「未查询到更新数据」（repository 按 id 全局查找，现实现未附加 company_id 条件）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键更新后重读行视图（updated_at 本次写入 Unix 秒）。"
							+ "副作用：category_ids 数组分支 UPDATE items_category 清旧绑定（invoice_tax_rate_id=0/invoice_tax_rate=\"0\"）+ 逐分类回写新绑定"
							+ "（回写值取本次 invoice_tax_rate，未传则 null）；UPDATE category_tax_rate 部分列 + updated_at；"
							+ "服务方法无 @Transactional（现实现）；无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(update.category.taxrate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "update.category.taxrate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "修改分类税率请求体（部分更新，4 键均可选，仅更新出现的键；可改经 query/form 传递，JSON body 同名键覆盖 query/form；body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCategoryTaxRateUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-rate",
														summary = "仅改税率",
														value = "{\"invoice_tax_rate\":\"9%\"}"),
												@ExampleObject(
														name = "body-categories",
														summary = "改分类集合（清旧绑定并回写）",
														value = "{\"category_ids\":[1,2,3],\"invoice_tax_rate\":\"13%\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键更新后行视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：id 格式错误 / category_ids 格式错误 /"
								+ " 以下分类已绑定发票税率：{分类名列表} / 全部分类税率配置已存在 / 未查询到更新数据（行查无/空数组回写/重读查无）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCategoryTaxRateUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCategoryTaxRateUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 8 键，updated_at 本次写入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"sales_party_id\":\"1\",\"tax_rate_type\":\"SPECIFIED\",\"category_ids\":\"[1,2,3]\","
															+ "\"invoice_tax_rate\":\"13%\",\"created_at\":1700000000,\"updated_at\":1700000100}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "分类已绑定其他税率（嵌入 422，文案含分类名）",
											value = "{\"data\":{\"message\":\"以下分类已绑定发票税率：示例分类\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-all-exists",
											summary = "改为 ALL 但全局已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"全部分类税率配置已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "行查无/空数组回写（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【update.category.taxrate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "sales_party_id", required = false,
				description = "销售方 ID（query/form 通道；可选，出现即更新；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "tax_rate_type", required = false,
				description = "税率分类（query/form 通道；可选，ALL/SPECIFIED；改为 ALL 触发全局唯一校验）",
				schema = @Schema(type = "string"), example = "SPECIFIED"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_tax_rate", required = false,
				description = "发票税率（query/form 通道；可选，更新无格式校验，原样存储含 %）",
				schema = @Schema(type = "string"), example = "13%"),
		@Parameter(in = ParameterIn.QUERY, name = "category_ids", required = false,
				description = "分类 ID 数组（query/form 通道用 category_ids[]=1&category_ids[]=2 括号数组形式；可选，数组形态触发清旧绑定/回写）",
				schema = @Schema(type = "string"), example = "1")
	})
	@Activated(routeAlias = "update.category.taxrate")
	@PostMapping(value = "/update/{id}", name = "修改分类税率", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateTaxRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "分类税率行 ID（path 必填；trim 后 Long.parseLong，非数字/空白 → 嵌入 422「id 格式错误」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long rateId;
		try {
			rateId = Long.parseLong(id == null ? "" : id.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("id 格式错误");
		}
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		merged.put("company_id", companyId);
		Map<String, Object> data = categoryTaxRateAdminUpdateService.updateTaxRate(companyId, rateId, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "删除分类税率",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参仅 path id：trim 后 Long.parseLong，非数字/空白 → 嵌入 422「id 格式错误」。无 query/body。"
							+ "服务：按 id 查找税率行（repository 现实现未附加 company_id 条件），查无 → 422「未查询到更新数据」；"
							+ "tax_rate_type≠ALL 时 category_ids 须非 null 字符串、trim 非空、可解析为非空数字 JSON 数组"
							+ "（任一不满足 → 422「未查询到更新数据」），并按分类集合清税（items_category 行查无 → 422「未查询到更新数据」）；"
							+ "ALL 跳过分类清税直接删除。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（布尔，固定 true）。"
							+ "副作用（@Transactional）：非 ALL 逐分类 UPDATE items_category SET invoice_tax_rate_id=0/invoice_tax_rate=\"0\"/updated"
							+ "+ DELETE category_tax_rate 行；无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(delete.category.taxrate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "delete.category.taxrate")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：id 格式错误 / 未查询到更新数据"
								+ "（税率行查无 / category_ids 缺失・空白・非法 JSON・空数组 / 分类行查无）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCategoryTaxRateDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCategoryTaxRateDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "税率行/分类行查无或 category_ids 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【delete.category.taxrate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "delete.category.taxrate")
	@PostMapping(value = "/delete/{id}", name = "删除分类税率", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteTaxRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "分类税率行 ID（path 必填；trim 后 Long.parseLong，非数字/空白 → 嵌入 422「id 格式错误」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id) {
		long rateId;
		try {
			rateId = Long.parseLong(id == null ? "" : id.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("id 格式错误");
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = categoryTaxRateAdminDeleteService.deleteTaxRate(companyId, rateId);
		return ApiResult.ok(data);
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static int parseIntDefault(String s, int dflt) {
		if (s == null || s.isBlank()) {
			return dflt;
		}
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return dflt;
		}
	}
}
