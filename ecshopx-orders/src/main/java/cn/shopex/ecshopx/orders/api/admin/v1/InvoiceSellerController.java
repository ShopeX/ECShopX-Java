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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSellerUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminCreateService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminDetailService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminListService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminUpdateService;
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
import org.springframework.http.ResponseEntity;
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
@Tag(name = "管理端-发票销售方", description = "发票销售方列表/详情/新增/修改（orders admin invoice-seller）")
@RestController("ordersAdminV1InvoiceSeller")
@RequestMapping("/api/v1/order/invoice-seller")
public class InvoiceSellerController {

	private final InvoiceSellerAdminCreateService invoiceSellerAdminCreateService;
	private final InvoiceSellerAdminUpdateService invoiceSellerAdminUpdateService;
	private final InvoiceSellerAdminDetailService invoiceSellerAdminDetailService;
	private final InvoiceSellerAdminListService invoiceSellerAdminListService;

	public InvoiceSellerController(
			InvoiceSellerAdminCreateService invoiceSellerAdminCreateService,
			InvoiceSellerAdminUpdateService invoiceSellerAdminUpdateService,
			InvoiceSellerAdminDetailService invoiceSellerAdminDetailService,
			InvoiceSellerAdminListService invoiceSellerAdminListService) {
		this.invoiceSellerAdminCreateService = invoiceSellerAdminCreateService;
		this.invoiceSellerAdminUpdateService = invoiceSellerAdminUpdateService;
		this.invoiceSellerAdminDetailService = invoiceSellerAdminDetailService;
		this.invoiceSellerAdminListService = invoiceSellerAdminListService;
	}

	@Operation(
			summary = "发票销售方列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参 query 4 键：page（可选，缺省 1；非数字/空白 → 1；<1 → 1）、page_size（可选，缺省 20；非数字/空白 → 20；<1 → 20；无上限校验）、"
							+ "seller_company_name（可选，trim 非空白 → LIKE %v% 模糊匹配）、seller_tax_no（可选，trim 非空白 → 精确匹配）。无 body。"
							+ "查询 invoice_seller（company_id + 过滤，ORDER BY id DESC，LIMIT page_size OFFSET (page-1)*page_size）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 {list,total_count}："
							+ "total_count=当前页行数 list.size()（**非全局总数**，现实现无 COUNT 查询）；list 元素恒 13 键行视图；空页 {list:[],total_count:0}。"
							+ "副作用：无（只读 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。"
							+ "本端点无业务 422 文案（page/page_size 非法静默回退缺省）。"
							+ "@Activated(get.invoice.seller.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "get.invoice.seller.list")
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
													OrdersInvoiceSellerListSuccessEnvelopeDoc.class,
													OrdersInvoiceSellerListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中列表（行 13 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"company_id\":1,\"seller_name\":\"张三\","
															+ "\"payee\":\"李四\",\"reviewer\":\"王五\",\"seller_company_name\":\"示例科技有限公司\","
															+ "\"seller_tax_no\":\"91310000MA1FL0000X\",\"seller_bank_name\":\"示例银行上海分行\","
															+ "\"seller_bank_account\":\"6222000000000000\",\"seller_phone\":\"021-00000000\","
															+ "\"seller_address\":\"上海市示例路 1 号\",\"created_at\":1700000000,\"updated_at\":1700000000}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空页（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【get.invoice.seller.list】\","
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
	@Activated(routeAlias = "get.invoice.seller.list")
	@GetMapping(value = "/list", name = "发票销售方列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getSellerList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（可选，缺省 1；非数字/空白 → 1；<1 → 1）",
					schema = @Schema(type = "string", defaultValue = "1"), example = "1")
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageStr,
			@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
					description = "每页行数（可选，缺省 20；非数字/空白 → 20；<1 → 20；无上限校验）",
					schema = @Schema(type = "string", defaultValue = "20"), example = "20")
			@RequestParam(name = "page_size", required = false, defaultValue = "20") String pageSizeStr,
			@Parameter(in = ParameterIn.QUERY, name = "seller_company_name", required = false,
					description = "销售方名称过滤（可选；trim 非空白 → LIKE %v% 模糊匹配；空白不过滤）",
					schema = @Schema(type = "string"), example = "示例科技")
			@RequestParam(name = "seller_company_name", required = false) String sellerCompanyName,
			@Parameter(in = ParameterIn.QUERY, name = "seller_tax_no", required = false,
					description = "销售方税号过滤（可选；trim 非空白 → 精确匹配；空白不过滤）",
					schema = @Schema(type = "string"), example = "91310000MA1FL0000X")
			@RequestParam(name = "seller_tax_no", required = false) String sellerTaxNo) {
		long companyId = readCompanyIdFromJwt(request);
		int page = parseIntDefault(pageStr, 1);
		if (page < 1) {
			page = 1;
		}
		int pageSize = parseIntDefault(pageSizeStr, 20);
		if (pageSize < 1) {
			pageSize = 20;
		}
		Optional<String> sellerCompanyNameLike = StringUtils.hasText(sellerCompanyName)
				? Optional.of(sellerCompanyName.trim())
				: Optional.empty();
		Optional<String> sellerTaxNoEq = StringUtils.hasText(sellerTaxNo)
				? Optional.of(sellerTaxNo.trim())
				: Optional.empty();
		return ApiResult.ok(invoiceSellerAdminListService.getSellerList(companyId, sellerCompanyNameLike,
				sellerTaxNoEq, page, pageSize));
	}

	@Operation(
			summary = "发票销售方详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "方法内不读取 JWT company_id（无方法级 401 包装形态）；按 id 全局查找销售方行（repository 现实现未附加 company_id 条件）。"
							+ "入参仅 path id：trim 后 Long.parseLong，非数字/空白 → 嵌入 422「未找到销售方信息」；行查无 → 同文案。无 query/body。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 13 键行视图（id/company_id 数字；"
							+ "seller_name/payee/reviewer 可空串；created_at/updated_at Unix 秒）。"
							+ "副作用：无（只读 1 次 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。本方法无 @Activated。",
			operationId = "order.invoice.seller.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 13 键行视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：未找到销售方信息（id 非数字/空白/行查无）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceSellerDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情命中（data 13 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"seller_name\":\"张三\","
															+ "\"payee\":\"李四\",\"reviewer\":\"王五\",\"seller_company_name\":\"示例科技有限公司\","
															+ "\"seller_tax_no\":\"91310000MA1FL0000X\",\"seller_bank_name\":\"示例银行上海分行\","
															+ "\"seller_bank_account\":\"6222000000000000\",\"seller_phone\":\"021-00000000\","
															+ "\"seller_address\":\"上海市示例路 1 号\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非数字/行查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未找到销售方信息\",\"status_code\":422}}")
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
	@GetMapping(value = "/info/{id}", name = "发票销售方详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getSellerDetail(
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "销售方行 ID（path 必填；trim 后 Long.parseLong，非数字/空白/行查无 → 嵌入 422「未找到销售方信息」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id) {
		return ApiResult.ok(invoiceSellerAdminDetailService.getSellerDetail(id));
	}

	@Operation(
			summary = "新增销售方",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "company_id 由 JWT 覆写。请求 9 用户键：6 键必填非空（不 trim 原值存储）——seller_company_name（缺失/null/空串 → 嵌入 422「销售方名称不能为空」）、"
							+ "seller_tax_no（「销售方税号不能为空」；全局唯一〔findOneBySellerTaxNo 现实现无 company 过滤〕已存在 → 422「销售方税号已存在」）、"
							+ "seller_bank_name（「销售方开户行不能为空」）、seller_bank_account（「销售方银行账号不能为空」）、"
							+ "seller_phone（「销售方电话不能为空」）、seller_address（「销售方地址不能为空」）；"
							+ "3 键可选——seller_name 开票人/payee 收款人/reviewer 复核人（缺失/null/空串 → 空串存储）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 13 键新建行视图（id/company_id 数字；created_at/updated_at 本次写入 Unix 秒）。"
							+ "副作用（@Transactional）：INSERT invoice_seller（id null/≤0 → 422「创建失败」）；无异步/第三方；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.seller.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "新增销售方请求体（6 键必填 + 3 键可选，可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 6 必填键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceSellerCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"seller_company_name\":\"示例科技有限公司\",\"seller_tax_no\":\"91310000MA1FL0000X\","
																	+ "\"seller_bank_name\":\"示例银行上海分行\",\"seller_bank_account\":\"6222000000000000\","
																	+ "\"seller_phone\":\"021-00000000\",\"seller_address\":\"上海市示例路 1 号\","
																	+ "\"seller_name\":\"张三\",\"payee\":\"李四\",\"reviewer\":\"王五\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 13 键新建行视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：销售方名称不能为空 / 销售方税号不能为空 /"
								+ " 销售方开户行不能为空 / 销售方银行账号不能为空 / 销售方电话不能为空 / 销售方地址不能为空 /"
								+ " 销售方税号已存在 / 创建失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceSellerCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 13 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"seller_name\":\"张三\","
															+ "\"payee\":\"李四\",\"reviewer\":\"王五\",\"seller_company_name\":\"示例科技有限公司\","
															+ "\"seller_tax_no\":\"91310000MA1FL0000X\",\"seller_bank_name\":\"示例银行上海分行\","
															+ "\"seller_bank_account\":\"6222000000000000\",\"seller_phone\":\"021-00000000\","
															+ "\"seller_address\":\"上海市示例路 1 号\",\"created_at\":1700000000,\"updated_at\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "销售方名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"销售方名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-taxno-exists",
											summary = "税号全局已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"销售方税号已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-create",
											summary = "插入后无有效 ID（嵌入 422）",
											value = "{\"data\":{\"message\":\"创建失败\",\"status_code\":422}}")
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
		@Parameter(in = ParameterIn.QUERY, name = "seller_company_name", required = false,
				description = "销售方名称（query/form 通道；业务必填非空，JSON body 同名键优先覆盖；缺失/null/空串 → 嵌入 422「销售方名称不能为空」）",
				schema = @Schema(type = "string"), example = "示例科技有限公司"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_tax_no", required = false,
				description = "销售方税号（query/form 通道；业务必填非空，全局唯一；缺失/null/空串 → 嵌入 422「销售方税号不能为空」；已存在 → 422「销售方税号已存在」）",
				schema = @Schema(type = "string"), example = "91310000MA1FL0000X"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_bank_name", required = false,
				description = "销售方开户行（query/form 通道；业务必填非空；缺失/null/空串 → 嵌入 422「销售方开户行不能为空」）",
				schema = @Schema(type = "string"), example = "示例银行上海分行"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_bank_account", required = false,
				description = "销售方银行账号（query/form 通道；业务必填非空；缺失/null/空串 → 嵌入 422「销售方银行账号不能为空」）",
				schema = @Schema(type = "string"), example = "6222000000000000"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_phone", required = false,
				description = "销售方电话（query/form 通道；业务必填非空；缺失/null/空串 → 嵌入 422「销售方电话不能为空」）",
				schema = @Schema(type = "string"), example = "021-00000000"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_address", required = false,
				description = "销售方地址（query/form 通道；业务必填非空；缺失/null/空串 → 嵌入 422「销售方地址不能为空」）",
				schema = @Schema(type = "string"), example = "上海市示例路 1 号"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_name", required = false,
				description = "开票人（query/form 通道；可选，缺失/null/空串 → 空串存储）",
				schema = @Schema(type = "string"), example = "张三"),
		@Parameter(in = ParameterIn.QUERY, name = "payee", required = false,
				description = "收款人（query/form 通道；可选，缺失/null/空串 → 空串存储）",
				schema = @Schema(type = "string"), example = "李四"),
		@Parameter(in = ParameterIn.QUERY, name = "reviewer", required = false,
				description = "复核人（query/form 通道；可选，缺失/null/空串 → 空串存储）",
				schema = @Schema(type = "string"), example = "王五")
	})
	@PostMapping(value = "/create", name = "新增销售方", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createSeller(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = invoiceSellerAdminCreateService.createSeller(companyId, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "修改销售方",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**控制器/服务均不读取 JWT company_id**（无方法级 401 包装形态）；company_id 是用户可更新白名单列；"
							+ "按 id 全局查找/更新（repository 现实现未附加 company_id 条件）。"
							+ "入参：path id 必填（trim 后 Long.parseLong，非数字/≤0 → 嵌入 422「未查询到更新数据」）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "**部分更新**，11 白名单键均可选，仅更新出现且值有变化的键：company_id（数字/数字字符串，非数字 → 真实 500）、"
							+ "seller_name/payee/reviewer/seller_company_name/seller_tax_no/seller_bank_name/seller_bank_account/seller_phone/seller_address"
							+ "（String.valueOf 原样存储，null → 置 null；**更新无必填/税号唯一校验**，区别于新增）、"
							+ "created_at（Unix 秒数字或日期表达式〔DateExpressionParser，系统默认时区〕；无法解析 → 真实 500「无法解析创建时间」；超 int → 真实 500）。"
							+ "无白名单键或全部等值 → 原样返回当前行（不写库，updated_at 不变）；行查无/更新后重读查无 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 13 键行视图（有变化时 updated_at 本次写入 Unix 秒）。"
							+ "副作用（@Transactional）：条件 UPDATE invoice_seller 变化列 + updated_at；无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(update.invoice.seller) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "update.invoice.seller",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "修改销售方请求体（部分更新，11 白名单键均可选；可改经 query/form 传递，JSON body 同名键覆盖 query/form；body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceSellerUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-phone",
														summary = "仅改电话",
														value = "{\"seller_phone\":\"021-11111111\"}"),
												@ExampleObject(
														name = "body-name",
														summary = "改名称与开票人",
														value = "{\"seller_company_name\":\"示例科技（上海）有限公司\",\"seller_name\":\"赵六\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 13 键行视图（无变化时原样返回当前行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：未查询到更新数据（id 非数字/≤0/行查无/重读查无）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceSellerUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoiceSellerUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 13 键，updated_at 本次写入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"seller_name\":\"张三\","
															+ "\"payee\":\"李四\",\"reviewer\":\"王五\",\"seller_company_name\":\"示例科技有限公司\","
															+ "\"seller_tax_no\":\"91310000MA1FL0000X\",\"seller_bank_name\":\"示例银行上海分行\","
															+ "\"seller_bank_account\":\"6222000000000000\",\"seller_phone\":\"021-11111111\","
															+ "\"seller_address\":\"上海市示例路 1 号\",\"created_at\":1700000000,\"updated_at\":1700000100}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非数字/≤0/行查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【update.invoice.seller】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；另：company_id 非数字（NumberFormatException 未捕获）、"
								+ "created_at 无法解析（IllegalStateException「无法解析创建时间」）或超 int 范围（ArithmeticException）也走真实 500。",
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
		@Parameter(in = ParameterIn.QUERY, name = "company_id", required = false,
				description = "公司 ID（query/form 通道；可选，用户可更新列；数字/数字字符串，非数字 → 真实 500；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_name", required = false,
				description = "开票人（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "张三"),
		@Parameter(in = ParameterIn.QUERY, name = "payee", required = false,
				description = "收款人（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "李四"),
		@Parameter(in = ParameterIn.QUERY, name = "reviewer", required = false,
				description = "复核人（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "王五"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_company_name", required = false,
				description = "销售方名称（query/form 通道；可选，原样存储；更新无必填校验）",
				schema = @Schema(type = "string"), example = "示例科技有限公司"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_tax_no", required = false,
				description = "销售方税号（query/form 通道；可选，原样存储；更新无唯一性校验）",
				schema = @Schema(type = "string"), example = "91310000MA1FL0000X"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_bank_name", required = false,
				description = "销售方开户行（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "示例银行上海分行"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_bank_account", required = false,
				description = "销售方银行账号（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "6222000000000000"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_phone", required = false,
				description = "销售方电话（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "021-00000000"),
		@Parameter(in = ParameterIn.QUERY, name = "seller_address", required = false,
				description = "销售方地址（query/form 通道；可选，原样存储）",
				schema = @Schema(type = "string"), example = "上海市示例路 1 号"),
		@Parameter(in = ParameterIn.QUERY, name = "created_at", required = false,
				description = "创建时间（query/form 通道；可选，Unix 秒数字或日期表达式；无法解析 → 真实 500）",
				schema = @Schema(type = "string"), example = "1700000000")
	})
	@Activated(routeAlias = "update.invoice.seller")
	@PostMapping(value = "/update/{id}", name = "修改销售方", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateSeller(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "销售方行 ID（path 必填；trim 后 Long.parseLong，非数字/≤0 → 嵌入 422「未查询到更新数据」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(invoiceSellerAdminUpdateService.updateSeller(id, merged));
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
}
